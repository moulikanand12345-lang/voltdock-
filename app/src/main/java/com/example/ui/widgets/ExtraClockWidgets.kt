package com.example.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.unit.sp
import com.example.system.BatteryTelemetry
import com.example.system.ClockSnapshot
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import java.util.Locale

@Composable
internal fun OrbitRingClock(
    now: ClockSnapshot,
    nextAlarmLabel: String?,
    battery: BatteryTelemetry,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    fontFamily: FontFamily,
    use24Hour: Boolean,
    showSeconds: Boolean,
    maxContainerSide: Dp,
    compact: Boolean
) {
    val ringSize = (maxContainerSide - (if (compact) 34.dp else 56.dp)).coerceAtLeast(108.dp)
    val hourNum = if (use24Hour) now.hour24 else {
        val h = now.hour24 % 12
        if (h == 0) 12 else h
    }
    val timeText = String.format(Locale.US, "%02d:%02d", hourNum, now.minute)
    val dateStr = now.format("EEE, MMM d")

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dateStr.uppercase(Locale.getDefault()),
                fontFamily = JetBrainsMonoFamily,
                fontSize = if (compact) 9.sp else 11.sp,
                color = secondaryText
            )
            if (!use24Hour) {
                Text(
                    text = if (now.hour24 < 12) "AM" else "PM",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 9.sp else 11.sp,
                    color = accent
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(ringSize)
                    .aspectRatio(1f)
            ) {
                val strokeMain = (if (compact) 5.dp else 7.dp).toPx()
                val strokeInner = (if (compact) 3.5.dp else 5.dp).toPx()
                val outerPad = strokeMain / 2f + 2.dp.toPx()
                val outerSize = size.minDimension - outerPad * 2f

                // Outer ring: Seconds progress (or minute progress if seconds hidden)
                val secSweep = if (showSeconds) (now.second / 60f) * 360f else (now.minute / 60f) * 360f
                drawArc(
                    color = secondaryText.copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(outerPad, outerPad),
                    size = Size(outerSize, outerSize),
                    style = Stroke(width = strokeMain, cap = StrokeCap.Round)
                )
                drawArc(
                    color = accent,
                    startAngle = -90f,
                    sweepAngle = secSweep.coerceAtLeast(6f),
                    useCenter = false,
                    topLeft = Offset(outerPad, outerPad),
                    size = Size(outerSize, outerSize),
                    style = Stroke(width = strokeMain, cap = StrokeCap.Round)
                )

                // Inner ring: Battery charge ring
                val innerInset = outerPad + strokeMain + 6.dp.toPx()
                val innerSize = (size.minDimension - innerInset * 2f).coerceAtLeast(20f)
                val batterySweep = (battery.levelPercent / 100f) * 360f
                drawArc(
                    color = secondaryText.copy(alpha = 0.10f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(innerSize, innerSize),
                    style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                )
                drawArc(
                    color = primaryText.copy(alpha = 0.72f),
                    startAngle = -90f,
                    sweepAngle = batterySweep,
                    useCenter = false,
                    topLeft = Offset(innerInset, innerInset),
                    size = Size(innerSize, innerSize),
                    style = Stroke(width = strokeInner, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = timeText,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 24.sp else 36.sp,
                    letterSpacing = (-1).sp,
                    color = primaryText
                )
                if (showSeconds) {
                    Text(
                        text = String.format(Locale.US, ":%02d", now.second),
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (compact) 10.sp else 13.sp,
                        color = accent
                    )
                }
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
internal fun NeonMatrixClock(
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
    val timeStr = String.format(Locale.US, "%02d:%02d", hourNum, now.minute)
    val secStr = String.format(Locale.US, "%02d", now.second)
    val dateStr = now.format("EEE dd MMM").uppercase(Locale.getDefault())

    Box(modifier = Modifier.fillMaxSize()) {
        // Subtle cyber matrix grid background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 14.dp.toPx()
            var x = step
            while (x < size.width) {
                var y = step
                while (y < size.height) {
                    drawCircle(
                        color = accent.copy(alpha = 0.08f),
                        radius = 1.1.dp.toPx(),
                        center = Offset(x, y)
                    )
                    y += step
                }
                x += step
            }
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MATRIX // $dateStr",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 9.sp else 11.sp,
                    color = accent,
                    letterSpacing = 1.sp
                )
                if (!use24Hour) {
                    Text(
                        text = if (now.hour24 < 12) "AM" else "PM",
                        fontFamily = OrbitronFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 9.sp else 11.sp,
                        color = secondaryText
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = timeStr,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 38.sp else 62.sp,
                    letterSpacing = 1.5.sp,
                    color = primaryText
                )
                if (showSeconds) {
                    Spacer(Modifier.width(if (compact) 6.dp else 10.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = secStr,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 14.sp else 22.sp,
                            color = accent
                        )
                    }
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
}

@Composable
internal fun ChronoSplitClock(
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
    val minStr = String.format(Locale.US, "%02d", now.minute)
    val secStr = String.format(Locale.US, "%02d", now.second)
    val dayName = now.format("EEEE")
    val monthDay = now.format("MMM d")

    Row(
        modifier = Modifier.fillMaxSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left colossal hour block
        Box(
            modifier = Modifier
                .weight(1.05f)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hourStr,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 56.sp else 92.sp,
                letterSpacing = (-3).sp,
                color = primaryText
            )
        }

        // Luminous vertical divider
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight(0.74f)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, accent, Color.Transparent)
                    )
                )
        )

        // Right minutes + seconds + date/alarm panel
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(start = if (compact) 10.dp else 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = dayName,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 11.sp else 14.sp,
                    color = secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = monthDay.uppercase(Locale.getDefault()),
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = accent
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = minStr,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 38.sp else 60.sp,
                    letterSpacing = (-2).sp,
                    color = accent
                )
                if (showSeconds) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = secStr,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 13.sp else 20.sp,
                        color = secondaryText,
                        modifier = Modifier.padding(bottom = if (compact) 6.dp else 10.dp)
                    )
                }
            }

            Column {
                if (nextAlarmLabel != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = "Next alarm",
                            tint = accent,
                            modifier = Modifier.size(if (compact) 11.dp else 13.dp)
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
                            modifier = Modifier.size(if (compact) 12.dp else 14.dp)
                        )
                    }
                    Text(
                        text = "${battery.levelPercent}%",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = if (battery.isCharging) accent else secondaryText
                    )
                }
            }
        }
    }
}
