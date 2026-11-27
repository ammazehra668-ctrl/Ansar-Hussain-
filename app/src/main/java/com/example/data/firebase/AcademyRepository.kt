package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Academy data.")
    }

    private fun <T> safeSnapshotFlow(
        uid: String,
        path: String,
        opType: OperationType,
        upstream: Flow<T>
    ): Flow<T> = flow {
        require(uid.isNotBlank()) { "Authenticated UID required" }
        emitAll(
            upstream.catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, opType, path)
                }
                throw error
            }
        )
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = safeSnapshotFlow(
        uid = uid,
        path = "users/$uid",
        opType = OperationType.GET,
        upstream = db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else null
            }
    )

    fun observeIsAdminDoc(uid: String): Flow<Boolean> = safeSnapshotFlow(
        uid = uid,
        path = "admins/$uid",
        opType = OperationType.GET,
        upstream = db.collection("admins").document(uid)
            .snapshots()
            .map { it.exists() }
    )

    fun observeBookmarks(uid: String): Flow<List<UserBookmark>> = safeSnapshotFlow(
        uid = uid,
        path = "users/$uid/bookmarks",
        opType = OperationType.LIST,
        upstream = db.collection("users").document(uid).collection("bookmarks")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(UserBookmark::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
    )

    fun observeTeachers(uid: String, isAdmin: Boolean): Flow<List<AcademyTeacher>> {
        val query = if (isAdmin) {
            db.collection("teachers")
        } else {
            db.collection("teachers").whereEqualTo("visibility", "public_directory")
        }
        return safeSnapshotFlow(
            uid = uid,
            path = "teachers",
            opType = OperationType.LIST,
            upstream = query.snapshots().map { snapshot ->
                snapshot.toObjects(AcademyTeacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.experienceYears }
            }
        )
    }

    fun observeEnrollments(uid: String, isAdmin: Boolean): Flow<List<EnrollmentRequest>> {
        val query = if (isAdmin) {
            db.collection("enrollments")
        } else {
            db.collection("enrollments").whereEqualTo("studentUid", uid)
        }
        return safeSnapshotFlow(
            uid = uid,
            path = "enrollments",
            opType = OperationType.LIST,
            upstream = query.snapshots().map { snapshot ->
                snapshot.toObjects(EnrollmentRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeClasses(uid: String, isAdmin: Boolean): Flow<List<ClassSession>> {
        val query = if (isAdmin) {
            db.collection("classes")
        } else {
            db.collection("classes").whereArrayContains("participantUids", uid)
        }
        return safeSnapshotFlow(
            uid = uid,
            path = "classes",
            opType = OperationType.LIST,
            upstream = query.snapshots().map { snapshot ->
                snapshot.toObjects(ClassSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeProgressReports(uid: String, isAdmin: Boolean): Flow<List<ProgressReport>> {
        val query = if (isAdmin) {
            db.collection("progress")
        } else {
            db.collection("progress").whereArrayContains("participantUids", uid)
        }
        return safeSnapshotFlow(
            uid = uid,
            path = "progress",
            opType = OperationType.LIST,
            upstream = query.snapshots().map { snapshot ->
                snapshot.toObjects(ProgressReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    fun observeAnnouncements(uid: String, isAdmin: Boolean): Flow<List<AcademyAnnouncement>> {
        val query = if (isAdmin) {
            db.collection("announcements")
        } else {
            db.collection("announcements").whereEqualTo("visibility", "academy_public")
        }
        return safeSnapshotFlow(
            uid = uid,
            path = "announcements",
            opType = OperationType.LIST,
            upstream = query.snapshots().map { snapshot ->
                snapshot.toObjects(AcademyAnnouncement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.createdAt?.seconds ?: 0L }
            }
        )
    }

    suspend fun saveUserProfile(
        displayName: String,
        country: String,
        timezone: String,
        roleSelection: String,
        preferredCourse: String?,
        existingProfile: UserProfile?
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            requireUserId()
            val cleanName = displayName.trim()
            val cleanCountry = country.trim()
            val cleanTz = timezone.trim()
            require(cleanName.length in 2..80) { "Name must be between 2 and 80 characters." }
            require(cleanCountry.length in 2..60) { "Country must be between 2 and 60 characters." }
            require(cleanTz.length in 2..60) { "Timezone must be between 2 and 60 characters." }

            val docRef = db.collection("users").document(uid)
            if (existingProfile == null) {
                val safeRole = if (roleSelection == "teacher_applicant") "teacher_applicant" else "student"
                val model = UserProfile(
                    userId = uid,
                    displayName = cleanName,
                    country = cleanCountry,
                    timezone = cleanTz,
                    role = safeRole,
                    preferredCourse = preferredCourse?.trim()?.take(80)
                )
                docRef.set(model.toCreateMap()).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "displayName" to cleanName,
                    "country" to cleanCountry,
                    "timezone" to cleanTz,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                preferredCourse?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    updates["preferredCourse"] = it.take(80)
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitEnrollment(
        studentName: String,
        studentAge: Int,
        country: String,
        timezone: String,
        courseName: String,
        preferredDays: String,
        preferredTime: String,
        contactHandle: String,
        notes: String
    ): Result<Unit> {
        val docPathBase = "enrollments"
        var finalPath = docPathBase
        return try {
            val uid = requireUserId()
            val cleanName = studentName.trim()
            val cleanCountry = country.trim()
            val cleanTz = timezone.trim()
            val cleanCourse = courseName.trim()
            val cleanDays = preferredDays.trim()
            val cleanTime = preferredTime.trim()
            val cleanContact = contactHandle.trim()
            val cleanNotes = notes.trim()

            require(cleanName.length in 2..80) { "Student name must be 2–80 characters." }
            require(studentAge in 3..99) { "Student age must be between 3 and 99." }
            require(cleanCountry.length in 2..60) { "Country must be 2–60 characters." }
            require(cleanTz.length in 2..60) { "Timezone must be 2–60 characters." }
            require(cleanCourse.length in 2..80) { "Course name is required." }
            require(cleanDays.length in 2..100) { "Preferred days are required." }
            require(cleanTime.length in 2..60) { "Preferred time is required." }
            require(cleanContact.length in 3..80) { "WhatsApp or Telegram handle is required (min 3 chars)." }
            require(cleanNotes.length <= 300) { "Notes cannot exceed 300 characters." }

            val docRef = db.collection("enrollments").document()
            finalPath = docRef.path
            val request = EnrollmentRequest(
                studentUid = uid,
                studentName = cleanName,
                studentAge = studentAge.toLong(),
                country = cleanCountry,
                timezone = cleanTz,
                courseName = cleanCourse,
                preferredDays = cleanDays,
                preferredTime = cleanTime,
                contactHandle = cleanContact,
                notes = cleanNotes.takeIf { it.isNotEmpty() },
                status = "pending"
            )
            docRef.set(request.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, finalPath)
            Result.failure(e)
        }
    }

    suspend fun cancelPendingEnrollment(enrollmentId: String): Result<Unit> {
        val path = "enrollments/$enrollmentId"
        return try {
            requireUserId()
            require(enrollmentId.isNotBlank()) { "Enrollment ID required" }
            db.collection("enrollments").document(enrollmentId)
                .update(
                    mapOf(
                        "status" to "cancelled",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun approveAndAssignEnrollment(
        enrollmentId: String,
        newStatus: String,
        teacherUid: String?,
        teacherName: String?
    ): Result<Unit> {
        val path = "enrollments/$enrollmentId"
        return try {
            requireUserId()
            require(enrollmentId.isNotBlank()) { "Enrollment ID required" }
            require(newStatus in setOf("pending", "approved", "active", "cancelled")) { "Invalid status" }
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!teacherUid.isNullOrBlank() && !teacherName.isNullOrBlank()) {
                updates["assignedTeacherUid"] = teacherUid.trim()
                updates["assignedTeacherName"] = teacherName.trim().take(80)
            }
            db.collection("enrollments").document(enrollmentId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addTeacher(
        name: String,
        title: String,
        specialties: List<String>,
        languages: List<String>,
        timezone: String,
        experienceYears: Int,
        bio: String,
        linkedUid: String?
    ): Result<Unit> {
        var finalPath = "teachers"
        return try {
            val uid = requireUserId()
            val cleanName = name.trim()
            val cleanTitle = title.trim()
            val cleanBio = bio.trim()
            val cleanTz = timezone.trim()
            val cleanSpecs = specialties.map { it.trim() }.filter { it.isNotEmpty() }.take(8)
            val cleanLangs = languages.map { it.trim() }.filter { it.isNotEmpty() }.take(8)

            require(cleanName.length in 2..80) { "Teacher name must be 2–80 chars." }
            require(cleanTitle.length in 2..100) { "Title must be 2–100 chars." }
            require(cleanSpecs.isNotEmpty()) { "At least 1 specialty is required." }
            require(cleanLangs.isNotEmpty()) { "At least 1 language is required." }
            require(cleanTz.length in 2..60) { "Timezone must be 2–60 chars." }
            require(experienceYears in 0..70) { "Experience years must be 0–70." }
            require(cleanBio.length in 5..400) { "Bio must be 5–400 chars." }

            val cleanLinkedUid = linkedUid?.trim()?.takeIf { it.matches(Regex("^[a-zA-Z0-9_\\-]+$")) }
            val docRef = if (cleanLinkedUid != null) {
                db.collection("teachers").document(cleanLinkedUid)
            } else {
                db.collection("teachers").document()
            }
            finalPath = docRef.path

            val model = AcademyTeacher(
                name = cleanName,
                title = cleanTitle,
                specialties = cleanSpecs,
                languages = cleanLangs,
                timezone = cleanTz,
                experienceYears = experienceYears.toLong(),
                bio = cleanBio,
                linkedUid = cleanLinkedUid,
                visibility = "public_directory",
                createdByUid = uid
            )
            docRef.set(model.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, finalPath)
            Result.failure(e)
        }
    }

    suspend fun createClassSession(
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
    ): Result<Unit> {
        var finalPath = "classes"
        return try {
            requireUserId()
            val cleanTitle = title.trim()
            val cleanCourse = courseName.trim()
            val cleanStudentUid = studentUid.trim()
            val cleanStudentName = studentName.trim()
            val cleanTeacherUid = teacherUid.trim()
            val cleanTeacherName = teacherName.trim()
            val cleanDay = scheduleDay.trim()
            val cleanTime = scheduleTimeUtc.trim()
            val cleanUrl = meetingUrl.trim()
            val cleanLesson = currentLesson.trim()

            require(cleanTitle.length in 2..100) { "Class title must be 2–100 chars." }
            require(cleanCourse.length in 2..80) { "Course name required." }
            require(cleanStudentUid.isNotBlank() && cleanTeacherUid.isNotBlank()) { "Student and Teacher IDs required." }
            require(cleanStudentName.length in 2..80 && cleanTeacherName.length in 2..80) { "Names must be 2–80 chars." }
            require(cleanDay.length in 2..60 && cleanTime.length in 2..60) { "Schedule day & time required." }

            val participants = listOf(cleanStudentUid, cleanTeacherUid).distinct()
            val docRef = db.collection("classes").document()
            finalPath = docRef.path
            val session = ClassSession(
                title = cleanTitle,
                courseName = cleanCourse,
                studentUid = cleanStudentUid,
                studentName = cleanStudentName,
                teacherUid = cleanTeacherUid,
                teacherName = cleanTeacherName,
                participantUids = participants,
                scheduleDay = cleanDay,
                scheduleTimeUtc = cleanTime,
                meetingUrl = cleanUrl.takeIf { it.isNotEmpty() }?.take(300),
                currentLesson = cleanLesson.takeIf { it.isNotEmpty() }?.take(200),
                status = "scheduled"
            )
            docRef.set(session.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, finalPath)
            Result.failure(e)
        }
    }

    suspend fun updateClassLesson(
        classId: String,
        currentLesson: String,
        status: String,
        meetingUrl: String?
    ): Result<Unit> {
        val path = "classes/$classId"
        return try {
            requireUserId()
            require(classId.isNotBlank()) { "Class ID required" }
            require(status in setOf("scheduled", "live", "completed")) { "Invalid class status" }
            val updates = mutableMapOf<String, Any>(
                "currentLesson" to currentLesson.trim().take(200),
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            meetingUrl?.trim()?.takeIf { it.isNotEmpty() }?.let {
                updates["meetingUrl"] = it.take(300)
            }
            db.collection("classes").document(classId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createProgressReport(
        studentUid: String,
        studentName: String,
        teacherUid: String,
        teacherName: String,
        surahOrLesson: String,
        tajweedScore: Int,
        memorizationNote: String,
        homework: String
    ): Result<Unit> {
        var finalPath = "progress"
        return try {
            requireUserId()
            val cleanLesson = surahOrLesson.trim()
            val cleanNote = memorizationNote.trim()
            val cleanHw = homework.trim()
            require(studentUid.isNotBlank() && teacherUid.isNotBlank()) { "Student and teacher UIDs required." }
            require(cleanLesson.length in 2..100) { "Lesson title must be 2–100 chars." }
            require(tajweedScore in 0..100) { "Tajweed score must be 0–100." }
            require(cleanNote.length in 2..400) { "Evaluation note must be 2–400 chars." }

            val docRef = db.collection("progress").document()
            finalPath = docRef.path
            val report = ProgressReport(
                studentUid = studentUid,
                studentName = studentName.trim().take(80),
                teacherUid = teacherUid,
                teacherName = teacherName.trim().take(80),
                participantUids = listOf(studentUid, teacherUid).distinct(),
                surahOrLesson = cleanLesson,
                tajweedScore = tajweedScore.toLong(),
                memorizationNote = cleanNote,
                homework = cleanHw.takeIf { it.isNotEmpty() }?.take(300)
            )
            docRef.set(report.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, finalPath)
            Result.failure(e)
        }
    }

    suspend fun postAnnouncement(
        title: String,
        message: String,
        category: String
    ): Result<Unit> {
        var finalPath = "announcements"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim()
            val cleanMsg = message.trim()
            val cleanCat = category.trim()
            require(cleanTitle.length in 3..120) { "Title must be 3–120 chars." }
            require(cleanMsg.length in 5..600) { "Message must be 5–600 chars." }
            require(cleanCat.length in 2..40) { "Category must be 2–40 chars." }

            val docRef = db.collection("announcements").document()
            finalPath = docRef.path
            val announcement = AcademyAnnouncement(
                title = cleanTitle,
                message = cleanMsg,
                category = cleanCat,
                visibility = "academy_public",
                authorUid = uid
            )
            docRef.set(announcement.toCreateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, finalPath)
            Result.failure(e)
        }
    }
}
