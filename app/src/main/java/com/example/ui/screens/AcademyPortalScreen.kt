package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.AcademyCatalog
import com.example.data.firebase.ClassSession
import com.example.data.firebase.EnrollmentRequest
import com.example.data.firebase.signOut
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.viewmodel.AcademyDashboardData
import com.example.ui.viewmodel.AcademyViewModel
import com.example.ui.viewmodel.UiState

@Composable
fun AcademyPortalScreen(
    viewModel: AcademyViewModel,
    userDisplayName: String,
    modifier: Modifier = Modifier
) {
    val state by viewModel.dashboardState.collectAsStateWithLifecycle()
    val feedback by viewModel.actionFeedback.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter)
        ) {
            if (isSubmitting) {
                LinearProgressIndicator(
                    color = RadiantGold,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            feedback?.let { msg ->
                Surface(
                    color = BurnishedGold.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BurnishedGold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = RadiantGold,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { viewModel.clearFeedback() }) {
                            Text("OK", color = RadiantGold)
                        }
                    }
                }
            }

            when (val current = state) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = RadiantGold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Connecting to Al-Sadiq Academy...", color = SoftTealMint)
                        }
                    }
                }

                is UiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Perspective3DCard(cornerRadius = 24.dp) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Academy Sync Notice", style = MaterialTheme.typography.titleLarge, color = CrimsonRuby)
                                Text(current.message, style = MaterialTheme.typography.bodyMedium)
                                OutlinedButton(
                                    onClick = { signOut(credentialManager, scope) }
                                ) {
                                    Text("Sign out")
                                }
                            }
                        }
                    }
                }

                is UiState.Success -> {
                    AcademyPortalContent(
                        data = current.data,
                        fallbackName = userDisplayName,
                        viewModel = viewModel,
                        onSignOut = { signOut(credentialManager, scope) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AcademyPortalContent(
    data: AcademyDashboardData,
    fallbackName: String,
    viewModel: AcademyViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showEnrollDialog by remember { mutableStateOf(false) }
    var showAddTeacherDialog by remember { mutableStateOf(false) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var enrollmentToAssign by remember { mutableStateOf<EnrollmentRequest?>(null) }
    var sessionForProgress by remember { mutableStateOf<ClassSession?>(null) }

    val displayName = data.profile?.displayName?.takeIf { it.isNotBlank() }
        ?: fallbackName.ifBlank { "Academy Member" }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Identity Card
        Surface(
            color = CardEmerald.copy(alpha = 0.85f),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, BurnishedGold.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = RadiantGold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (data.isAdmin) "Academy Admin" else (data.profile?.role?.replace("_", " ")?.replaceFirstChar { it.uppercase() } ?: "Member"),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (data.isAdmin) EmeraldSuccess else SoftTealMint
                        )
                        data.profile?.country?.let { country ->
                            Text("• $country", style = MaterialTheme.typography.labelSmall, color = RadiantGold)
                        }
                    }
                }
                IconButton(
                    onClick = { showProfileDialog = true },
                    modifier = Modifier.testTag("edit_profile_btn")
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit Academy Profile", tint = RadiantGold)
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("sign_out_btn")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign out", tint = CrimsonRuby)
                }
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CardEmerald.copy(alpha = 0.65f),
            contentColor = RadiantGold,
            edgePadding = 12.dp,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Overview") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Classes (${data.classes.size})") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Teachers (${data.teachers.size})") })
            Tab(
                selected = selectedTab == 3,
                onClick = { selectedTab = 3 },
                text = { Text(if (data.isAdmin) "Manage Admissions (${data.enrollments.size})" else "Enrollments") }
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (data.profile == null) {
                        item {
                            Perspective3DCard(cornerRadius = 20.dp, glowColor = TurquoiseGlow) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, tint = SoftTealMint)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Complete Your Profile", style = MaterialTheme.typography.titleSmall, color = RadiantGold)
                                        Text("Set your country & timezone for international class scheduling.", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Button(onClick = { showProfileDialog = true }) { Text("Setup") }
                                }
                            }
                        }
                    }

                    item {
                        Perspective3DCard(cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Al-Sadiq Online Quran Academy", style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                                Text(
                                    text = "1-on-1 Shia Quran, Qaida, Tajweed, Hifz & Fiqh Ja'fari classes across all international timezones.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { showEnrollDialog = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianEmerald),
                                        modifier = Modifier.testTag("open_enrollment_dialog_btn")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Enroll / Free Trial")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(AcademyCatalog.ACADEMY_URL))
                                            )
                                        }
                                    ) {
                                        Icon(Icons.Rounded.Language, contentDescription = null, tint = RadiantGold, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Website", color = RadiantGold)
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = RadiantGold)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Academy Announcements", style = MaterialTheme.typography.titleLarge)
                            }
                            if (data.isAdmin) {
                                FilledTonalButton(
                                    onClick = { showAnnouncementDialog = true },
                                    modifier = Modifier.testTag("post_announcement_btn")
                                ) {
                                    Text("+ Post")
                                }
                            }
                        }
                    }

                    if (data.announcements.isEmpty()) {
                        item {
                            Perspective3DCard(cornerRadius = 18.dp) {
                                Text(
                                    text = "Admissions open worldwide for Noorani Qaida, Nazra with Tajweed, Hifz, and Shia Fiqh classes.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(data.announcements, key = { it.id }) { ann ->
                            Perspective3DCard(cornerRadius = 20.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(ann.category, style = MaterialTheme.typography.labelSmall, color = SoftTealMint)
                                    Text(ann.title, style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                                    Text(ann.message, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (data.classes.isEmpty()) {
                        item {
                            Perspective3DCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("No Active Scheduled Classes Yet", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                                    Text(
                                        text = "Once your trial or admission request is approved by the Academy Admin, your 1-on-1 schedule and live class link will appear here.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(onClick = { showEnrollDialog = true }) { Text("Request Free Trial Class") }
                                }
                            }
                        }
                    } else {
                        items(data.classes, key = { it.id }) { cls ->
                            Perspective3DCard(cornerRadius = 22.dp, glowColor = TurquoiseGlow) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(cls.courseName, style = MaterialTheme.typography.labelMedium, color = SoftTealMint)
                                        Text(
                                            cls.status.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (cls.status == "live") EmeraldSuccess else RadiantGold
                                        )
                                    }
                                    Text(cls.title, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                                    Text("Teacher: ${cls.teacherName} • Student: ${cls.studentName}", style = MaterialTheme.typography.bodySmall)
                                    Text("Schedule: ${cls.scheduleDay} at ${cls.scheduleTimeUtc}", style = MaterialTheme.typography.bodySmall, color = RadiantGold)
                                    cls.currentLesson?.let { lesson ->
                                        Text("Current Lesson: $lesson", style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        cls.meetingUrl?.takeIf { it.startsWith("http") }?.let { url ->
                                            Button(
                                                onClick = {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = BurnishedGold, contentColor = ObsidianEmerald)
                                            ) {
                                                Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Join Class")
                                            }
                                        }
                                        if (data.isAdmin || cls.teacherUid == data.currentUserId) {
                                            FilledTonalButton(onClick = { sessionForProgress = cls }) {
                                                Text("+ Log Progress")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (data.progressReports.isNotEmpty()) {
                        item {
                            Text("Recent Sabaq & Tajweed Evaluations", style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                        }
                        items(data.progressReports, key = { it.id }) { rep ->
                            Perspective3DCard(cornerRadius = 18.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(rep.surahOrLesson, style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                                        Text("${rep.tajweedScore}%", fontWeight = FontWeight.Bold, color = EmeraldSuccess)
                                    }
                                    Text("Teacher: ${rep.teacherName} • Student: ${rep.studentName}", style = MaterialTheme.typography.bodySmall, color = SoftTealMint)
                                    Text(rep.memorizationNote, style = MaterialTheme.typography.bodyMedium)
                                    rep.homework?.let { hw ->
                                        Text("Homework: $hw", style = MaterialTheme.typography.bodySmall, color = RadiantGold)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Al-Sadiq Academy Teachers", style = MaterialTheme.typography.titleLarge)
                            if (data.isAdmin) {
                                Button(
                                    onClick = { showAddTeacherDialog = true },
                                    modifier = Modifier.testTag("add_teacher_btn")
                                ) {
                                    Text("+ Add Teacher")
                                }
                            }
                        }
                    }

                    if (data.teachers.isEmpty()) {
                        item {
                            Perspective3DCard(cornerRadius = 20.dp) {
                                Text(
                                    text = if (data.isAdmin) {
                                        "Tap '+ Add Teacher' to register your Shia Quran & Fiqh teachers into the international directory."
                                    } else {
                                        "Academy teachers directory will appear here as instructors are published by the Admin."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(data.teachers, key = { it.id }) { teacher ->
                            Perspective3DCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(teacher.name, style = MaterialTheme.typography.titleLarge, color = RadiantGold)
                                        Text("${teacher.experienceYears} yrs", style = MaterialTheme.typography.labelMedium, color = EmeraldSuccess)
                                    }
                                    Text(teacher.title, style = MaterialTheme.typography.bodySmall, color = SoftTealMint)
                                    Text(teacher.bio, style = MaterialTheme.typography.bodyMedium)
                                    GoldOrnamentalDivider()
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        teacher.specialties.forEach { sp ->
                                            AssistChip(onClick = {}, label = { Text(sp) })
                                        }
                                    }
                                    Text(
                                        text = "Languages: ${teacher.languages.joinToString(", ")} • ${teacher.timezone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (data.isAdmin) "Student Admissions & Trials" else "My Admission Requests",
                                style = MaterialTheme.typography.titleLarge
                            )
                            Button(
                                onClick = { showEnrollDialog = true },
                                modifier = Modifier.testTag("new_enrollment_btn")
                            ) {
                                Text("+ New Trial")
                            }
                        }
                    }

                    if (data.enrollments.isEmpty()) {
                        item {
                            Perspective3DCard(cornerRadius = 20.dp) {
                                Text(
                                    text = "No enrollment requests yet. Tap '+ New Trial' to register an international student for a free Quran assessment.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(18.dp)
                                )
                            }
                        }
                    } else {
                        items(data.enrollments, key = { it.id }) { enr ->
                            Perspective3DCard(cornerRadius = 22.dp) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${enr.studentName} (${enr.studentAge} yrs)", style = MaterialTheme.typography.titleMedium, color = RadiantGold)
                                        Text(
                                            text = enr.status.uppercase(),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = when (enr.status) {
                                                "approved", "active" -> EmeraldSuccess
                                                "cancelled" -> CrimsonRuby
                                                else -> SoftTealMint
                                            }
                                        )
                                    }
                                    Text("${enr.courseName} • ${enr.country} (${enr.timezone})", style = MaterialTheme.typography.bodyMedium)
                                    Text("Preferred: ${enr.preferredDays} at ${enr.preferredTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Contact: ${enr.contactHandle}", style = MaterialTheme.typography.bodySmall, color = SoftTealMint)
                                    enr.assignedTeacherName?.let { tName ->
                                        Text("Assigned Teacher: $tName", style = MaterialTheme.typography.labelLarge, color = EmeraldSuccess)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (data.isAdmin) {
                                            Button(onClick = { enrollmentToAssign = enr }) {
                                                Text("Assign Teacher & Schedule")
                                            }
                                        }
                                        if (enr.studentUid == data.currentUserId && enr.status == "pending") {
                                            OutlinedButton(onClick = { viewModel.cancelEnrollment(enr.id) }) {
                                                Text("Cancel", color = CrimsonRuby)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showProfileDialog) {
        ProfileSetupDialog(
            initialName = displayName,
            existingProfile = data.profile,
            onDismiss = { showProfileDialog = false },
            onSave = { name, country, tz, role, course ->
                viewModel.saveProfile(name, country, tz, role, course, data.profile)
                showProfileDialog = false
            }
        )
    }

    if (showEnrollDialog) {
        EnrollmentDialog(
            defaultName = displayName,
            defaultCountry = data.profile?.country ?: "United Kingdom",
            defaultTimezone = data.profile?.timezone ?: "GMT",
            onDismiss = { showEnrollDialog = false },
            onSubmit = { name, age, country, tz, course, days, time, contact, notes ->
                viewModel.submitEnrollment(name, age, country, tz, course, days, time, contact, notes)
                showEnrollDialog = false
            }
        )
    }

    if (showAddTeacherDialog) {
        AddTeacherDialog(
            onDismiss = { showAddTeacherDialog = false },
            onSubmit = { name, title, specs, langs, tz, yrs, bio, linkedUid ->
                viewModel.addTeacher(name, title, specs, langs, tz, yrs, bio, linkedUid)
                showAddTeacherDialog = false
            }
        )
    }

    if (showAnnouncementDialog) {
        AnnouncementDialog(
            onDismiss = { showAnnouncementDialog = false },
            onPost = { title, message, category ->
                viewModel.postAnnouncement(title, message, category)
                showAnnouncementDialog = false
            }
        )
    }

    enrollmentToAssign?.let { enr ->
        AssignTeacherAndScheduleDialog(
            enrollment = enr,
            teachers = data.teachers,
            adminUid = data.currentUserId,
            adminName = displayName,
            onDismiss = { enrollmentToAssign = null },
            onApproveAndSchedule = { newStatus, teacherUid, teacherName, createClass, meetingUrl, day, time ->
                viewModel.approveAndAssignEnrollment(enr.id, newStatus, teacherUid, teacherName)
                if (createClass) {
                    viewModel.createClassSession(
                        title = "${enr.courseName} — ${enr.studentName}",
                        courseName = enr.courseName,
                        studentUid = enr.studentUid,
                        studentName = enr.studentName,
                        teacherUid = teacherUid,
                        teacherName = teacherName,
                        scheduleDay = day,
                        scheduleTimeUtc = time,
                        meetingUrl = meetingUrl,
                        currentLesson = "Orientation & Qaida/Tajweed Assessment"
                    )
                }
                enrollmentToAssign = null
            }
        )
    }

    sessionForProgress?.let { cls ->
        ProgressReportDialog(
            session = cls,
            onDismiss = { sessionForProgress = null },
            onSubmit = { lesson, score, note, hw ->
                viewModel.createProgressReport(
                    studentUid = cls.studentUid,
                    studentName = cls.studentName,
                    teacherUid = cls.teacherUid,
                    teacherName = cls.teacherName,
                    surahOrLesson = lesson,
                    tajweedScore = score,
                    memorizationNote = note,
                    homework = hw
                )
                viewModel.updateClassLesson(cls.id, lesson, cls.status, cls.meetingUrl)
                sessionForProgress = null
            }
        )
    }
}
