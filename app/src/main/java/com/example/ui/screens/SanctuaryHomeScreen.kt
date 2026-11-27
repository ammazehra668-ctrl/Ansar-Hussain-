package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.AcademyCatalog
import com.example.domain.shia.CityLocation
import com.example.domain.shia.ShiaPrayerCalculator
import com.example.ui.components.CinematicEntrance
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.viewmodel.ToolkitUiState

@Composable
fun SanctuaryHomeScreen(
    uiState: ToolkitUiState,
    onNavigateQuran: () -> Unit,
    onNavigateDuas: () -> Unit,
    onNavigateQibla: () -> Unit,
    onNavigateAcademy: () -> Unit,
    onSelectCity: (CityLocation) -> Unit,
    onDetectLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCityPicker by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onDetectLocation()
        } else {
            showCityPicker = true
        }
    }

    val schedule = uiState.prayerSchedule

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Cinematic Mihrab Hero Banner
            item {
                CinematicEntrance(delayMillis = 0) {
                    Perspective3DCard(
                        cornerRadius = 28.dp,
                        onClick = onNavigateAcademy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_hero_card")
                    ) {
                        Box(modifier = Modifier.fillMaxWidth().height(235.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_mihrab),
                                contentDescription = "Al-Sadiq Online Quran Academy Mihrab Sanctuary",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                ObsidianEmerald.copy(alpha = 0.25f),
                                                ObsidianEmerald.copy(alpha = 0.65f),
                                                ObsidianEmerald.copy(alpha = 0.95f)
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = ObsidianEmerald.copy(alpha = 0.72f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            BurnishedGold.copy(alpha = 0.55f)
                                        )
                                    ) {
                                        Text(
                                            text = schedule.hijriDateLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RadiantGold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = TurquoiseGlow.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "Fiqh Ja'fari",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftTealMint,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        style = quranArabicTextStyle(20f),
                                        color = RadiantGold
                                    )
                                    Text(
                                        text = "AL-SADIQ QURAN ACADEMY",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "International Online Shia Quran, Tajweed & Ahlulbayt Studies • Toolkit & Portal",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = onNavigateAcademy,
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = BurnishedGold,
                                                contentColor = ObsidianEmerald
                                            ),
                                            modifier = Modifier.testTag("hero_academy_cta")
                                        ) {
                                            Icon(
                                                Icons.Rounded.School,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Academy Portal", style = MaterialTheme.typography.labelLarge)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse(AcademyCatalog.ACADEMY_URL)
                                                )
                                                context.startActivity(intent)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("hero_website_cta")
                                        ) {
                                            Icon(
                                                Icons.Rounded.Language,
                                                contentDescription = null,
                                                tint = RadiantGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Website", color = RadiantGold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Shia Event Banner
            schedule.shiaEventBanner?.let { eventText ->
                item {
                    CinematicEntrance(delayMillis = 70) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CardEmerald.copy(alpha = 0.8f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                BurnishedGold.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = RadiantGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = eventText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RadiantGold,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // 3. Live Shia Prayer Times Card
            item {
                CinematicEntrance(delayMillis = 120) {
                    Perspective3DCard(
                        cornerRadius = 24.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = BurnishedGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Next: ${schedule.nextPrayerName} ${schedule.countdownText}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = RadiantGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${schedule.city.name}, ${schedule.city.country} • Leva Qum (Maghrib 4°)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        },
                                        modifier = Modifier.testTag("detect_location_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MyLocation,
                                            contentDescription = "Use device GPS location",
                                            tint = TurquoiseGlow
                                        )
                                    }
                                    IconButton(
                                        onClick = { showCityPicker = true },
                                        modifier = Modifier.testTag("pick_city_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = "Select international city",
                                            tint = RadiantGold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            GoldOrnamentalDivider()
                            Spacer(modifier = Modifier.height(14.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(schedule.prayers) { item ->
                                    val highlight = item.isNext
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (highlight) BurnishedGold.copy(alpha = 0.22f) else ObsidianEmerald.copy(alpha = 0.55f),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (highlight) BurnishedGold else Color.White.copy(alpha = 0.08f)
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = item.arabicName,
                                                style = quranArabicTextStyle(15f),
                                                color = if (highlight) RadiantGold else SoftTealMint
                                            )
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onBackground
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = item.formattedTime,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (highlight) RadiantGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Quick 3D Toolkit Grid
            item {
                CinematicEntrance(delayMillis = 160) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OrnamentalSectionHeader(
                            title = "Shia Toolkit & Study",
                            subtitle = "Quran, Duas, Qibla, Tasbeeh & Qaida",
                            icon = Icons.Rounded.Star
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickAction3DTile(
                                title = "Holy Quran",
                                subtitle = "Mushaf & Tajweed",
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                accent = RadiantGold,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tile_quran"),
                                onClick = onNavigateQuran
                            )
                            QuickAction3DTile(
                                title = "Duas & Ziyarat",
                                subtitle = "Kumayl, Ashura, Faraj",
                                icon = Icons.Rounded.AutoAwesome,
                                accent = SoftTealMint,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tile_duas"),
                                onClick = onNavigateDuas
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            QuickAction3DTile(
                                title = "3D Qibla & Tasbeeh",
                                subtitle = "Compass & Zahra (SA)",
                                icon = Icons.Rounded.Explore,
                                accent = TurquoiseGlow,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tile_qibla"),
                                onClick = onNavigateQibla
                            )
                            QuickAction3DTile(
                                title = "Academy Hub",
                                subtitle = "Students & Teachers",
                                icon = Icons.Rounded.School,
                                accent = BurnishedGold,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("tile_academy"),
                                onClick = onNavigateAcademy
                            )
                        }
                    }
                }
            }

            // 5. Quranic Artwork & Daily Hadith of Imam Ja'far al-Sadiq (AS)
            item {
                CinematicEntrance(delayMillis = 210) {
                    Perspective3DCard(
                        cornerRadius = 24.dp,
                        onClick = onNavigateQuran,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(145.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_quran_rahal),
                                    contentDescription = "Illuminated Holy Quran on walnut rahal",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(Color.Transparent, ObsidianEmerald.copy(alpha = 0.92f))
                                            )
                                        )
                                )
                                Text(
                                    text = "Hadith of Imam Ja'far al-Sadiq (AS)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantGold,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(16.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "يَنْبَغِي لِلْمُؤْمِنِ أَنْ لَا يَمُوتَ حَتَّى يَتَعَلَّمَ الْقُرْآنَ أَوْ يَكُونَ فِي تَعَلُّمِهِ",
                                    style = quranArabicTextStyle(22f),
                                    color = RadiantGold,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = "\"It is befitting for a believer not to leave this world until they have learned the Holy Quran or are actively engaged in learning it.\" — Al-Kafi",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                FilledTonalButton(
                                    onClick = onNavigateAcademy,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("home_enroll_trial_btn")
                                ) {
                                    Text("Book Free Trial Class Worldwide")
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }

    if (showCityPicker) {
        AlertDialog(
            onDismissRequest = { showCityPicker = false },
            title = { Text("Select City (International)", style = MaterialTheme.typography.titleLarge) },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ShiaPrayerCalculator.internationalCities) { city ->
                        val selected = city.name == schedule.city.name
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) BurnishedGold.copy(alpha = 0.2f) else CardEmerald.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectCity(city)
                                    showCityPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = city.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) RadiantGold else MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = city.country,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = city.timeZoneId.substringAfter("/"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftTealMint
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCityPicker = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun QuickAction3DTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Perspective3DCard(
        cornerRadius = 22.dp,
        glowColor = accent,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
