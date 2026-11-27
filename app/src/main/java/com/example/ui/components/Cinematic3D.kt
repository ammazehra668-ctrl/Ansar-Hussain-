package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.DeepBronzeGold
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.VelvetEmerald
import kotlin.math.cos
import kotlin.math.sin

/**
 * Animated cinematic Islamic sacred geometry backdrop with rotating Rub el Hizb octagram,
 * orbital golden rings, and luminous drifting particles.
 */
@Composable
fun SacredGeometryBackdrop(
    modifier: Modifier = Modifier,
    accentAlpha: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "sacred_backdrop")
    val slowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 72000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_rotation"
    )
    val counterRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 54000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mandala_counter"
    )
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_breathe"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    ObsidianEmerald,
                    VelvetEmerald,
                    Color(0xFF071915),
                    ObsidianEmerald
                )
            )
        )

        val haloCenter = Offset(w * 0.5f, h * 0.16f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BurnishedGold.copy(alpha = 0.16f * accentAlpha),
                    TurquoiseGlow.copy(alpha = 0.06f * accentAlpha),
                    Color.Transparent
                ),
                center = haloCenter,
                radius = w * 0.65f * breathe
            ),
            radius = w * 0.65f * breathe,
            center = haloCenter
        )

        // Subtle rotating Rub el Hizb octagram at upper right
        val mandalaCenter = Offset(w * 0.84f, h * 0.14f)
        val starRadius = w * 0.28f
        rotate(degrees = slowRotation, pivot = mandalaCenter) {
            val rectPath1 = Path().apply {
                moveTo(mandalaCenter.x - starRadius, mandalaCenter.y - starRadius)
                lineTo(mandalaCenter.x + starRadius, mandalaCenter.y - starRadius)
                lineTo(mandalaCenter.x + starRadius, mandalaCenter.y + starRadius)
                lineTo(mandalaCenter.x - starRadius, mandalaCenter.y + starRadius)
                close()
            }
            drawPath(
                path = rectPath1,
                color = BurnishedGold.copy(alpha = 0.09f * accentAlpha),
                style = Stroke(width = 1.5f)
            )
            rotate(degrees = 45f, pivot = mandalaCenter) {
                drawPath(
                    path = rectPath1,
                    color = RadiantGold.copy(alpha = 0.09f * accentAlpha),
                    style = Stroke(width = 1.5f)
                )
            }
        }

        rotate(degrees = counterRotation, pivot = mandalaCenter) {
            drawCircle(
                color = TurquoiseGlow.copy(alpha = 0.08f * accentAlpha),
                radius = starRadius * 1.18f,
                center = mandalaCenter,
                style = Stroke(width = 1.2f)
            )
        }

        // Drifting golden light motes
        val moteCount = 14
        for (i in 0 until moteCount) {
            val phase = (slowRotation / 360f + i * 0.071f) % 1f
            val x = ((i * 97 + 41) % 100) / 100f * w + sin(phase * 6.28f) * 18f
            val y = ((1f - phase + (i * 0.13f)) % 1f) * h
            val r = (1.5f + (i % 3) * 1.1f)
            drawCircle(
                color = RadiantGold.copy(alpha = (0.14f + 0.12f * cos(phase * 6.28f)) * accentAlpha),
                radius = r,
                center = Offset(x, y)
            )
        }
    }
}

/**
 * 3D perspective elevated card with spring press physics, specular gold rim, and layered depth.
 */
@Composable
fun Perspective3DCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 24.dp,
    glowColor: Color = BurnishedGold,
    surfaceBrush: Brush = Brush.linearGradient(
        colors = listOf(
            CardEmerald.copy(alpha = 0.94f),
            Color(0xFF0E2621).copy(alpha = 0.96f)
        )
    ),
    content: @Composable BoxScope.() -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val density = LocalDensity.current.density

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "card_scale"
    )
    val tiltX by animateFloatAsState(
        targetValue = if (pressed) 4.5f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_tilt_x"
    )

    val interactionModifier = if (onClick != null) {
        Modifier.pointerInput(onClick) {
            detectTapGestures(
                onPress = {
                    pressed = true
                    val released = tryAwaitRelease()
                    pressed = false
                    if (released) onClick()
                }
            )
        }
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationX = tiltX
                cameraDistance = 14f * density
            }
            .then(interactionModifier),
        shape = RoundedCornerShape(cornerRadius),
        color = Color.Transparent,
        tonalElevation = 6.dp,
        shadowElevation = 14.dp,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    glowColor.copy(alpha = 0.55f),
                    DeepBronzeGold.copy(alpha = 0.16f),
                    TurquoiseGlow.copy(alpha = 0.25f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(cornerRadius))
                .background(surfaceBrush)
        ) {
            content()
        }
    }
}

@Composable
fun OrnamentalSectionHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BurnishedGold.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = RadiantGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun GoldOrnamentalDivider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        BurnishedGold.copy(alpha = 0.5f),
                        TurquoiseGlow.copy(alpha = 0.35f),
                        Color.Transparent
                    )
                )
            )
    )
}

@Composable
fun CinematicEntrance(
    delayMillis: Int = 0,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) kotlinx.coroutines.delay(delayMillis.toLong())
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(260)) +
            slideInVertically(
                initialOffsetY = { it / 8 },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
    ) {
        content()
    }
}
