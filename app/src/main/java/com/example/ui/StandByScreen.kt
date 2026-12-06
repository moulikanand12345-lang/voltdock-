package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClockStyle
import com.example.data.model.NightModePolicy
import com.example.data.model.WeatherWidgetStyle
import com.example.ui.theme.ChargeEmerald
import com.example.ui.theme.DockObsidian
import com.example.ui.theme.DockSurfaceElevated
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightBlack
import com.example.ui.theme.NightCrimsonDim
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.widgets.ChargingDockEffectsOverlay
import com.example.ui.widgets.ClockWidgetView
import com.example.ui.widgets.WeatherWidgetView
import kotlinx.coroutines.delay

@Composable
fun StandByScreen(
    uiState: StandByUiState,
    onClockStyleChanged: (ClockStyle) -> Unit,
    onWeatherStyleChanged: (WeatherWidgetStyle) -> Unit,
    onCycleNightMode: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitStandBy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val isNightTint = uiState.isNightTintActive
    val accent = if (isNightTint) NightCrimsonPrimary else settings.accentPreset.color

    // Subtle OLED burn-in protection shift every minute
    val minutePhase = uiState.now.minute % 4
    val targetShiftX = if (settings.oledBurnInProtection) {
        when (minutePhase) {
            0 -> (-4).dp
            1 -> 4.dp
            2 -> 4.dp
            else -> (-4).dp
        }
    } else 0.dp
    val targetShiftY = if (settings.oledBurnInProtection) {
        when (minutePhase) {
            0 -> (-3).dp
            1 -> (-3).dp
            2 -> 3.dp
            else -> 3.dp
        }
    } else 0.dp

    val shiftX by animateDpAsState(targetShiftX, animationSpec = tween(2500), label = "oled_x")
    val shiftY by animateDpAsState(targetShiftY, animationSpec = tween(2500), label = "oled_y")

    var controlsVisible by remember { mutableStateOf(true) }
    var surgePreviewKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(controlsVisible) {
        if (controlsVisible) {
            delay(4500L)
            controlsVisible = false
        }
    }

    val clockStyles = ClockStyle.entries
    val weatherStyles = WeatherWidgetStyle.entries

    val clockPagerState = rememberPagerState(
        initialPage = clockStyles.indexOf(settings.clockStyle).coerceAtLeast(0),
        pageCount = { clockStyles.size }
    )
    val weatherPagerState = rememberPagerState(
        initialPage = weatherStyles.indexOf(settings.weatherStyle).coerceAtLeast(0),
        pageCount = { weatherStyles.size }
    )

    LaunchedEffect(settings.clockStyle) {
        val target = clockStyles.indexOf(settings.clockStyle)
        if (target >= 0 && clockPagerState.currentPage != target) {
            clockPagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(clockPagerState) {
        snapshotFlow { clockPagerState.settledPage }.collect { page ->
            val selected = clockStyles.getOrNull(page) ?: return@collect
            if (selected != settings.clockStyle) {
                onClockStyleChanged(selected)
            }
        }
    }

    LaunchedEffect(settings.weatherStyle) {
        val target = weatherStyles.indexOf(settings.weatherStyle)
        if (target >= 0 && weatherPagerState.currentPage != target) {
            weatherPagerState.animateScrollToPage(target)
        }
    }
    LaunchedEffect(weatherPagerState) {
        snapshotFlow { weatherPagerState.settledPage }.collect { page ->
            val selected = weatherStyles.getOrNull(page) ?: return@collect
            if (selected != settings.weatherStyle) {
                onWeatherStyleChanged(selected)
            }
        }
    }

    val backgroundBrush = if (isNightTint) {
        Brush.radialGradient(colors = listOf(Color(0xFF0E0202), NightBlack))
    } else {
        Brush.radialGradient(colors = listOf(Color(0xFF121824), DockObsidian))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shiftX, y = shiftY)
        ) {
            val isLandscapeOrWide = maxWidth > maxHeight || maxWidth >= 480.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Top ambient status bar
                StandByStatusStrip(
                    uiState = uiState,
                    accent = accent,
                    isNightTint = isNightTint
                )

                Spacer(Modifier.height(10.dp))

                if (isLandscapeOrWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HorizontalPager(
                                state = clockPagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("standby_clock_pager")
                            ) { page ->
                                ClockWidgetView(
                                    style = clockStyles[page],
                                    now = uiState.now,
                                    battery = uiState.battery,
                                    nextAlarmLabel = uiState.nextAlarmLabel,
                                    accentColor = settings.accentPreset.color,
                                    clockFont = settings.clockFont,
                                    clockTextColor = settings.clockTextColor,
                                    clockBackground = settings.clockBackground,
                                    isNightTint = isNightTint,
                                    use24Hour = settings.use24HourClock,
                                    showSeconds = settings.showSeconds
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            PagerDots(
                                count = clockStyles.size,
                                activeIndex = clockPagerState.currentPage,
                                activeColor = accent
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HorizontalPager(
                                state = weatherPagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("standby_weather_pager")
                            ) { page ->
                                WeatherWidgetView(
                                    style = weatherStyles[page],
                                    weatherState = uiState.weatherState,
                                    unit = settings.temperatureUnit,
                                    accentColor = settings.accentPreset.color,
                                    isNightTint = isNightTint,
                                    onRefresh = onRefreshWeather
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            PagerDots(
                                count = weatherStyles.size,
                                activeIndex = weatherPagerState.currentPage,
                                activeColor = accent
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HorizontalPager(
                                state = clockPagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("standby_clock_pager")
                            ) { page ->
                                ClockWidgetView(
                                    style = clockStyles[page],
                                    now = uiState.now,
                                    battery = uiState.battery,
                                    nextAlarmLabel = uiState.nextAlarmLabel,
                                    accentColor = settings.accentPreset.color,
                                    clockFont = settings.clockFont,
                                    clockTextColor = settings.clockTextColor,
                                    clockBackground = settings.clockBackground,
                                    isNightTint = isNightTint,
                                    use24Hour = settings.use24HourClock,
                                    showSeconds = settings.showSeconds
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            PagerDots(
                                count = clockStyles.size,
                                activeIndex = clockPagerState.currentPage,
                                activeColor = accent
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            HorizontalPager(
                                state = weatherPagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("standby_weather_pager")
                            ) { page ->
                                WeatherWidgetView(
                                    style = weatherStyles[page],
                                    weatherState = uiState.weatherState,
                                    unit = settings.temperatureUnit,
                                    accentColor = settings.accentPreset.color,
                                    isNightTint = isNightTint,
                                    onRefresh = onRefreshWeather
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            PagerDots(
                                count = weatherStyles.size,
                                activeIndex = weatherPagerState.currentPage,
                                activeColor = accent
                            )
                        }
                    }
                }
            }
        }

        // Fluid charging surge wave & glowing perimeter border
        ChargingDockEffectsOverlay(
            isCharging = uiState.battery.isCharging,
            battery = uiState.battery,
            accentColor = settings.accentPreset.color,
            isNightTint = isNightTint,
            enabled = settings.chargingAnimationsEnabled,
            surgeTriggerKey = surgePreviewKey
        )

        // Auto-hiding floating dock controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (isNightTint) Color(0xFF280808) else DockSurfaceElevated.copy(alpha = 0.94f),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onCycleNightMode,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_night_toggle")
                    ) {
                        Icon(
                            imageVector = if (isNightTint) Icons.Rounded.Bedtime else Icons.Rounded.WbSunny,
                            contentDescription = "Cycle night mode tint",
                            tint = accent
                        )
                    }

                    Text(
                        text = when (settings.nightModePolicy) {
                            NightModePolicy.AUTO_AMBIENT_LIGHT -> "Auto Tint"
                            NightModePolicy.ALWAYS_ON -> "Night Tint"
                            NightModePolicy.OFF -> "Day Tint"
                        },
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 12.sp,
                        color = if (isNightTint) NightCrimsonPrimary else DockTextPrimary
                    )

                    IconButton(
                        onClick = { surgePreviewKey++ },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_charge_fx_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Trigger charging animation",
                            tint = accent
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Open VoltDock settings",
                            tint = if (isNightTint) NightCrimsonPrimary else DockTextPrimary
                        )
                    }

                    IconButton(
                        onClick = onExitStandBy,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit StandBy mode",
                            tint = if (isNightTint) NightCrimsonPrimary else DockTextPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StandByStatusStrip(
    uiState: StandByUiState,
    accent: Color,
    isNightTint: Boolean
) {
    val battery = uiState.battery
    val textColor = if (isNightTint) NightCrimsonDim else DockTextSecondary
    val badgeColor = when {
        isNightTint -> NightCrimsonPrimary
        battery.isCharging -> ChargeEmerald
        else -> accent
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = "Power status",
                tint = badgeColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(4.dp))
            val statusLabel = if (battery.isCharging) {
                "${battery.chargeSource.label} · ${battery.levelPercent}%"
            } else {
                "StandBy Preview · ${battery.levelPercent}%"
            }
            Text(
                text = statusLabel,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = badgeColor
            )
        }

        val luxText = uiState.ambientLux?.let { "${it.toInt()} lux" } ?: "Swipe widgets"
        Text(
            text = luxText,
            fontFamily = JetBrainsMonoFamily,
            fontSize = 11.sp,
            color = textColor
        )
    }
}

@Composable
private fun PagerDots(
    count: Int,
    activeIndex: Int,
    activeColor: Color
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(count) { index ->
            val selected = index == activeIndex
            Box(
                modifier = Modifier
                    .height(6.dp)
                    .width(if (selected) 18.dp else 6.dp)
                    .clip(CircleShape)
                    .background(if (selected) activeColor else DockTextSecondary.copy(alpha = 0.35f))
            )
        }
    }
}
