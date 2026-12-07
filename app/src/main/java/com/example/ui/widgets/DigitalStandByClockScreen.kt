package com.example.ui.widgets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockTextColorPreset
import com.example.system.BatteryTelemetry
import com.example.system.ClockSnapshot
import com.example.ui.theme.ChargeEmerald
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightBlack
import com.example.ui.theme.NightCrimsonDim
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.NightCrimsonSurface
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.util.Locale

/**
 * Core StandBy digital clock face featuring bold edge-to-edge typography,
 * customizable fonts, digit colors, clock backgrounds, and Night Vision support.
 */
@Composable
fun DigitalStandByClockScreen(
    now: ClockSnapshot,
    battery: BatteryTelemetry,
    nextAlarmLabel: String?,
    accentColor: Color,
    clockFont: ClockFontOption,
    clockTextColor: ClockTextColorPreset,
    clockBackground: ClockBackgroundPreset,
    isNightTint: Boolean,
    use24Hour: Boolean,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    val activeAccent = if (isNightTint) NightCrimsonPrimary else accentColor
    val digitColor = if (isNightTint) {
        NightCrimsonPrimary
    } else {
        clockTextColor.color ?: activeAccent
    }
    val secondaryText = if (isNightTint) NightCrimsonDim else DockTextSecondary
    val resolvedFont: FontFamily = clockFont.fontFamily ?: SpaceGroteskFamily

    val bgPrimary = if (isNightTint) NightCrimsonSurface else clockBackground.surfaceColor
    val bgDeep = if (isNightTint) NightBlack else Color(
        red = (bgPrimary.red * 0.45f).coerceIn(0f, 1f),
        green = (bgPrimary.green * 0.45f).coerceIn(0f, 1f),
        blue = (bgPrimary.blue * 0.45f).coerceIn(0f, 1f),
        alpha = 1f
    )
    val borderColor = if (isNightTint) NightCrimsonDim.copy(alpha = 0.42f) else DockBorder

    val hourNum = if (use24Hour) now.hour24 else {
        val h = now.hour24 % 12
        if (h == 0) 12 else h
    }
    val hourStr = String.format(Locale.US, "%02d", hourNum)
    val minuteStr = String.format(Locale.US, "%02d", now.minute)
    val secondStr = String.format(Locale.US, "%02d", now.second)
    val amPm = if (now.hour24 < 12) "AM" else "PM"
    val dayDateStr = now.format("EEEE · MMM d").uppercase(Locale.getDefault())

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        bgPrimary,
                        bgDeep
                    )
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(28.dp))
            .testTag("digital_standby_clock_screen")
    ) {
        val isCompact = maxHeight < 210.dp || maxWidth < 340.dp
        val isFullscreen = maxWidth >= 520.dp && maxHeight >= 230.dp

        val digitFontSize = when {
            isCompact -> 48.sp
            isFullscreen -> 122.sp
            else -> 82.sp
        }
        val colonFontSize = when {
            isCompact -> 42.sp
            isFullscreen -> 104.sp
            else -> 70.sp
        }
        val secondsFontSize = when {
            isCompact -> 14.sp
            isFullscreen -> 30.sp
            else -> 20.sp
        }

        // Subtle atmospheric accent glow behind the center digits
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            activeAccent.copy(alpha = if (isNightTint) 0.08f else 0.13f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = if (isFullscreen) 32.dp else 18.dp,
                    vertical = if (isFullscreen) 20.dp else 14.dp
                ),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Date & Font/Format badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dayDateStr,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isCompact) 11.sp else if (isFullscreen) 16.sp else 13.sp,
                    letterSpacing = 1.4.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!use24Hour) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(activeAccent.copy(alpha = 0.16f))
                                .border(1.dp, activeAccent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = if (isCompact) 7.dp else 11.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = amPm,
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (isCompact) 10.sp else if (isFullscreen) 14.sp else 12.sp,
                                color = activeAccent
                            )
                        }
                    }

                    if (isFullscreen) {
                        Text(
                            text = clockFont.displayName.uppercase(Locale.US),
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 11.sp,
                            color = secondaryText.copy(alpha = 0.75f),
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Center colossal digital clock readout
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = hourStr,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "digital_hour"
                ) { h ->
                    Text(
                        text = h,
                        fontFamily = resolvedFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = digitFontSize,
                        lineHeight = digitFontSize,
                        letterSpacing = (-3).sp,
                        color = digitColor,
                        maxLines = 1
                    )
                }

                // Blinking-feeling luminous separator (subtle alpha pulse on even/odd seconds)
                val colonAlpha = if (!showSeconds || now.second % 2 == 0) 0.95f else 0.42f
                Text(
                    text = ":",
                    fontFamily = resolvedFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = colonFontSize,
                    lineHeight = colonFontSize,
                    color = activeAccent.copy(alpha = colonAlpha),
                    modifier = Modifier.padding(
                        horizontal = if (isFullscreen) 10.dp else 4.dp,
                        vertical = 4.dp
                    )
                )

                AnimatedContent(
                    targetState = minuteStr,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "digital_minute"
                ) { m ->
                    Text(
                        text = m,
                        fontFamily = resolvedFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = digitFontSize,
                        lineHeight = digitFontSize,
                        letterSpacing = (-3).sp,
                        color = digitColor,
                        maxLines = 1
                    )
                }

                if (showSeconds) {
                    Spacer(Modifier.width(if (isFullscreen) 14.dp else 6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(if (isFullscreen) 16.dp else 10.dp))
                            .background(activeAccent.copy(alpha = 0.14f))
                            .border(
                                1.dp,
                                activeAccent.copy(alpha = 0.35f),
                                RoundedCornerShape(if (isFullscreen) 16.dp else 10.dp)
                            )
                            .padding(
                                horizontal = if (isFullscreen) 14.dp else 7.dp,
                                vertical = if (isFullscreen) 8.dp else 4.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = secondStr,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = secondsFontSize,
                            color = activeAccent,
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom telemetry row: Next Alarm + Charging Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = "Next alarm",
                        tint = if (nextAlarmLabel != null) activeAccent else secondaryText.copy(alpha = 0.5f),
                        modifier = Modifier.size(if (isCompact) 13.dp else 16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = nextAlarmLabel ?: "NO ALARM SET",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (isCompact) 10.sp else if (isFullscreen) 13.sp else 11.sp,
                        color = if (nextAlarmLabel != null) secondaryText else secondaryText.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val chargeColor = when {
                    isNightTint -> NightCrimsonPrimary
                    battery.isCharging -> ChargeEmerald
                    else -> secondaryText
                }
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(chargeColor.copy(alpha = 0.12f))
                        .padding(horizontal = if (isCompact) 8.dp else 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (battery.isCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging active",
                            tint = chargeColor,
                            modifier = Modifier.size(if (isCompact) 13.dp else 15.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                    }
                    val wattSuffix = battery.estimatedWatts?.let {
                        " · ${String.format(Locale.US, "%.1f", it)}W"
                    } ?: ""
                    Text(
                        text = "${battery.levelPercent}%$wattSuffix",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = if (isCompact) 10.sp else if (isFullscreen) 13.sp else 11.sp,
                        color = chargeColor
                    )
                }
            }
        }
    }
}
