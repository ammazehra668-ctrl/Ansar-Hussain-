package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AcademyAnnouncement
import com.example.data.firebase.AcademyCatalog
import com.example.data.firebase.AcademyRepository
import com.example.data.firebase.AcademyTeacher
import com.example.data.firebase.ClassSession
import com.example.data.firebase.EnrollmentRequest
import com.example.data.firebase.ProgressReport
import com.example.data.firebase.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class AcademyDashboardData(
    val currentUserId: String,
    val currentUserEmail: String?,
    val isAdmin: Boolean,
    val profile: UserProfile?,
    val teachers: List<AcademyTeacher>,
    val enrollments: List<EnrollmentRequest>,
    val classes: List<ClassSession>,
    val progressReports: List<ProgressReport>,
    val announcements: List<AcademyAnnouncement>
)

@OptIn(ExperimentalCoroutinesApi::class)
class AcademyViewModel(
    private val repository: AcademyRepository,
    private val currentUserId: String,
    private val currentUserEmail: String?,
    private val isEmailVerified: Boolean
) : ViewModel() {

    private val isBootstrappedAdmin: Boolean =
        isEmailVerified && currentUserEmail.equals(AcademyCatalog.BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private fun <T> Flow<T>.toUiState(label: String): Flow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $label"))
            }

    private val adminStatusFlow: Flow<Boolean> = repository.observeIsAdminDoc(currentUserId)
        .map { hasAdminDoc -> isBootstrappedAdmin || hasAdminDoc }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(isBootstrappedAdmin)
        }

    val dashboardState: StateFlow<UiState<AcademyDashboardData>> = adminStatusFlow
        .flatMapLatest { isAdmin ->
            combine(
                repository.observeUserProfile(currentUserId),
                repository.observeTeachers(currentUserId, isAdmin),
                repository.observeEnrollments(currentUserId, isAdmin),
                repository.observeClasses(currentUserId, isAdmin),
                repository.observeProgressReports(currentUserId, isAdmin),
                repository.observeAnnouncements(currentUserId, isAdmin)
            ) { values ->
                @Suppress("UNCHECKED_CAST")
                AcademyDashboardData(
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail,
                    isAdmin = isAdmin,
                    profile = values[0] as UserProfile?,
                    teachers = values[1] as List<AcademyTeacher>,
                    enrollments = values[2] as List<EnrollmentRequest>,
                    classes = values[3] as List<ClassSession>,
                    progressReports = values[4] as List<ProgressReport>,
                    announcements = values[5] as List<AcademyAnnouncement>
                )
            }
        }
        .toUiState("academy dashboard")
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    fun saveProfile(
        displayName: String,
        country: String,
        timezone: String,
        roleSelection: String,
        preferredCourse: String?,
        existingProfile: UserProfile?
    ) = launchMutation("Profile saved") {
        repository.saveUserProfile(displayName, country, timezone, roleSelection, preferredCourse, existingProfile)
    }

    fun submitEnrollment(
        studentName: String,
        studentAge: Int,
        country: String,
        timezone: String,
        courseName: String,
        preferredDays: String,
        preferredTime: String,
        contactHandle: String,
        notes: String
    ) = launchMutation("Enrollment request submitted! Admin will assign your teacher soon.") {
        repository.submitEnrollment(
            studentName = studentName,
            studentAge = studentAge,
            country = country,
            timezone = timezone,
            courseName = courseName,
            preferredDays = preferredDays,
            preferredTime = preferredTime,
            contactHandle = contactHandle,
            notes = notes
        )
    }

    fun cancelEnrollment(enrollmentId: String) = launchMutation("Request cancelled") {
        repository.cancelPendingEnrollment(enrollmentId)
    }

    fun approveAndAssignEnrollment(
        enrollmentId: String,
        newStatus: String,
        teacherUid: String?,
        teacherName: String?
    ) = launchMutation("Enrollment updated to $newStatus") {
        repository.approveAndAssignEnrollment(enrollmentId, newStatus, teacherUid, teacherName)
    }

    fun addTeacher(
        name: String,
        title: String,
        specialtiesCsv: String,
        languagesCsv: String,
        timezone: String,
        experienceYears: Int,
        bio: String,
        linkedUid: String?
    ) = launchMutation("Teacher added to Al-Sadiq Academy directory") {
        val specs = specialtiesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val langs = languagesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        repository.addTeacher(name, title, specs, langs, timezone, experienceYears, bio, linkedUid)
    }

    fun createClassSession(
        title: String,
        courseName: String,
        studentUid: String,
        studentName: String,
        teacherUid: String,
        teacherName: String,
        scheduleDay: String,
        scheduleTimeUtc: String,
        meetingUrl: String,
        currentLesson: String
    ) = launchMutation("Live class session scheduled") {
        repository.createClassSession(
            title = title,
            courseName = courseName,
            studentUid = studentUid,
            studentName = studentName,
            teacherUid = teacherUid,
            teacherName = teacherName,
            scheduleDay = scheduleDay,
            scheduleTimeUtc = scheduleTimeUtc,
            meetingUrl = meetingUrl,
            currentLesson = currentLesson
        )
    }

    fun updateClassLesson(
        classId: String,
        currentLesson: String,
        status: String,
        meetingUrl: String?
    ) = launchMutation("Class lesson updated") {
        repository.updateClassLesson(classId, currentLesson, status, meetingUrl)
    }

    fun createProgressReport(
        studentUid: String,
        studentName: String,
        teacherUid: String,
        teacherName: String,
        surahOrLesson: String,
        tajweedScore: Int,
        memorizationNote: String,
        homework: String
    ) = launchMutation("Progress report recorded") {
        repository.createProgressReport(
            studentUid = studentUid,
            studentName = studentName,
            teacherUid = teacherUid,
            teacherName = teacherName,
            surahOrLesson = surahOrLesson,
            tajweedScore = tajweedScore,
            memorizationNote = memorizationNote,
            homework = homework
        )
    }

    fun postAnnouncement(
        title: String,
        message: String,
        category: String
    ) = launchMutation("Announcement published to Academy") {
        repository.postAnnouncement(title, message, category)
    }

    fun clearFeedback() {
        _actionFeedback.value = null
    }

    private fun launchMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = block()
            _isSubmitting.value = false
            _actionFeedback.value = result.fold(
                onSuccess = { successMessage },
                onFailure = { err -> err.localizedMessage ?: "Operation failed" }
            )
        }
    }

    private companion object {
        const val TAG = "AcademyVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
