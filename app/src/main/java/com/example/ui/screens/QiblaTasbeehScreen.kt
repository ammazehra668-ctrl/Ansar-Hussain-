package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.shia.DuasZiyaratData
import com.example.domain.shia.rememberCompassState
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.viewmodel.ToolkitUiState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaTasbeehScreen(
    uiState: ToolkitUiState,
    onIncrementTasbeeh: () -> Unit,
    onResetTasbeeh: () -> Unit,
    onSelectTasbeehPreset: (String) -> Unit,
    onDetectLocation: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val haptic = LocalHapticFeedback.current

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onDetectLocation()
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OrnamentalSectionHeader(
                    title = "3D Qibla & Tasbeeh",
                    subtitle = "Astrolabe Kaaba Compass & Tasbeeh-e-Zahra (SA)",
                    icon = Icons.Rounded.Explore
                )
                Spacer(modifier = Modifier.height(10.dp))
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CardEmerald.copy(alpha = 0.75f),
                    contentColor = RadiantGold,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("3D Qibla Compass") },
                        modifier = Modifier.testTag("tab_qibla")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("3D Tasbeeh") },
                        modifier = Modifier.testTag("tab_tasbeeh")
                    )
                }
            }

            if (selectedTab == 0) {
                QiblaCompassView(
                    uiState = uiState,
                    onRequestLocation = {
                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                )
            } else {
                TasbeehStudioView(
                    uiState = uiState,
                    onTap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onIncrementTasbeeh()
                    },
                    onReset = onResetTasbeeh,
                    onSelectPreset = onSelectTasbeehPreset
                )
            }
        }
    }
}

@Composable
private fun QiblaCompassView(
    uiState: ToolkitUiState,
    onRequestLocation: () -> Unit
) {
    val compass by rememberCompassState(enabled = true)
    val qiblaBearing = uiState.qiblaBearingDegrees
    val relativeAngle = ((qiblaBearing - compass.azimuthDegrees) + 360f) % 360f
    val diffFromCenter = abs(if (relativeAngle > 180f) 360f - relativeAngle else relativeAngle)
    val isAligned = compass.hasHardwareSensor && diffFromCenter <= 5f

    val haptic = LocalHapticFeedback.current
    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        wasAligned = isAligned
    }

    val dialRotation by animateFloatAsState(
        targetValue = -compass.azimuthDegrees,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "dial_rotation"
    )
    val needleRotation by animateFloatAsState(
        targetValue = qiblaBearing - compass.azimuthDegrees,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "needle_rotation"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Perspective3DCard(
                cornerRadius = 28.dp,
                glowColor = if (isAligned) EmeraldSuccess else BurnishedGold,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${uiState.localState.city.name}, ${uiState.localState.city.country}",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantGold
                            )
                            Text(
                                text = "Qibla Bearing: ${qiblaBearing.toInt()}° from True North",
                                style = MaterialTheme.typography.bodySmall,
                                color = SoftTealMint
                            )
                        }
                        IconButton(onClick = onRequestLocation) {
                            Icon(
                                Icons.Rounded.MyLocation,
                                contentDescription = "Refresh GPS for Qibla",
                                tint = TurquoiseGlow
                            )
                        }
                    }

                    // 3D Astrolabe Compass Canvas
                    Box(
                        modifier = Modifier
                            .size(265.dp)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val r = size.minDimension / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            // Outer 3D metallic halo
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        if (isAligned) EmeraldSuccess.copy(alpha = 0.25f) else BurnishedGold.copy(alpha = 0.16f),
                                        Color.Transparent
                                    ),
                                    center = center,
                                    radius = r
                                ),
                                radius = r,
                                center = center
                            )

                            // Beveled brass rim
                            drawCircle(
                                brush = Brush.linearGradient(
                                    colors = listOf(RadiantGold, DeepBronzeGold, BurnishedGold)
                                ),
                                radius = r * 0.92f,
                                center = center,
                                style = Stroke(width = 7f)
                            )

                            // Rotating compass rose ticks
                            rotate(degrees = dialRotation, pivot = center) {
                                for (deg in 0 until 360 step 15) {
                                    val rad = deg * PI / 180.0
                                    val isCardinal = deg % 90 == 0
                                    val innerR = if (isCardinal) r * 0.74f else r * 0.82f
                                    val outerR = r * 0.88f
                                    drawLine(
                                        color = if (deg == 0) RadiantGold else SoftTealMint.copy(alpha = 0.55f),
                                        start = Offset(
                                            center.x + (innerR * sin(rad)).toFloat(),
                                            center.y - (innerR * cos(rad)).toFloat()
                                        ),
                                        end = Offset(
                                            center.x + (outerR * sin(rad)).toFloat(),
                                            center.y - (outerR * cos(rad)).toFloat()
                                        ),
                                        strokeWidth = if (isCardinal) 4f else 2f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Inner sacred sanctuary ring
                            drawCircle(
                                color = CardEmerald,
                                radius = r * 0.66f,
                                center = center
                            )
                            drawCircle(
                                color = (if (isAligned) EmeraldSuccess else BurnishedGold).copy(alpha = 0.45f),
                                radius = r * 0.66f,
                                center = center,
                                style = Stroke(width = 2.5f)
                            )

                            // Qibla Pointer Needle
                            rotate(degrees = needleRotation, pivot = center) {
                                val tip = Offset(center.x, center.y - r * 0.60f)
                                val left = Offset(center.x - 16f, center.y)
                                val right = Offset(center.x + 16f, center.y)
                                val tail = Offset(center.x, center.y + r * 0.34f)
                                val needlePath = Path().apply {
                                    moveTo(tip.x, tip.y)
                                    lineTo(right.x, right.y)
                                    lineTo(center.x, center.y - 10f)
                                    lineTo(left.x, left.y)
                                    close()
                                }
                                drawPath(
                                    path = needlePath,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            if (isAligned) EmeraldSuccess else RadiantGold,
                                            BurnishedGold
                                        )
                                    )
                                )
                                drawLine(
                                    color = TurquoiseGlow.copy(alpha = 0.65f),
                                    start = center,
                                    end = tail,
                                    strokeWidth = 5f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // Center Kaaba jewel
                            drawCircle(
                                color = ObsidianEmerald,
                                radius = 16f,
                                center = center
                            )
                            drawCircle(
                                color = RadiantGold,
                                radius = 16f,
                                center = center,
                                style = Stroke(width = 3f)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isAligned) EmeraldSuccess.copy(alpha = 0.2f) else BurnishedGold.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = when {
                                !compass.hasHardwareSensor -> "True North Qibla: ${qiblaBearing.toInt()}° (Device compass sensor unavailable)"
                                isAligned -> "Aligned with Holy Kaaba (Qibla)!"
                                else -> "Rotate device slowly • ${diffFromCenter.toInt()}° off Qibla"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isAligned) EmeraldSuccess else RadiantGold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TasbeehStudioView(
    uiState: ToolkitUiState,
    onTap: () -> Unit,
    onReset: () -> Unit,
    onSelectPreset: (String) -> Unit
) {
    val presets = DuasZiyaratData.tasbeehPresets
    val activePreset = presets.firstOrNull { it.id == uiState.localState.tasbeehPresetId } ?: presets.first()
    val count = uiState.localState.tasbeehCount

    // Tasbeeh-e-Fatima Zahra (SA) automatic phrase guidance
    val activeArabicPhrase = if (activePreset.isFatimaMode) {
        when {
            count <= 34 -> "اللَّهُ أَكْبَرُ (Allāhu Akbar • $count/34)"
            count <= 67 -> "الْحَمْدُ لِلَّهِ (Alḥamdulillāh • ${count - 34}/33)"
            else -> "سُبْحَانَ اللَّهِ (Subḥānallāh • ${count - 67}/33)"
        }
    } else {
        activePreset.arabicDhikr
    }

    val beadPhase by animateFloatAsState(
        targetValue = count * 22f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "bead_phase"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Select Dhikr",
                    style = MaterialTheme.typography.labelLarge,
                    color = RadiantGold
                )
                presets.chunked(2).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            FilterChip(
                                selected = preset.id == activePreset.id,
                                onClick = { onSelectPreset(preset.id) },
                                label = {
                                    Text(
                                        text = preset.title.substringBefore(" ("),
                                        maxLines = 1
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item {
            Perspective3DCard(
                cornerRadius = 28.dp,
                glowColor = RadiantGold,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbeeh_tap_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTap() }
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = TurquoiseGlow.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "Total Lifetime: ${uiState.localState.tasbeehTotalLifetime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftTealMint,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        IconButton(
                            onClick = onReset,
                            modifier = Modifier.testTag("tasbeeh_reset_btn")
                        ) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Reset current Tasbeeh count",
                                tint = RadiantGold
                            )
                        }
                    }

                    Text(
                        text = activeArabicPhrase,
                        style = quranArabicTextStyle(22f),
                        color = RadiantGold,
                        textAlign = TextAlign.Center
                    )

                    // 3D Rotating Bead Ring Canvas
                    Box(
                        modifier = Modifier.size(210.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radiusX = size.width * 0.40f
                            val radiusY = size.height * 0.36f

                            // Luminous golden ring track
                            drawCircle(
                                color = BurnishedGold.copy(alpha = 0.25f),
                                radius = radiusX,
                                center = center,
                                style = Stroke(width = 2.5f)
                            )

                            val beadCount = 16
                            for (i in 0 until beadCount) {
                                val angleDeg = (i * (360f / beadCount) + beadPhase) % 360f
                                val rad = angleDeg * PI / 180.0
                                val x = center.x + (radiusX * sin(rad)).toFloat()
                                val y = center.y - (radiusY * cos(rad)).toFloat()
                                val depthFactor = ((cos(rad) + 1.0) / 2.0).toFloat()
                                val beadRadius = 7f + depthFactor * 7.5f

                                // 3D shaded pearl/gold bead
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            RadiantGold,
                                            BurnishedGold,
                                            DeepBronzeGold
                                        ),
                                        center = Offset(x - beadRadius * 0.3f, y - beadRadius * 0.3f),
                                        radius = beadRadius * 1.4f
                                    ),
                                    radius = beadRadius,
                                    center = Offset(x, y),
                                    alpha = 0.45f + 0.55f * depthFactor
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$count",
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "of ${activePreset.targetCount}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SoftTealMint
                            )
                        }
                    }

                    Button(
                        onClick = onTap,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BurnishedGold,
                            contentColor = ObsidianEmerald
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("tasbeeh_tap_button")
                    ) {
                        Icon(Icons.Rounded.TouchApp, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tap to Count Dhikr", style = MaterialTheme.typography.titleMedium)
                    }

                    Text(
                        text = activePreset.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
