package com.example.ui.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherWidgetStyle
import com.example.data.weather.WeatherCondition
import com.example.data.weather.WeatherSnapshot
import com.example.data.weather.WeatherUiState
import com.example.data.weather.formatTemp
import com.example.data.weather.formatWind
import com.example.data.weather.toDisplayTemp
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockSurface
import com.example.ui.theme.DockSurfaceElevated
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightCrimsonDim
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.NightCrimsonSurface
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherWidgetView(
    style: WeatherWidgetStyle,
    weatherState: WeatherUiState,
    unit: TemperatureUnit,
    accentColor: Color,
    isNightTint: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = if (isNightTint) NightCrimsonPrimary else accentColor
    val primaryText = if (isNightTint) NightCrimsonPrimary else DockTextPrimary
    val secondaryText = if (isNightTint) NightCrimsonDim else DockTextSecondary
    val cardBg = if (isNightTint) NightCrimsonSurface else DockSurface
    val chipBg = if (isNightTint) Color(0xFF1F0909) else DockSurfaceElevated
    val borderColor = if (isNightTint) NightCrimsonDim.copy(alpha = 0.45f) else DockBorder

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(cardBg.copy(alpha = 0.92f), cardBg.copy(alpha = 0.65f))
                )
            )
            .border(1.dp, borderColor, RoundedCornerShape(28.dp))
            .padding(16.dp)
    ) {
        val compact = maxHeight < 210.dp || maxWidth < 260.dp
        val fullscreen = maxWidth >= 520.dp && maxHeight >= 230.dp

        when (weatherState) {
            is WeatherUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            color = activeAccent,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Syncing live weather…",
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 12.sp,
                            color = secondaryText
                        )
                    }
                }
            }

            is WeatherUiState.Error -> {
                val cached = weatherState.cached
                if (cached != null) {
                    WeatherContentByStyle(
                        style = style,
                        snapshot = cached,
                        unit = unit,
                        accent = activeAccent,
                        primaryText = primaryText,
                        secondaryText = secondaryText,
                        chipBg = chipBg,
                        isNightTint = isNightTint,
                        compact = compact,
                        fullscreen = fullscreen,
                        isStale = true,
                        onRefresh = onRefresh
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Weather unavailable",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = primaryText
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = weatherState.message,
                            fontFamily = PlusJakartaSansFamily,
                            fontSize = 12.sp,
                            color = secondaryText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(8.dp))
                        IconButton(
                            onClick = onRefresh,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Retry weather fetch",
                                tint = activeAccent
                            )
                        }
                    }
                }
            }

            is WeatherUiState.Success -> {
                WeatherContentByStyle(
                    style = style,
                    snapshot = weatherState.snapshot,
                    unit = unit,
                    accent = activeAccent,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    chipBg = chipBg,
                    isNightTint = isNightTint,
                    compact = compact,
                    fullscreen = fullscreen,
                    isStale = false,
                    onRefresh = onRefresh
                )
            }
        }
    }
}

@Composable
private fun WeatherContentByStyle(
    style: WeatherWidgetStyle,
    snapshot: WeatherSnapshot,
    unit: TemperatureUnit,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    chipBg: Color,
    isNightTint: Boolean,
    compact: Boolean,
    fullscreen: Boolean,
    isStale: Boolean,
    onRefresh: () -> Unit
) {
    when (style) {
        WeatherWidgetStyle.ATMOSPHERE_NOW -> AtmosphereNowWidget(
            snapshot = snapshot,
            unit = unit,
            accent = accent,
            primaryText = primaryText,
            secondaryText = secondaryText,
            chipBg = chipBg,
            isNightTint = isNightTint,
            compact = compact,
            fullscreen = fullscreen,
            isStale = isStale,
            onRefresh = onRefresh
        )

        WeatherWidgetStyle.HOURLY_TIDE -> HourlyTideWidget(
            snapshot = snapshot,
            unit = unit,
            accent = accent,
            primaryText = primaryText,
            secondaryText = secondaryText,
            isNightTint = isNightTint,
            compact = compact
        )

        WeatherWidgetStyle.FIVE_DAY_OUTLOOK -> FiveDayOutlookWidget(
            snapshot = snapshot,
            unit = unit,
            accent = accent,
            primaryText = primaryText,
            secondaryText = secondaryText,
            isNightTint = isNightTint,
            compact = compact
        )
    }
}

@Composable
private fun AtmosphereNowWidget(
    snapshot: WeatherSnapshot,
    unit: TemperatureUnit,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    chipBg: Color,
    isNightTint: Boolean,
    compact: Boolean,
    fullscreen: Boolean,
    isStale: Boolean,
    onRefresh: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // City header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "City location",
                    tint = accent,
                    modifier = Modifier.size(if (compact) 13.dp else 16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = snapshot.cityName,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isStale) {
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh weather",
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Text(
                    text = "H:${snapshot.todayHighCelsius.formatTemp(unit)} L:${snapshot.todayLowCelsius.formatTemp(unit)}",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = secondaryText
                )
            }
        }

        // Main Temperature + Custom Weather Canvas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = snapshot.currentTempCelsius.formatTemp(unit),
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = when {
                        compact -> 40.sp
                        fullscreen -> 86.sp
                        else -> 64.sp
                    },
                    lineHeight = when {
                        compact -> 42.sp
                        fullscreen -> 88.sp
                        else -> 66.sp
                    },
                    letterSpacing = (-2).sp,
                    color = primaryText
                )
                Text(
                    text = snapshot.condition.label,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = when {
                        compact -> 12.sp
                        fullscreen -> 20.sp
                        else -> 16.sp
                    },
                    color = accent
                )
            }

            WeatherSymbolCanvas(
                condition = snapshot.condition,
                isDay = snapshot.isDay,
                accentColor = accent,
                isNightTint = isNightTint,
                modifier = Modifier.size(
                    when {
                        compact -> 58.dp
                        fullscreen -> 124.dp
                        else -> 94.dp
                    }
                )
            )
        }

        // Telemetry chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WeatherMiniChip(
                icon = Icons.Rounded.WaterDrop,
                label = "${snapshot.humidityPercent}%",
                chipBg = chipBg,
                accent = accent,
                textColor = secondaryText,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
            WeatherMiniChip(
                icon = Icons.Rounded.Air,
                label = snapshot.windSpeedKmh.formatWind(unit),
                chipBg = chipBg,
                accent = accent,
                textColor = secondaryText,
                compact = compact,
                modifier = Modifier.weight(1f)
            )
            if (!compact) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(chipBg)
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Feels ${snapshot.apparentTempCelsius.formatTemp(unit)}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = secondaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WeatherMiniChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    chipBg: Color,
    accent: Color,
    textColor: Color,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(chipBg)
            .padding(horizontal = if (compact) 6.dp else 10.dp, vertical = if (compact) 5.dp else 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(if (compact) 12.dp else 14.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            fontFamily = JetBrainsMonoFamily,
            fontSize = if (compact) 10.sp else 11.sp,
            color = textColor,
            maxLines = 1
        )
    }
}

@Composable
private fun HourlyTideWidget(
    snapshot: WeatherSnapshot,
    unit: TemperatureUnit,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    isNightTint: Boolean,
    compact: Boolean
) {
    val points = snapshot.hourlyNext12h.filterIndexed { index, _ -> index % 2 == 0 }.take(6)
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = snapshot.cityName,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 12.sp else 15.sp,
                    color = primaryText
                )
                Text(
                    text = "${snapshot.currentTempCelsius.formatTemp(unit)} · ${snapshot.condition.label}",
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = if (compact) 10.sp else 12.sp,
                    color = accent
                )
            }
            WeatherSymbolCanvas(
                condition = snapshot.condition,
                isDay = snapshot.isDay,
                accentColor = accent,
                isNightTint = isNightTint,
                modifier = Modifier.size(if (compact) 30.dp else 40.dp)
            )
        }

        if (points.size >= 2) {
            val temps = points.map { it.temperatureCelsius }
            val minTemp = (temps.minOrNull() ?: 0.0) - 1.5
            val maxTemp = (temps.maxOrNull() ?: 1.0) + 1.5
            val range = (maxTemp - minTemp).coerceAtLeast(1.0)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = if (compact) 6.dp else 12.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val horizontalPad = 18.dp.toPx()
                    val usableWidth = (width - horizontalPad * 2f).coerceAtLeast(1f)
                    val topPad = 14.dp.toPx()
                    val bottomPad = 16.dp.toPx()
                    val usableHeight = (height - topPad - bottomPad).coerceAtLeast(1f)

                    val coords = points.mapIndexed { idx, pt ->
                        val x = horizontalPad + (idx.toFloat() / (points.size - 1)) * usableWidth
                        val norm = ((pt.temperatureCelsius - minTemp) / range).toFloat()
                        val y = topPad + (1f - norm) * usableHeight
                        Offset(x, y)
                    }

                    // Precipitation probability faint bars at bottom
                    points.forEachIndexed { idx, pt ->
                        if (pt.precipitationProbability > 5) {
                            val x = coords[idx].x
                            val barH = (pt.precipitationProbability / 100f) * (usableHeight * 0.45f)
                            drawRoundRect(
                                color = accent.copy(alpha = 0.22f),
                                topLeft = Offset(x - 4.dp.toPx(), height - bottomPad - barH),
                                size = Size(8.dp.toPx(), barH),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }

                    // Smooth curve path
                    val path = Path().apply {
                        moveTo(coords.first().x, coords.first().y)
                        for (i in 0 until coords.size - 1) {
                            val p0 = coords[i]
                            val p1 = coords[i + 1]
                            val ctrlX = (p0.x + p1.x) / 2f
                            cubicTo(ctrlX, p0.y, ctrlX, p1.y, p1.x, p1.y)
                        }
                    }

                    drawPath(
                        path = path,
                        color = accent,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    coords.forEach { pt ->
                        drawCircle(color = Color.Black, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = accent, radius = 3.5.dp.toPx(), center = pt)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { pt ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = pt.temperatureCelsius.formatTemp(unit),
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 10.sp else 12.sp,
                            color = primaryText
                        )
                        Text(
                            text = pt.hourLabel,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = if (compact) 9.sp else 11.sp,
                            color = secondaryText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FiveDayOutlookWidget(
    snapshot: WeatherSnapshot,
    unit: TemperatureUnit,
    accent: Color,
    primaryText: Color,
    secondaryText: Color,
    isNightTint: Boolean,
    compact: Boolean
) {
    val days = snapshot.dailyForecast.take(if (compact) 4 else 5)
    val globalMin = days.minOfOrNull { it.minTemperatureCelsius } ?: 0.0
    val globalMax = days.maxOfOrNull { it.maxTemperatureCelsius } ?: 30.0
    val span = (globalMax - globalMin).coerceAtLeast(1.0)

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
                text = "${snapshot.cityName} · Outlook",
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = if (compact) 11.sp else 14.sp,
                color = primaryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = snapshot.currentTempCelsius.formatTemp(unit),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (compact) 14.sp else 18.sp,
                color = accent
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            days.forEach { day ->
                val startFrac = ((day.minTemperatureCelsius - globalMin) / span).toFloat().coerceIn(0f, 1f)
                val endFrac = ((day.maxTemperatureCelsius - globalMin) / span).toFloat().coerceIn(startFrac + 0.08f, 1f)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = day.dayLabel,
                        fontFamily = PlusJakartaSansFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = if (compact) 10.sp else 13.sp,
                        color = primaryText,
                        modifier = Modifier.width(if (compact) 38.dp else 46.dp)
                    )

                    WeatherSymbolCanvas(
                        condition = day.condition,
                        isDay = true,
                        accentColor = accent,
                        isNightTint = isNightTint,
                        modifier = Modifier.size(if (compact) 18.dp else 24.dp)
                    )

                    Text(
                        text = "${day.minTemperatureCelsius.toDisplayTemp(unit)}°",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = secondaryText,
                        modifier = Modifier.width(if (compact) 26.dp else 32.dp)
                    )

                    // Proportional Range Bar
                    Canvas(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                    ) {
                        drawRoundRect(
                            color = secondaryText.copy(alpha = 0.18f),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                        val left = startFrac * size.width
                        val barWidth = ((endFrac - startFrac) * size.width).coerceAtLeast(8.dp.toPx())
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(accent.copy(alpha = 0.5f), accent)
                            ),
                            topLeft = Offset(left, 0f),
                            size = Size(barWidth, size.height),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }

                    Text(
                        text = "${day.maxTemperatureCelsius.toDisplayTemp(unit)}°",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 10.sp else 12.sp,
                        color = primaryText,
                        modifier = Modifier.width(if (compact) 26.dp else 32.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherSymbolCanvas(
    condition: WeatherCondition,
    isDay: Boolean,
    accentColor: Color,
    isNightTint: Boolean,
    modifier: Modifier = Modifier
) {
    val sunColor = if (isNightTint) NightCrimsonPrimary else Color(0xFFFFC145)
    val cloudColor = if (isNightTint) Color(0xFFA8322A) else Color(0xFFDCE5F5)
    val rainColor = if (isNightTint) NightCrimsonPrimary else Color(0xFF60BFFF)

    val infiniteTransition = rememberInfiniteTransition(label = "weather_anim")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weather_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (condition) {
            WeatherCondition.CLEAR -> {
                if (isDay) {
                    drawSun(Offset(w * 0.5f, h * 0.5f), w * 0.24f, sunColor, pulse)
                } else {
                    drawMoon(Offset(w * 0.5f, h * 0.5f), w * 0.28f, accentColor)
                }
            }

            WeatherCondition.PARTLY_CLOUDY -> {
                if (isDay) {
                    drawSun(Offset(w * 0.65f, h * 0.34f), w * 0.16f, sunColor, pulse)
                } else {
                    drawMoon(Offset(w * 0.65f, h * 0.34f), w * 0.17f, accentColor)
                }
                drawCloud(Offset(w * 0.44f, h * 0.62f), w * 0.36f, cloudColor)
            }

            WeatherCondition.OVERCAST -> {
                drawCloud(Offset(w * 0.58f, h * 0.44f), w * 0.30f, cloudColor.copy(alpha = 0.65f))
                drawCloud(Offset(w * 0.44f, h * 0.58f), w * 0.38f, cloudColor)
            }

            WeatherCondition.FOG -> {
                drawCloud(Offset(w * 0.5f, h * 0.40f), w * 0.34f, cloudColor.copy(alpha = 0.8f))
                for (row in 0..2) {
                    val y = h * (0.64f + row * 0.12f)
                    drawLine(
                        color = cloudColor.copy(alpha = 0.7f - row * 0.15f),
                        start = Offset(w * 0.18f, y),
                        end = Offset(w * 0.82f, y),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherCondition.DRIZZLE, WeatherCondition.RAIN, WeatherCondition.SHOWERS -> {
                drawCloud(Offset(w * 0.5f, h * 0.40f), w * 0.36f, cloudColor)
                val dropCount = if (condition == WeatherCondition.DRIZZLE) 2 else 3
                for (i in 0 until dropCount) {
                    val x = w * (0.30f + i * 0.20f)
                    val offset = ((pulse + i * 0.33f) % 1f) * (h * 0.10f)
                    drawLine(
                        color = rainColor,
                        start = Offset(x, h * 0.64f + offset),
                        end = Offset(x - w * 0.05f, h * 0.80f + offset),
                        strokeWidth = w * 0.06f,
                        cap = StrokeCap.Round
                    )
                }
            }

            WeatherCondition.SNOW -> {
                drawCloud(Offset(w * 0.5f, h * 0.40f), w * 0.36f, cloudColor)
                for (i in 0..2) {
                    val x = w * (0.30f + i * 0.20f)
                    val y = h * (0.72f + ((i % 2) * 0.08f))
                    drawCircle(color = cloudColor, radius = w * 0.045f, center = Offset(x, y))
                }
            }

            WeatherCondition.THUNDERSTORM -> {
                drawCloud(Offset(w * 0.5f, h * 0.38f), w * 0.36f, cloudColor.copy(alpha = 0.85f))
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.70f)
                    lineTo(w * 0.52f, h * 0.70f)
                    lineTo(w * 0.44f, h * 0.90f)
                    lineTo(w * 0.62f, h * 0.64f)
                    lineTo(w * 0.51f, h * 0.64f)
                    close()
                }
                drawPath(path = bolt, color = sunColor)
            }
        }
    }
}

private fun DrawScope.drawSun(center: Offset, radius: Float, color: Color, phase: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(color, color.copy(alpha = 0.75f)),
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center
    )
    val rayStart = radius * 1.32f
    val rayEnd = radius * 1.72f
    val baseAngle = phase * 360.0
    for (i in 0 until 8) {
        val rad = Math.toRadians(baseAngle + i * 45.0)
        drawLine(
            color = color.copy(alpha = 0.85f),
            start = Offset(
                center.x + rayStart * cos(rad).toFloat(),
                center.y + rayStart * sin(rad).toFloat()
            ),
            end = Offset(
                center.x + rayEnd * cos(rad).toFloat(),
                center.y + rayEnd * sin(rad).toFloat()
            ),
            strokeWidth = radius * 0.22f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawMoon(center: Offset, radius: Float, color: Color) {
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(
        color = DockSurface,
        radius = radius * 0.82f,
        center = Offset(center.x + radius * 0.42f, center.y - radius * 0.24f)
    )
}

private fun DrawScope.drawCloud(center: Offset, baseWidth: Float, color: Color) {
    drawCircle(
        color = color,
        radius = baseWidth * 0.42f,
        center = Offset(center.x - baseWidth * 0.34f, center.y + baseWidth * 0.08f)
    )
    drawCircle(
        color = color,
        radius = baseWidth * 0.55f,
        center = Offset(center.x, center.y - baseWidth * 0.14f)
    )
    drawCircle(
        color = color,
        radius = baseWidth * 0.38f,
        center = Offset(center.x + baseWidth * 0.40f, center.y + baseWidth * 0.12f)
    )
    drawRoundRect(
        color = color,
        topLeft = Offset(center.x - baseWidth * 0.74f, center.y - baseWidth * 0.06f),
        size = Size(baseWidth * 1.50f, baseWidth * 0.56f),
        cornerRadius = CornerRadius(baseWidth * 0.28f, baseWidth * 0.28f)
    )
}
