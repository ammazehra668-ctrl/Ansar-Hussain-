package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val country: String = "",
    val timezone: String = "",
    val role: String = "student",
    val preferredCourse: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("displayName", displayName)
        put("country", country)
        put("timezone", timezone)
        put("role", role)
        preferredCourse?.takeIf { it.isNotBlank() }?.let { put("preferredCourse", it) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class UserBookmark(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemType: String = "quran",
    val refKey: String = "",
    val title: String = "",
    val subtitle: String? = null,
    val countValue: Long? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("itemType", itemType)
        put("refKey", refKey)
        put("title", title)
        subtitle?.let { put("subtitle", it) }
        countValue?.let { put("countValue", it) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AcademyTeacher(
    @DocumentId val id: String = "",
    val name: String = "",
    val title: String = "",
    val specialties: List<String> = emptyList(),
    val languages: List<String> = emptyList(),
    val timezone: String = "",
    val experienceYears: Long = 0L,
    val bio: String = "",
    val linkedUid: String? = null,
    val visibility: String = "public_directory",
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("name", name)
        put("title", title)
        put("specialties", specialties)
        put("languages", languages)
        put("timezone", timezone)
        put("experienceYears", experienceYears)
        put("bio", bio)
        linkedUid?.takeIf { it.isNotBlank() }?.let { put("linkedUid", it) }
        put("visibility", visibility)
        put("createdByUid", createdByUid)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class EnrollmentRequest(
    @DocumentId val id: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val studentAge: Long = 10L,
    val country: String = "",
    val timezone: String = "",
    val courseName: String = "",
    val preferredDays: String = "",
    val preferredTime: String = "",
    val contactHandle: String = "",
    val notes: String? = null,
    val status: String = "pending",
    val assignedTeacherUid: String? = null,
    val assignedTeacherName: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("studentUid", studentUid)
        put("studentName", studentName)
        put("studentAge", studentAge)
        put("country", country)
        put("timezone", timezone)
        put("courseName", courseName)
        put("preferredDays", preferredDays)
        put("preferredTime", preferredTime)
        put("contactHandle", contactHandle)
        notes?.takeIf { it.isNotBlank() }?.let { put("notes", it) }
        put("status", "pending")
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class ClassSession(
    @DocumentId val id: String = "",
    val title: String = "",
    val courseName: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val participantUids: List<String> = emptyList(),
    val scheduleDay: String = "",
    val scheduleTimeUtc: String = "",
    val meetingUrl: String? = null,
    val currentLesson: String? = null,
    val status: String = "scheduled",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("title", title)
        put("courseName", courseName)
        put("studentUid", studentUid)
        put("studentName", studentName)
        put("teacherUid", teacherUid)
        put("teacherName", teacherName)
        put("participantUids", participantUids)
        put("scheduleDay", scheduleDay)
        put("scheduleTimeUtc", scheduleTimeUtc)
        meetingUrl?.takeIf { it.isNotBlank() }?.let { put("meetingUrl", it) }
        currentLesson?.takeIf { it.isNotBlank() }?.let { put("currentLesson", it) }
        put("status", status)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class ProgressReport(
    @DocumentId val id: String = "",
    val studentUid: String = "",
    val studentName: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val participantUids: List<String> = emptyList(),
    val surahOrLesson: String = "",
    val tajweedScore: Long = 90L,
    val memorizationNote: String = "",
    val homework: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("studentUid", studentUid)
        put("studentName", studentName)
        put("teacherUid", teacherUid)
        put("teacherName", teacherName)
        put("participantUids", participantUids)
        put("surahOrLesson", surahOrLesson)
        put("tajweedScore", tajweedScore)
        put("memorizationNote", memorizationNote)
        homework?.takeIf { it.isNotBlank() }?.let { put("homework", it) }
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class AcademyAnnouncement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val category: String = "Academy",
    val visibility: String = "academy_public",
    val authorUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("title", title)
        put("message", message)
        put("category", category)
        put("visibility", visibility)
        put("authorUid", authorUid)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

data class AcademyCourseInfo(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val ageGroup: String,
    val duration: String,
    val summary: String,
    val highlights: List<String>
)

object AcademyCatalog {
    const val BOOTSTRAP_ADMIN_EMAIL = "ansarh265@gmail.com"
    const val ACADEMY_URL = "https://alsadiqonlinequranacademy.com"

    val courses: List<AcademyCourseInfo> = listOf(
        AcademyCourseInfo(
            id = "noorani_qaida",
            title = "Noorani & Madani Qaida",
            arabicTitle = "القاعدة القرآنية",
            ageGroup = "Kids 4+ & Beginners",
            duration = "3–5 Months • 1-on-1 Live",
            summary = "Strong foundation in Arabic letters, Makharij, Harakaat, Tanween, and fluent joining for international students.",
            highlights = listOf("Interactive screen-share", "Child-friendly Shia teachers", "Bilingual Urdu & English")
        ),
        AcademyCourseInfo(
            id = "nazra_tajweed",
            title = "Nazra Quran with Tajweed",
            arabicTitle = "ناظرہ و تجوید القرآن",
            ageGroup = "All Ages",
            duration = "Flexible Pace • 3–5 Days/Wk",
            summary = "Complete Quran reading from Juz 1 to 30 with authentic Tajweed rules (Noon Sakinah, Madd, Qalqalah, Waqf).",
            highlights = listOf("Live recitation correction", "Weekly Sabaq tracking", "Monthly parent report")
        ),
        AcademyCourseInfo(
            id = "hifz_quran",
            title = "Hifz-ul-Quran (Memorization)",
            arabicTitle = "حفظ القرآن الكريم",
            ageGroup = "Kids & Adults",
            duration = "Structured Sabaq / Sabqi / Manzil",
            summary = "Systematic memorization of Juz Amma, selected Surahs (Yaseen, Rahman, Mulk), or complete Quran with revision plans.",
            highlights = listOf("Daily Sabqi & Manzil checks", "Ijazah-oriented mentors", "Progress scorecards")
        ),
        AcademyCourseInfo(
            id = "shia_fiqh_aqaid",
            title = "Shia Fiqh, Namaz & Aqaid",
            arabicTitle = "فقه آل محمد (ع) والعقائد",
            ageGroup = "Youth & Adults",
            duration = "2–4 Days/Wk • International Batches",
            summary = "Practical Fiqh Ja'fari: Wudhu, Ghusl, Salah according to Masoomeen (AS), Usool-e-Deen, Furoo-e-Deen & Seerah of 14 Masoomeen.",
            highlights = listOf("Authentic Hawza syllabus", "Age-tailored lessons", "Q&A for diaspora youth")
        ),
        AcademyCourseInfo(
            id = "duas_ziyarat_qirat",
            title = "Duas, Ziyarat & Qirat",
            arabicTitle = "الأدعية والزيارات والقراءة",
            ageGroup = "Adults & Teens",
            duration = "Weekend & Weekday Batches",
            summary = "Master melodious recitation of Dua Kumayl, Dua Tawassul, Ziyarat Ashura, and Surah recitation in beautiful Maqamat.",
            highlights = listOf("Mafatih al-Jinan pronunciation", "Breath & Maqam coaching", "Ramadan & Muharram prep")
        )
    )
}
