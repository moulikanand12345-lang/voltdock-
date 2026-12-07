package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ViewColumn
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTextColorPreset
import com.example.data.model.NightModePolicy
import com.example.data.model.StandByLayoutMode
import com.example.data.model.StandBySettings
import com.example.data.model.StandByWidgetPage
import com.example.data.model.WeatherWidgetStyle
import com.example.ui.theme.ChargeEmerald
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockObsidian
import com.example.ui.theme.DockSurface
import com.example.ui.theme.DockSurfaceElevated
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NightBlack
import com.example.ui.theme.NightCrimsonDim
import com.example.ui.theme.NightCrimsonPrimary
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.widgets.ChargingDockEffectsOverlay
import com.example.ui.widgets.ClockWidgetView
import com.example.ui.widgets.DigitalStandByClockScreen
import com.example.ui.widgets.WeatherWidgetView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun StandByScreen(
    uiState: StandByUiState,
    onClockStyleChanged: (ClockStyle) -> Unit,
    onWeatherStyleChanged: (WeatherWidgetStyle) -> Unit,
    onClockFontChanged: (ClockFontOption) -> Unit = {},
    onClockTextColorChanged: (ClockTextColorPreset) -> Unit = {},
    onClockBackgroundChanged: (ClockBackgroundPreset) -> Unit = {},
    onToggleLayoutMode: () -> Unit = {},
    onToggleSleepMode: () -> Unit = {},
    onSleepStateChanged: (Boolean) -> Unit = {},
    onCycleNightMode: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenSettings: () -> Unit,
    onExitStandBy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings = uiState.settings
    val isNightTint = uiState.isNightTintActive
    val accent = if (isNightTint) NightCrimsonPrimary else settings.accentPreset.color
    val scope = rememberCoroutineScope()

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
    var styleSheetVisible by remember { mutableStateOf(false) }
    var surgePreviewKey by remember { mutableIntStateOf(0) }
    var sleepInteractionTick by remember { mutableIntStateOf(0) }
    var remainingSleepSeconds by remember { mutableStateOf<Int?>(null) }
    var isScreenAsleep by remember { mutableStateOf(false) }

    LaunchedEffect(controlsVisible, styleSheetVisible) {
        if (controlsVisible && !styleSheetVisible) {
            delay(4500L)
            controlsVisible = false
        }
    }

    LaunchedEffect(
        settings.sleepModeEnabled,
        settings.sleepTimeoutSeconds,
        sleepInteractionTick
    ) {
        if (!settings.sleepModeEnabled) {
            isScreenAsleep = false
            remainingSleepSeconds = null
            onSleepStateChanged(false)
        } else {
            isScreenAsleep = false
            onSleepStateChanged(false)
            var secs = settings.sleepTimeoutSeconds.coerceIn(5, 10800)
            while (secs > 0) {
                remainingSleepSeconds = secs
                delay(1000L)
                secs--
            }
            remainingSleepSeconds = 0
            isScreenAsleep = true
            onSleepStateChanged(true)
        }
    }

    val widgetPages = StandByWidgetPage.entries
    val fullscreenPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { widgetPages.size }
    )

    val clockStyles = ClockStyle.entries
    val weatherStyles = WeatherWidgetStyle.entries

    // In split mode, Page 0 is DigitalStandByClockScreen and Pages 1..N are ClockStyle entries
    val splitClockPagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { 1 + clockStyles.size }
    )
    val weatherPagerState = rememberPagerState(
        initialPage = weatherStyles.indexOf(settings.weatherStyle).coerceAtLeast(0),
        pageCount = { weatherStyles.size }
    )

    LaunchedEffect(fullscreenPagerState.currentPage) {
        sleepInteractionTick++
    }
    LaunchedEffect(splitClockPagerState.currentPage) {
        sleepInteractionTick++
    }
    LaunchedEffect(weatherPagerState.currentPage) {
        sleepInteractionTick++
    }

    LaunchedEffect(splitClockPagerState) {
        snapshotFlow { splitClockPagerState.settledPage }.collect { page ->
            if (page > 0) {
                val selected = clockStyles.getOrNull(page - 1) ?: return@collect
                if (selected != settings.clockStyle) {
                    onClockStyleChanged(selected)
                }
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
            ) {
                sleepInteractionTick++
                if (styleSheetVisible) {
                    styleSheetVisible = false
                } else {
                    controlsVisible = !controlsVisible
                }
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = shiftX, y = shiftY)
        ) {
            val isLandscapeOrWide = maxWidth > maxHeight || maxWidth >= 480.dp

            Column(modifier = Modifier.fillMaxSize()) {
                StandByStatusStrip(
                    uiState = uiState,
                    accent = accent,
                    isNightTint = isNightTint,
                    remainingSleepSeconds = remainingSleepSeconds,
                    activePageLabel = if (settings.layoutMode == StandByLayoutMode.FULLSCREEN_PAGES) {
                        widgetPages.getOrNull(fullscreenPagerState.currentPage)?.label
                    } else {
                        null
                    }
                )

                Spacer(Modifier.height(8.dp))

                if (settings.layoutMode == StandByLayoutMode.FULLSCREEN_PAGES) {
                    // Separate Fullscreen Page per Widget
                    HorizontalPager(
                        state = fullscreenPagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("standby_fullscreen_pager")
                    ) { page ->
                        when (widgetPages[page]) {
                            StandByWidgetPage.DIGITAL_CLOCK -> {
                                DigitalStandByClockScreen(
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

                            StandByWidgetPage.STUDIO_CLOCK -> {
                                ClockWidgetView(
                                    style = settings.clockStyle,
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

                            StandByWidgetPage.WEATHER_NOW -> {
                                WeatherWidgetView(
                                    style = WeatherWidgetStyle.ATMOSPHERE_NOW,
                                    weatherState = uiState.weatherState,
                                    unit = settings.temperatureUnit,
                                    accentColor = settings.accentPreset.color,
                                    isNightTint = isNightTint,
                                    onRefresh = onRefreshWeather
                                )
                            }

                            StandByWidgetPage.WEATHER_HOURLY -> {
                                WeatherWidgetView(
                                    style = WeatherWidgetStyle.HOURLY_TIDE,
                                    weatherState = uiState.weatherState,
                                    unit = settings.temperatureUnit,
                                    accentColor = settings.accentPreset.color,
                                    isNightTint = isNightTint,
                                    onRefresh = onRefreshWeather
                                )
                            }

                            StandByWidgetPage.WEATHER_OUTLOOK -> {
                                WeatherWidgetView(
                                    style = WeatherWidgetStyle.FIVE_DAY_OUTLOOK,
                                    weatherState = uiState.weatherState,
                                    unit = settings.temperatureUnit,
                                    accentColor = settings.accentPreset.color,
                                    isNightTint = isNightTint,
                                    onRefresh = onRefreshWeather
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Interactive widget page dots & labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FullscreenWidgetPageBar(
                            pages = widgetPages,
                            activeIndex = fullscreenPagerState.currentPage,
                            accent = accent,
                            isNightTint = isNightTint,
                            onSelectPage = { idx ->
                                scope.launch { fullscreenPagerState.animateScrollToPage(idx) }
                            }
                        )
                    }
                } else {
                    // Split Dual Dock (Clock on left, Weather on right)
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
                                    state = splitClockPagerState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .testTag("standby_clock_pager")
                                ) { page ->
                                    if (page == 0) {
                                        DigitalStandByClockScreen(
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
                                    } else {
                                        ClockWidgetView(
                                            style = clockStyles[page - 1],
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
                                }
                                Spacer(Modifier.height(6.dp))
                                PagerDots(
                                    count = 1 + clockStyles.size,
                                    activeIndex = splitClockPagerState.currentPage,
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
                                Spacer(Modifier.height(6.dp))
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
                            HorizontalPager(
                                state = splitClockPagerState,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("standby_clock_pager")
                            ) { page ->
                                if (page == 0) {
                                    DigitalStandByClockScreen(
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
                                } else {
                                    ClockWidgetView(
                                        style = clockStyles[page - 1],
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
                            }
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

        // Inline Quick Font & Color Customizer overlay
        AnimatedVisibility(
            visible = styleSheetVisible,
            enter = slideInVertically { it / 2 } + fadeIn(tween(200)),
            exit = slideOutVertically { it / 2 } + fadeOut(tween(180)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 70.dp)
        ) {
            QuickStandByStyleBar(
                settings = settings,
                accent = accent,
                onSelectClockFont = onClockFontChanged,
                onSelectClockTextColor = onClockTextColorChanged,
                onSelectClockBackground = onClockBackgroundChanged,
                onSelectClockStyle = onClockStyleChanged,
                onClose = { styleSheetVisible = false }
            )
        }

        // Auto-hiding floating dock controls
        AnimatedVisibility(
            visible = controlsVisible || styleSheetVisible,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (isNightTint) Color(0xFF280808) else DockSurfaceElevated.copy(alpha = 0.94f),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                            NightModePolicy.AUTO_AMBIENT_LIGHT -> "Auto"
                            NightModePolicy.ALWAYS_ON -> "Night"
                            NightModePolicy.OFF -> "Day"
                        },
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 12.sp,
                        color = if (isNightTint) NightCrimsonPrimary else DockTextPrimary
                    )

                    IconButton(
                        onClick = onToggleLayoutMode,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_layout_toggle")
                    ) {
                        Icon(
                            imageVector = if (settings.layoutMode == StandByLayoutMode.FULLSCREEN_PAGES) {
                                Icons.Rounded.ViewCarousel
                            } else {
                                Icons.Rounded.ViewColumn
                            },
                            contentDescription = "Switch fullscreen or split dock",
                            tint = accent
                        )
                    }

                    IconButton(
                        onClick = { styleSheetVisible = !styleSheetVisible },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_style_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = "Customize clock font and colors",
                            tint = if (styleSheetVisible) accent else DockTextPrimary
                        )
                    }

                    IconButton(
                        onClick = {
                            sleepInteractionTick++
                            onToggleSleepMode()
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("standby_sleep_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = "Toggle sleep timer",
                            tint = if (settings.sleepModeEnabled) accent else DockTextSecondary
                        )
                    }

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

        // Pure AMOLED sleep blackout overlay after assigned sleep timer expires
        if (isScreenAsleep) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isScreenAsleep = false
                        sleepInteractionTick++
                        controlsVisible = true
                        onSleepStateChanged(false)
                    }
                    .testTag("standby_sleep_blackout")
            )
        }
    }
}

@Composable
private fun QuickStandByStyleBar(
    settings: StandBySettings,
    accent: Color,
    onSelectClockFont: (ClockFontOption) -> Unit,
    onSelectClockTextColor: (ClockTextColorPreset) -> Unit,
    onSelectClockBackground: (ClockBackgroundPreset) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = DockSurface.copy(alpha = 0.96f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DockBorder),
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .testTag("standby_quick_style_bar")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Quick Customize · Font, Colors & Face",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = accent
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close quick style panel",
                        tint = DockTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // Fonts row
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ClockFontOption.entries) { fontOpt ->
                    val selected = settings.clockFont == fontOpt
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.22f) else DockSurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) accent else DockBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectClockFont(fontOpt) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = fontOpt.displayName,
                            fontFamily = fontOpt.fontFamily ?: SpaceGroteskFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = if (selected) accent else DockTextPrimary
                        )
                    }
                }
            }

            // Digit color + Background swatches row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Text(
                        text = "DIGITS",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = DockTextSecondary
                    )
                }
                items(ClockTextColorPreset.entries) { colorPreset ->
                    val selected = settings.clockTextColor == colorPreset
                    val swatch = colorPreset.color ?: accent
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) accent else DockTextPrimary.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { onSelectClockTextColor(colorPreset) }
                    )
                }
                item {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "BG",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = DockTextSecondary
                    )
                }
                items(ClockBackgroundPreset.entries) { bgPreset ->
                    val selected = settings.clockBackground == bgPreset
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(bgPreset.surfaceColor)
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) accent else DockTextPrimary.copy(alpha = 0.3f),
                                shape = CircleShape
                            )
                            .clickable { onSelectClockBackground(bgPreset) }
                    )
                }
            }

            // Studio clock face chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(ClockStyle.entries) { style ->
                    val selected = settings.clockStyle == style
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) accent.copy(alpha = 0.2f) else DockSurfaceElevated)
                            .border(
                                1.dp,
                                if (selected) accent else DockBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelectClockStyle(style) }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = style.displayName,
                            fontFamily = PlusJakartaSansFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = if (selected) accent else DockTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FullscreenWidgetPageBar(
    pages: List<StandByWidgetPage>,
    activeIndex: Int,
    accent: Color,
    isNightTint: Boolean,
    onSelectPage: (Int) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        pages.forEachIndexed { index, page ->
            val selected = index == activeIndex
            val labelColor = when {
                selected -> accent
                isNightTint -> NightCrimsonDim
                else -> DockTextSecondary
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (selected) accent.copy(alpha = 0.14f)
                        else Color.Transparent
                    )
                    .clickable { onSelectPage(index) }
                    .padding(horizontal = if (selected) 10.dp else 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (selected) 14.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else labelColor.copy(alpha = 0.35f))
                )
                if (selected) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = page.label,
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun StandByStatusStrip(
    uiState: StandByUiState,
    accent: Color,
    isNightTint: Boolean,
    remainingSleepSeconds: Int? = null,
    activePageLabel: String? = null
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
                "StandBy · ${battery.levelPercent}%"
            }
            Text(
                text = statusLabel,
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                color = badgeColor
            )
        }

        val rightText = buildString {
            if (remainingSleepSeconds != null && remainingSleepSeconds > 0) {
                val mins = remainingSleepSeconds / 60
                val secs = remainingSleepSeconds % 60
                append(String.format(Locale.US, "SLEEP %02d:%02d", mins, secs))
                append(" · ")
            }
            if (activePageLabel != null) {
                append(activePageLabel.uppercase())
                append(" · ")
            }
            append(uiState.ambientLux?.let { "${it.toInt()} lux" } ?: "Swipe pages")
        }
        Text(
            text = rightText,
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
