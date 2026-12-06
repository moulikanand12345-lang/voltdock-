package com.example.ui.widgets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTextColorPreset
import com.example.system.BatteryTelemetry
import com.example.system.ClockSnapshot
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightCrimsonDim
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.NightCrimsonSurface
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ClockWidgetView(
    style: ClockStyle,
    now: ClockSnapshot,
    battery: BatteryTelemetry,
    nextAlarmLabel: String?,
    accentColor: Color,
    clockFont: ClockFontOption = ClockFontOption.STYLE_DEFAULT,
    clockTextColor: ClockTextColorPreset = ClockTextColorPreset.CRISP_WHITE,
    clockBackground: ClockBackgroundPreset = ClockBackgroundPreset.OBSIDIAN_SLATE,
    isNightTint: Boolean,
    use24Hour: Boolean,
    showSeconds: Boolean,
    modifier: Modifier = Modifier
) {
    val activeAccent = if (isNightTint) NightCrimsonPrimary else accentColor
    val primaryText = if (isNightTint) {
        NightCrimsonPrimary
    } else {
        clockTextColor.color ?: activeAccent
    }
    val secondaryText = if (isNightTint) NightCrimsonDim else DockTextSecondary
    val cardBg = if (isNightTint) NightCrimsonSurface else clockBackground.surfaceColor
    val cardElevated = if (isNightTint) {
        Color(0xFF1E0808)
    } else {
        Color(
            red = (cardBg.red + 0.05f).coerceAtMost(1f),
            green = (cardBg.green + 0.05f).coerceAtMost(1f),
            blue = (cardBg.blue + 0.07f).coerceAtMost(1f),
            alpha = 1f
        )
    }
    val borderColor = if (isNightTint) NightCrimsonDim.copy(alpha = 0.45f) else DockBorder

    val resolvedFont: FontFamily = clockFont.fontFamily ?: when (style) {
        ClockStyle.FLIP_CHRONOS -> JetBrainsMonoFamily
        ClockStyle.SOLAR_ANALOG -> SpaceGroteskFamily
        ClockStyle.EDITORIAL_MONO -> SpaceGroteskFamily
        ClockStyle.MINIMAL_HORIZON -> OutfitFamily
        ClockStyle.ORBIT_RING -> SpaceGroteskFamily
        ClockStyle.NEON_MATRIX -> OrbitronFamily
        ClockStyle.CHRONO_SPLIT -> SpaceGroteskFamily
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(cardBg.copy(alpha = 0.96f), cardBg.copy(alpha = 0.72f))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(28.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val compact = maxHeight < 210.dp || maxWidth < 260.dp

        when (style) {
            ClockStyle.FLIP_CHRONOS -> FlipChronosClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                tileBg = cardElevated,
                borderColor = borderColor,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                compact = compact
            )

            ClockStyle.SOLAR_ANALOG -> SolarAnalogClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                showSeconds = showSeconds,
                maxContainerSide = min(maxWidth, maxHeight),
                compact = compact
            )

            ClockStyle.EDITORIAL_MONO -> EditorialMonoClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                compact = compact
            )

            ClockStyle.MINIMAL_HORIZON -> MinimalHorizonClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                compact = compact
            )

            ClockStyle.ORBIT_RING -> OrbitRingClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                maxContainerSide = min(maxWidth, maxHeight),
                compact = compact
            )

            ClockStyle.NEON_MATRIX -> NeonMatrixClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                compact = compact
            )

            ClockStyle.CHRONO_SPLIT -> ChronoSplitClock(
                now = now,
                nextAlarmLabel = nextAlarmLabel,
                battery = battery,
                accent = activeAccent,
                primaryText = primaryText,
                secondaryText = secondaryText,
                fontFamily = resolvedFont,
                use24Hour = use24Hour,
                showSeconds = showSeconds,
                compact = compact
            )
        }
    }
}

@Composable
private fun FlipChronosClock(
    now: ClockSnapshot,
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    tileBg: Color,
    borderColor: Color,
    fontFamily: FontFamily,
    use24Hour: Boolean,
    showSeconds: Boolean,
    compact: Boolean
) {
    val hourNum = if (use24Hour) now.hour24 else {
        val h = now.hour24 % 12
        if (h == 0) 12 else h
    }
    val hourStr = String.format(Locale.US, "%02d", hourNum)
    val minuteStr = String.format(Locale.US, "%02d", now.minute)
    val secondStr = String.format(Locale.US, "%02d", now.second)
    val amPm = if (now.hour24 < 12) "AM" else "PM"
    val dateStr = now.format("EEE, MMM d").uppercase(Locale.getDefault())

    val digitSize = if (compact) 42.sp else 70.sp
    val tileHeight = if (compact) 76.dp else 126.dp

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dateStr,
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 10.sp else 13.sp,
                fontWeight = FontWeight.Medium,
                color = secondaryText,
                letterSpacing = 1.2.sp
            )
            if (!use24Hour) {
                Text(
                    text = amPm,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 10.sp else 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlipTile(
                value = hourStr,
                textColor = primaryText,
                tileBg = tileBg,
                borderColor = borderColor,
                fontFamily = fontFamily,
                fontSize = digitSize,
                modifier = Modifier
                    .weight(1f)
                    .height(tileHeight)
            )

            FlipTile(
                value = minuteStr,
                textColor = accent,
                tileBg = tileBg,
                borderColor = borderColor,
                fontFamily = fontFamily,
                fontSize = digitSize,
                modifier = Modifier
                    .weight(1f)
                    .height(tileHeight)
            )

            if (showSeconds && !compact) {
                FlipTile(
                    value = secondStr,
                    textColor = secondaryText,
                    tileBg = tileBg.copy(alpha = 0.7f),
                    borderColor = borderColor,
                    fontFamily = fontFamily,
                    fontSize = 26.sp,
                    modifier = Modifier
                        .width(56.dp)
                        .height(74.dp)
                )
            }
        }

        ClockFooterRow(
            nextAlarmLabel = nextAlarmLabel,
            battery = battery,
            accent = accent,
            secondaryText = secondaryText,
            compact = compact
        )
    }
}

@Composable
private fun FlipTile(
    value: String,
    textColor: Color,
    tileBg: Color,
    borderColor: Color,
    fontFamily: FontFamily,
    fontSize: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        tileBg.copy(alpha = 0.98f),
                        tileBg.copy(alpha = 0.78f)
                    )
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(18.dp)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = value,
            transitionSpec = {
                (slideInVertically { -it / 3 } + fadeIn()) togetherWith
                    (slideOutVertically { it / 3 } + fadeOut())
            },
            label = "flip_digit"
        ) { digit ->
            Text(
                text = digit,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                color = textColor,
                letterSpacing = (-2).sp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.Black.copy(alpha = 0.5f))
        )
    }
}

@Composable
private fun SolarAnalogClock(
    now: ClockSnapshot,
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    showSeconds: Boolean,
    maxContainerSide: Dp,
    compact: Boolean
) {
    val dialSize = (maxContainerSide - (if (compact) 48.dp else 72.dp)).coerceAtLeast(88.dp)
    val dayStr = now.format("EEE d").uppercase(Locale.getDefault())

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = dayStr,
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 10.sp else 12.sp,
                color = accent,
                letterSpacing = 1.sp
            )
            Text(
                text = "${battery.levelPercent}%",
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 10.sp else 12.sp,
                color = secondaryText
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(dialSize)
                    .aspectRatio(1f)
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 8f

                val sweep = (battery.levelPercent / 100f) * 360f
                drawArc(
                    color = secondaryText.copy(alpha = 0.16f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent.copy(alpha = 0.65f),
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )

                val tickOuter = radius - 8.dp.toPx()
                for (i in 0 until 60) {
                    val isHour = i % 5 == 0
                    val angleRad = Math.toRadians((i * 6.0) - 90.0)
                    val tickLen = if (isHour) 10.dp.toPx() else 4.dp.toPx()
                    val start = Offset(
                        center.x + (tickOuter - tickLen) * cos(angleRad).toFloat(),
                        center.y + (tickOuter - tickLen) * sin(angleRad).toFloat()
                    )
                    val end = Offset(
                        center.x + tickOuter * cos(angleRad).toFloat(),
                        center.y + tickOuter * sin(angleRad).toFloat()
                    )
                    drawLine(
                        color = if (isHour) primaryText else secondaryText.copy(alpha = 0.45f),
                        start = start,
                        end = end,
                        strokeWidth = if (isHour) 2.4.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                val hourFraction = (now.hour24 % 12) + (now.minute / 60f)
                val hourRad = Math.toRadians((hourFraction * 30.0) - 90.0)
                drawLine(
                    color = primaryText,
                    start = center,
                    end = Offset(
                        center.x + (radius * 0.46f) * cos(hourRad).toFloat(),
                        center.y + (radius * 0.46f) * sin(hourRad).toFloat()
                    ),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )

                val minuteFraction = now.minute + (now.second / 60f)
                val minRad = Math.toRadians((minuteFraction * 6.0) - 90.0)
                drawLine(
                    color = primaryText.copy(alpha = 0.92f),
                    start = center,
                    end = Offset(
                        center.x + (radius * 0.70f) * cos(minRad).toFloat(),
                        center.y + (radius * 0.70f) * sin(minRad).toFloat()
                    ),
                    strokeWidth = 3.2.dp.toPx(),
                    cap = StrokeCap.Round
                )

                if (showSeconds) {
                    val secRad = Math.toRadians((now.second * 6.0) - 90.0)
                    val tailRad = secRad + Math.PI
                    drawLine(
                        color = accent,
                        start = Offset(
                            center.x + (radius * 0.16f) * cos(tailRad).toFloat(),
                            center.y + (radius * 0.16f) * sin(tailRad).toFloat()
                        ),
                        end = Offset(
                            center.x + (radius * 0.78f) * cos(secRad).toFloat(),
                            center.y + (radius * 0.78f) * sin(secRad).toFloat()
                        ),
                        strokeWidth = 1.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(color = accent, radius = 4.5.dp.toPx(), center = center)
            }
        }

        ClockFooterRow(
            nextAlarmLabel = nextAlarmLabel,
            battery = battery,
            accent = accent,
            secondaryText = secondaryText,
            compact = compact
        )
    }
}

@Composable
private fun EditorialMonoClock(
    now: ClockSnapshot,
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    fontFamily: FontFamily,
    use24Hour: Boolean,
    showSeconds: Boolean,
    compact: Boolean
) {
    val hourNum = if (use24Hour) now.hour24 else {
        val h = now.hour24 % 12
        if (h == 0) 12 else h
    }
    val hourStr = String.format(Locale.US, "%02d", hourNum)
    val minuteStr = String.format(Locale.US, "%02d", now.minute)
    val secondStr = String.format(Locale.US, "%02d", now.second)
    val dayFull = now.format("EEEE")
    val dateFull = now.format("MMM dd").uppercase(Locale.getDefault())

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = hourStr,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 46.sp else 76.sp,
                lineHeight = if (compact) 46.sp else 72.sp,
                letterSpacing = (-3).sp,
                color = primaryText
            )
            Text(
                text = minuteStr,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 46.sp else 76.sp,
                lineHeight = if (compact) 46.sp else 72.sp,
                letterSpacing = (-3).sp,
                color = accent,
                modifier = Modifier.padding(start = if (compact) 14.dp else 26.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxHeight()
                .padding(vertical = 4.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = dayFull,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 11.sp else 14.sp,
                    color = primaryText
                )
                Text(
                    text = dateFull,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = secondaryText
                )
            }

            if (showSeconds) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = ":${secondStr}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 12.sp else 16.sp,
                        color = accent
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                if (nextAlarmLabel != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Next alarm",
                            tint = accent,
                            modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = nextAlarmLabel,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = if (compact) 9.sp else 11.sp,
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (battery.isCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Charging",
                            tint = accent,
                            modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                        )
                    }
                    Text(
                        text = "${battery.levelPercent}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = secondaryText
                    )
                }
            }
        }
    }
}

@Composable
private fun MinimalHorizonClock(
    now: ClockSnapshot,
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    fontFamily: FontFamily,
    use24Hour: Boolean,
    showSeconds: Boolean,
    compact: Boolean
) {
    val pattern = when {
        use24Hour && showSeconds -> "HH:mm:ss"
        use24Hour -> "HH:mm"
        showSeconds -> "h:mm:ss"
        else -> "h:mm"
    }
    val timeText = now.format(pattern)
    val amPm = if (use24Hour) "" else if (now.hour24 < 12) "AM" else "PM"
    val dateLine = now.format("EEEE, MMMM d")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(2.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timeText,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 36.sp else if (showSeconds) 54.sp else 70.sp,
                    letterSpacing = (-1.5).sp,
                    color = primaryText
                )
                if (amPm.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = amPm,
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 13.sp else 19.sp,
                        color = accent,
                        modifier = Modifier.padding(bottom = if (compact) 6.dp else 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(if (compact) 6.dp else 12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                accent,
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))

            Text(
                text = dateLine,
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.Medium,
                fontSize = if (compact) 11.sp else 15.sp,
                color = secondaryText
            )
        }

        ClockFooterRow(
            nextAlarmLabel = nextAlarmLabel,
            battery = battery,
            accent = accent,
            secondaryText = secondaryText,
            compact = compact
        )
    }
}

@Composable
internal fun ClockFooterRow(
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    secondaryText: Color,
    compact: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (nextAlarmLabel != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Alarm,
                    contentDescription = "Next alarm",
                    tint = accent,
                    modifier = Modifier.size(if (compact) 12.dp else 15.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    text = nextAlarmLabel,
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Text(
                text = "NO ALARM SET",
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 9.sp else 11.sp,
                color = secondaryText.copy(alpha = 0.65f)
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (battery.isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging active",
                    tint = accent,
                    modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                )
            }
            val wattText = battery.estimatedWatts?.let {
                " · ${String.format(Locale.US, "%.1f", it)}W"
            } ?: ""
            Text(
                text = "${battery.levelPercent}%$wattText",
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 10.sp else 12.sp,
                color = if (battery.isCharging) accent else secondaryText
            )
        }
    }
}
