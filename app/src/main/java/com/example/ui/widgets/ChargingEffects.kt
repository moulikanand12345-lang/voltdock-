package com.example.ui.widgets

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.system.BatteryTelemetry
import com.example.ui.theme.ChargeEmerald
import com.example.ui.theme.DockObsidian
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun ChargingDockEffectsOverlay(
    isCharging: Boolean,
    battery: BatteryTelemetry,
    accentColor: Color,
    isNightTint: Boolean,
    enabled: Boolean,
    surgeTriggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (!enabled) return

    val activeColor = when {
        isNightTint -> NightCrimsonPrimary
        isCharging -> ChargeEmerald
        else -> accentColor
    }
    val secondaryColor = if (isNightTint) NightCrimsonPrimary.copy(alpha = 0.6f) else accentColor

    var previousCharging by remember { mutableStateOf(false) }
    var showSurgeBanner by remember { mutableStateOf(false) }
    val surgeIntensity = remember { Animatable(0f) }
    val waveLevelAnim = remember { Animatable(0f) }

    LaunchedEffect(isCharging, surgeTriggerKey) {
        val newlyPlugged = isCharging && !previousCharging
        previousCharging = isCharging

        if (newlyPlugged || surgeTriggerKey > 0) {
            showSurgeBanner = true
            surgeIntensity.snapTo(0f)
            waveLevelAnim.snapTo(0f)
            surgeIntensity.animateTo(1f, animationSpec = tween(550, easing = FastOutSlowInEasing))
            waveLevelAnim.animateTo(
                targetValue = (battery.levelPercent / 100f).coerceIn(0.18f, 0.92f),
                animationSpec = tween(1400, easing = FastOutSlowInEasing)
            )
            delay(1300L)
            showSurgeBanner = false
            surgeIntensity.animateTo(0f, animationSpec = tween(1000, easing = FastOutSlowInEasing))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "charging_ambient")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "border_sweep"
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )
    val breathe by infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe"
    )

    val surge = surgeIntensity.value
    val showAmbient = isCharging || surge > 0.01f

    if (showAmbient) {
        Box(modifier = modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cornerPx = 28.dp.toPx()

                // 1. Liquid charging progress wave during initial surge + soft bottom pulse while charging
                val waveAlpha = if (surge > 0.01f) surge * 0.24f else if (isCharging) 0.06f else 0f
                if (waveAlpha > 0.005f) {
                    val fillFraction = if (surge > 0.01f) waveLevelAnim.value else 0.09f
                    val baseY = size.height * (1f - fillFraction)
                    val amplitude = (if (surge > 0.01f) 14.dp else 5.dp).toPx()

                    val primaryWave = Path().apply {
                        moveTo(0f, size.height)
                        lineTo(0f, baseY)
                        val step = 18f
                        var x = 0f
                        while (x <= size.width + step) {
                            val normX = x / size.width
                            val y = baseY + sin(normX * 2.5f * PI.toFloat() + wavePhase) * amplitude
                            lineTo(x, y)
                            x += step
                        }
                        lineTo(size.width, size.height)
                        close()
                    }

                    drawPath(
                        path = primaryWave,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                activeColor.copy(alpha = waveAlpha),
                                secondaryColor.copy(alpha = waveAlpha * 0.2f),
                                Color.Transparent
                            ),
                            startY = baseY,
                            endY = size.height
                        )
                    )

                    // Luminous wave crest line during surge
                    if (surge > 0.05f) {
                        val crestPath = Path().apply {
                            val step = 18f
                            var x = 0f
                            var first = true
                            while (x <= size.width + step) {
                                val normX = x / size.width
                                val y = baseY + sin(normX * 2.5f * PI.toFloat() + wavePhase) * amplitude
                                if (first) {
                                    moveTo(x, y)
                                    first = false
                                } else {
                                    lineTo(x, y)
                                }
                                x += step
                            }
                        }
                        drawPath(
                            path = crestPath,
                            color = activeColor.copy(alpha = surge * 0.72f),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                }

                // 2. Sweeping glowing border effect
                val borderAlpha = if (surge > 0.01f) {
                    (breathe + surge * 0.65f).coerceIn(0f, 0.95f)
                } else {
                    breathe * 0.55f
                }
                val strokeWidth = if (surge > 0.01f) (2.dp + 2.dp * surge).toPx() else 1.8.dp.toPx()

                rotate(degrees = sweepAngle, pivot = center) {
                    val sweepBrush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            activeColor.copy(alpha = borderAlpha * 0.3f),
                            activeColor.copy(alpha = borderAlpha),
                            secondaryColor.copy(alpha = borderAlpha * 0.85f),
                            Color.Transparent
                        ),
                        center = center
                    )
                    drawRoundRect(
                        brush = sweepBrush,
                        topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f),
                        size = Size(size.width - strokeWidth, size.height - strokeWidth),
                        cornerRadius = CornerRadius(cornerPx, cornerPx),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }

            // Floating Surge Pill when charging begins
            AnimatedVisibility(
                visible = showSurgeBanner,
                enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.88f, animationSpec = tween(260)),
                exit = fadeOut(tween(400)) + scaleOut(targetScale = 0.92f, animationSpec = tween(400)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(DockObsidian.copy(alpha = 0.92f))
                        .border(1.5.dp, activeColor.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Charging started",
                        tint = activeColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    val sourceLabel = if (battery.isCharging) battery.chargeSource.label else "Charge Surge"
                    val wattText = battery.estimatedWatts?.let {
                        " · ${String.format(Locale.US, "%.1f", it)}W"
                    } ?: ""
                    Text(
                        text = "$sourceLabel · ${battery.levelPercent}%$wattText",
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = activeColor
                    )
                }
            }
        }
    }
}
