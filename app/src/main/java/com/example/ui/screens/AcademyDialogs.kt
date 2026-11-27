package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AcademyCatalog
import com.example.data.firebase.AcademyTeacher
import com.example.data.firebase.ClassSession
import com.example.data.firebase.EnrollmentRequest
import com.example.data.firebase.UserProfile

@Composable
fun ProfileSetupDialog(
    initialName: String,
    existingProfile: UserProfile?,
    onDismiss: () -> Unit,
    onSave: (name: String, country: String, timezone: String, role: String, course: String) -> Unit
) {
    var name by remember { mutableStateOf(existingProfile?.displayName ?: initialName) }
    var country by remember { mutableStateOf(existingProfile?.country ?: "United Kingdom") }
    var timezone by remember { mutableStateOf(existingProfile?.timezone ?: "GMT / Europe/London") }
    var role by remember { mutableStateOf(existingProfile?.role ?: "student") }
    var preferredCourse by remember { mutableStateOf(existingProfile?.preferredCourse ?: AcademyCatalog.courses.first().title) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Academy Member Profile", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country (e.g. UK, USA, Pakistan)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it },
                    label = { Text("Timezone (e.g. EST, GMT, PKT)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (existingProfile == null) {
                    Text("Joining As:", style = MaterialTheme.typography.labelMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = role == "student",
                            onClick = { role = "student" },
                            label = { Text("Student / Parent") }
                        )
                        FilterChip(
                            selected = role == "teacher_applicant",
                            onClick = { role = "teacher_applicant" },
                            label = { Text("Teacher") }
                        )
                    }
                }
                OutlinedTextField(
                    value = preferredCourse,
                    onValueChange = { preferredCourse = it },
                    label = { Text("Course Interest") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, country, timezone, role, preferredCourse) },
                enabled = name.trim().length >= 2 && country.trim().length >= 2 && timezone.trim().length >= 2,
                modifier = Modifier.testTag("save_profile_confirm_btn")
            ) {
                Text("Save Profile")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EnrollmentDialog(
    defaultName: String,
    defaultCountry: String,
    defaultTimezone: String,
    onDismiss: () -> Unit,
    onSubmit: (
        studentName: String,
        age: Int,
        country: String,
        timezone: String,
        course: String,
        days: String,
        time: String,
        contact: String,
        notes: String
    ) -> Unit
) {
    var studentName by remember { mutableStateOf(defaultName) }
    var ageText by remember { mutableStateOf("10") }
    var country by remember { mutableStateOf(defaultCountry) }
    var timezone by remember { mutableStateOf(defaultTimezone) }
    var selectedCourse by remember { mutableStateOf(AcademyCatalog.courses.first().title) }
    var days by remember { mutableStateOf("Mon, Wed, Fri") }
    var time by remember { mutableStateOf("5:00 PM Local") }
    var contact by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val parsedAge = ageText.toIntOrNull() ?: 0
    val isValid = studentName.trim().length >= 2 &&
        parsedAge in 3..99 &&
        country.trim().length >= 2 &&
        timezone.trim().length >= 2 &&
        days.trim().length >= 2 &&
        time.trim().length >= 2 &&
        contact.trim().length >= 3

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Book Free Trial / Admission", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Student Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("enroll_name_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Age") },
                        singleLine = true,
                        modifier = Modifier.weight(0.35f)
                    )
                    OutlinedTextField(
                        value = country,
                        onValueChange = { country = it },
                        label = { Text("Country") },
                        singleLine = true,
                        modifier = Modifier.weight(0.65f)
                    )
                }
                OutlinedTextField(
                    value = timezone,
                    onValueChange = { timezone = it },
                    label = { Text("Timezone (e.g. EST / GMT / AEST)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Select Course:", style = MaterialTheme.typography.labelMedium)
                AcademyCatalog.courses.take(4).forEach { course ->
                    FilterChip(
                        selected = selectedCourse == course.title,
                        onClick = { selectedCourse = course.title },
                        label = { Text(course.title) }
                    )
                }
                OutlinedTextField(
                    value = days,
                    onValueChange = { days = it },
                    label = { Text("Preferred Days") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text("Preferred Time") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contact,
                    onValueChange = { contact = it },
                    label = { Text("WhatsApp / Telegram Handle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("enroll_contact_input")
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (e.g. Male/Female teacher preference)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(studentName, parsedAge, country, timezone, selectedCourse, days, time, contact, notes)
                },
                enabled = isValid,
                modifier = Modifier.testTag("submit_enrollment_btn")
            ) {
                Text("Submit Request")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AddTeacherDialog(
    onDismiss: () -> Unit,
    onSubmit: (
        name: String,
        title: String,
        specialtiesCsv: String,
        languagesCsv: String,
        timezone: String,
        years: Int,
        bio: String,
        linkedUid: String?
    ) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("Senior Shia Qari & Tajweed Teacher") }
    var specialties by remember { mutableStateOf("Noorani Qaida, Nazra, Tajweed, Shia Fiqh") }
    var languages by remember { mutableStateOf("Urdu, English, Arabic") }
    var timezone by remember { mutableStateOf("Asia/Karachi (PKT)") }
    var yearsText by remember { mutableStateOf("7") }
    var bio by remember { mutableStateOf("") }
    var linkedUid by remember { mutableStateOf("") }

    val years = yearsText.toIntOrNull() ?: 0
    val isValid = name.trim().length >= 2 &&
        title.trim().length >= 2 &&
        specialties.trim().isNotEmpty() &&
        languages.trim().isNotEmpty() &&
        bio.trim().length >= 5

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Academy Teacher", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Teacher Full Name (Ustad / Ustadah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("teacher_name_input")
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title / Qualification") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = specialties,
                    onValueChange = { specialties = it },
                    label = { Text("Specialties (comma-separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = languages,
                    onValueChange = { languages = it },
                    label = { Text("Languages (comma-separated)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = timezone,
                        onValueChange = { timezone = it },
                        label = { Text("Timezone") },
                        singleLine = true,
                        modifier = Modifier.weight(0.7f)
                    )
                    OutlinedTextField(
                        value = yearsText,
                        onValueChange = { yearsText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Yrs") },
                        singleLine = true,
                        modifier = Modifier.weight(0.3f)
                    )
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Short Teaching Bio") },
                    modifier = Modifier.fillMaxWidth().testTag("teacher_bio_input")
                )
                OutlinedTextField(
                    value = linkedUid,
                    onValueChange = { linkedUid = it },
                    label = { Text("Teacher Google UID (optional for teacher login)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSubmit(name, title, specialties, languages, timezone, years, bio, linkedUid.ifBlank { null })
                },
                enabled = isValid,
                modifier = Modifier.testTag("add_teacher_confirm_btn")
            ) {
                Text("Add Teacher")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AssignTeacherAndScheduleDialog(
    enrollment: EnrollmentRequest,
    teachers: List<AcademyTeacher>,
    adminUid: String,
    adminName: String,
    onDismiss: () -> Unit,
    onApproveAndSchedule: (
        newStatus: String,
        teacherUid: String,
        teacherName: String,
        createClass: Boolean,
        meetingUrl: String,
        scheduleDay: String,
        scheduleTime: String
    ) -> Unit
) {
    val firstTeacher = teachers.firstOrNull()
    var selectedTeacherId by remember { mutableStateOf(firstTeacher?.linkedUid ?: firstTeacher?.id ?: adminUid) }
    var selectedTeacherName by remember { mutableStateOf(firstTeacher?.name ?: adminName) }
    var status by remember { mutableStateOf("approved") }
    var alsoCreateClass by remember { mutableStateOf(true) }
    var meetingUrl by remember { mutableStateOf("https://meet.google.com/") }
    var scheduleDay by remember { mutableStateOf(enrollment.preferredDays) }
    var scheduleTime by remember { mutableStateOf(enrollment.preferredTime) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Teacher: ${enrollment.studentName}") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Course: ${enrollment.courseName} (${enrollment.country})", style = MaterialTheme.typography.bodySmall)
                Text("Select Teacher:", style = MaterialTheme.typography.labelMedium)
                if (teachers.isEmpty()) {
                    Text("No teachers added yet — will assign to Academy Admin.", style = MaterialTheme.typography.bodySmall)
                } else {
                    teachers.forEach { t ->
                        val tUid = t.linkedUid?.takeIf { it.isNotBlank() } ?: t.id
                        FilterChip(
                            selected = selectedTeacherName == t.name,
                            onClick = {
                                selectedTeacherId = tUid
                                selectedTeacherName = t.name
                            },
                            label = { Text(t.name) }
                        )
                    }
                }
                Text("Status:", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("approved", "active").forEach { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                FilterChip(
                    selected = alsoCreateClass,
                    onClick = { alsoCreateClass = !alsoCreateClass },
                    label = { Text("Also Create Live Class Schedule") }
                )
                if (alsoCreateClass) {
                    OutlinedTextField(
                        value = scheduleDay,
                        onValueChange = { scheduleDay = it },
                        label = { Text("Class Days") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = scheduleTime,
                        onValueChange = { scheduleTime = it },
                        label = { Text("Class Time (UTC / Local)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = meetingUrl,
                        onValueChange = { meetingUrl = it },
                        label = { Text("Zoom / Google Meet Link") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApproveAndSchedule(
                        status,
                        selectedTeacherId,
                        selectedTeacherName,
                        alsoCreateClass,
                        meetingUrl,
                        scheduleDay,
                        scheduleTime
                    )
                }
            ) {
                Text("Save Assignment")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun AnnouncementDialog(
    onDismiss: () -> Unit,
    onPost: (title: String, message: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Academy Notice") }
    var message by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Post Academy Announcement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Announcement Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category (e.g. Ramadan, Admissions)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message for Students & Teachers") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPost(title, message, category) },
                enabled = title.trim().length >= 3 && message.trim().length >= 5 && category.trim().length >= 2
            ) {
                Text("Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ProgressReportDialog(
    session: ClassSession,
    onDismiss: () -> Unit,
    onSubmit: (lesson: String, score: Int, note: String, homework: String) -> Unit
) {
    var lesson by remember { mutableStateOf(session.currentLesson ?: session.courseName) }
    var scoreText by remember { mutableStateOf("92") }
    var note by remember { mutableStateOf("") }
    var homework by remember { mutableStateOf("") }

    val score = scoreText.toIntOrNull() ?: -1
    val isValid = lesson.trim().length >= 2 && score in 0..100 && note.trim().length >= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Progress: ${session.studentName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = lesson,
                    onValueChange = { lesson = it },
                    label = { Text("Surah / Qaida Lesson") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Tajweed Score (0–100)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Sabaq & Makharij Feedback") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = homework,
                    onValueChange = { homework = it },
                    label = { Text("Homework / Revision") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(lesson, score, note, homework) },
                enabled = isValid
            ) {
                Text("Save Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
