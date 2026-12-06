package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AccentPreset
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTextColorPreset
import com.example.data.model.NightModePolicy
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherWidgetStyle
import com.example.data.weather.CitySearchResult
import com.example.ui.theme.ChargeEmerald
import com.example.ui.theme.DockBorder
import com.example.ui.theme.DockObsidian
import com.example.ui.theme.DockSurface
import com.example.ui.theme.DockSurfaceElevated
import com.example.ui.theme.DockTextPrimary
import com.example.ui.theme.DockTextSecondary
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.WarningGold
import com.example.ui.widgets.ChargingDockEffectsOverlay
import com.example.ui.widgets.ClockWidgetView
import com.example.ui.widgets.WeatherWidgetView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeConfiguratorScreen(
    uiState: StandByUiState,
    hasNotificationPermission: Boolean,
    hasFullScreenIntentPermission: Boolean,
    hasCoarseLocationPermission: Boolean,
    onLaunchStandBy: () -> Unit,
    onToggleAutoLaunch: (Boolean) -> Unit,
    onToggleAutoDismiss: (Boolean) -> Unit,
    onToggleChargingAnimations: (Boolean) -> Unit,
    onSelectClockStyle: (ClockStyle) -> Unit,
    onSelectClockFont: (ClockFontOption) -> Unit,
    onSelectClockTextColor: (ClockTextColorPreset) -> Unit,
    onSelectClockBackground: (ClockBackgroundPreset) -> Unit,
    onSelectWeatherStyle: (WeatherWidgetStyle) -> Unit,
    onSelectAccentPreset: (AccentPreset) -> Unit,
    onSelectNightMode: (NightModePolicy) -> Unit,
    onSelectTemperatureUnit: (TemperatureUnit) -> Unit,
    onToggle24Hour: (Boolean) -> Unit,
    onToggleShowSeconds: (Boolean) -> Unit,
    onToggleOledShift: (Boolean) -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onOpenFullScreenIntentSettings: () -> Unit,
    onOpenDreamSettings: () -> Unit,
    onRequestLocationWeather: () -> Unit,
    onRefreshWeather: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onDismissLocationMessage: () -> Unit
) {
    val settings = uiState.settings
    val accent = settings.accentPreset.color
    var showCitySheet by remember { mutableStateOf(false) }
    var previewSurgeKey by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DockObsidian,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                item {
                    HomeHeaderRow(
                        uiState = uiState,
                        accent = accent,
                        onLaunchStandBy = onLaunchStandBy
                    )
                }

                // Interactive Live Dock Preview
                item {
                    LiveStandByPreviewCard(
                        uiState = uiState,
                        accent = accent,
                        surgeTriggerKey = previewSurgeKey,
                        onTriggerSurge = { previewSurgeKey++ },
                        onLaunchStandBy = onLaunchStandBy,
                        onRefreshWeather = onRefreshWeather
                    )
                }

                // Auto-Launch & Lock Screen Engine
                item {
                    SectionCard(
                        title = "Lock Screen Auto-Launch",
                        icon = Icons.Rounded.ScreenLockPortrait,
                        accent = accent
                    ) {
                        SettingsSwitchRow(
                            title = "Auto-Launch on Charge",
                            subtitle = if (uiState.isMonitorRunning) {
                                "Monitor active · Triggers on AC, USB, or Wireless dock"
                            } else {
                                "Monitors charging state in background"
                            },
                            checked = settings.autoLaunchOnCharge,
                            onCheckedChange = onToggleAutoLaunch,
                            accent = accent,
                            testTag = "auto_launch_switch"
                        )

                        HorizontalDivider(color = DockBorder.copy(alpha = 0.6f))

                        SettingsSwitchRow(
                            title = "Auto-Dismiss on Unplug",
                            subtitle = "Closes StandBy automatically when charger is disconnected",
                            checked = settings.autoDismissOnUnplug,
                            onCheckedChange = onToggleAutoDismiss,
                            accent = accent,
                            testTag = "auto_dismiss_switch"
                        )

                        HorizontalDivider(color = DockBorder.copy(alpha = 0.6f))

                        SettingsSwitchRow(
                            title = "Charging Surge Animations",
                            subtitle = "Glowing border sweep & progress wave on power connect",
                            checked = settings.chargingAnimationsEnabled,
                            onCheckedChange = onToggleChargingAnimations,
                            accent = accent,
                            testTag = "charging_animations_switch"
                        )

                        Spacer(Modifier.height(10.dp))

                        // System Permissions & Screen Saver readiness
                        PermissionReadinessBlock(
                            hasNotificationPermission = hasNotificationPermission,
                            hasFullScreenIntentPermission = hasFullScreenIntentPermission,
                            accent = accent,
                            onRequestNotificationPermission = onRequestNotificationPermission,
                            onOpenFullScreenIntentSettings = onOpenFullScreenIntentSettings,
                            onOpenDreamSettings = onOpenDreamSettings
                        )
                    }
                }

                // Clock Face, Fonts, Digit Colors & Backgrounds
                item {
                    ClockCustomizationSection(
                        settings = settings,
                        accent = accent,
                        onSelectClockStyle = onSelectClockStyle,
                        onSelectClockFont = onSelectClockFont,
                        onSelectClockTextColor = onSelectClockTextColor,
                        onSelectClockBackground = onSelectClockBackground,
                        onSelectAccentPreset = onSelectAccentPreset,
                        onToggle24Hour = onToggle24Hour,
                        onToggleShowSeconds = onToggleShowSeconds
                    )
                }

                // Weather Widget & Location
                item {
                    SectionCard(
                        title = "Weather Widget & Location",
                        icon = Icons.Rounded.WbSunny,
                        accent = accent
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(WeatherWidgetStyle.entries) { style ->
                                val selected = settings.weatherStyle == style
                                WidgetStyleCard(
                                    title = style.displayName,
                                    subtitle = style.subtitle,
                                    selected = selected,
                                    accent = accent,
                                    onClick = { onSelectWeatherStyle(style) },
                                    testTag = "weather_style_${style.name.lowercase()}"
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Active Location Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DockSurfaceElevated)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = settings.savedCityName,
                                        fontFamily = SpaceGroteskFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = DockTextPrimary
                                    )
                                    Text(
                                        text = buildString {
                                            append(settings.savedRegionName)
                                            if (settings.useDeviceLocation && hasCoarseLocationPermission) {
                                                append(" · GPS")
                                            }
                                        },
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 12.sp,
                                        color = DockTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = onRefreshWeather,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh weather",
                                    tint = accent
                                )
                            }
                        }

                        if (!uiState.locationStatusMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(WarningGold.copy(alpha = 0.14f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = uiState.locationStatusMessage,
                                    fontFamily = PlusJakartaSansFamily,
                                    fontSize = 12.sp,
                                    color = WarningGold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onDismissLocationMessage,
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Dismiss message",
                                        tint = WarningGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onRequestLocationWeather,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("use_gps_button"),
                                border = BorderStroke(1.dp, DockBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Use GPS", color = DockTextPrimary, fontSize = 13.sp)
                            }

                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("search_city_button"),
                                border = BorderStroke(1.dp, DockBorder)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("Search City", color = DockTextPrimary, fontSize = 13.sp)
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Temperature Unit Selector
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Temperature Scale",
                                fontFamily = PlusJakartaSansFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = DockTextPrimary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TemperatureUnit.entries.forEach { unit ->
                                    val selected = settings.temperatureUnit == unit
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectTemperatureUnit(unit) },
                                        label = { Text(unit.symbol) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accent.copy(alpha = 0.2f),
                                            selectedLabelColor = accent
                                        ),
                                        modifier = Modifier.testTag("unit_${unit.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                // Night Mode & OLED Protection
                item {
                    SectionCard(
                        title = "Night Vision & OLED Care",
                        icon = Icons.Rounded.Bedtime,
                        accent = accent
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            NightModePolicy.entries.forEach { policy ->
                                val selected = settings.nightModePolicy == policy
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) accent.copy(alpha = 0.14f) else DockSurfaceElevated
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) accent else Color.Transparent,
                                            RoundedCornerShape(14.dp)
                                        )
                                        .clickable { onSelectNightMode(policy) }
                                        .minimumInteractiveComponentSize()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = policy.displayName,
                                            fontFamily = PlusJakartaSansFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = if (selected) accent else DockTextPrimary
                                        )
                                        Text(
                                            text = policy.subtitle,
                                            fontFamily = PlusJakartaSansFamily,
                                            fontSize = 12.sp,
                                            color = DockTextSecondary
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = DockBorder.copy(alpha = 0.6f))

                        SettingsSwitchRow(
                            title = "OLED Pixel Shift",
                            subtitle = "Gently shifts StandBy widgets every minute to prevent burn-in",
                            checked = settings.oledBurnInProtection,
                            onCheckedChange = onToggleOledShift,
                            accent = accent,
                            testTag = "oled_shift_switch"
                        )
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    if (showCitySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCitySheet = false },
            sheetState = sheetState,
            containerColor = DockSurface
        ) {
            CitySearchBottomSheetContent(
                query = uiState.citySearchQuery,
                results = uiState.citySearchResults,
                isSearching = uiState.isSearchingCities,
                accent = accent,
                onQueryChanged = onSearchQueryChanged,
                onSelectCity = { city ->
                    onSelectCity(city)
                    showCitySheet = false
                }
            )
        }
    }
}

@Composable
private fun HomeHeaderRow(
    uiState: StandByUiState,
    accent: Color,
    onLaunchStandBy: () -> Unit
) {
    val battery = uiState.battery
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "VoltDock",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                color = DockTextPrimary
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (battery.isCharging) ChargeEmerald else accent)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (battery.isCharging) {
                        "Charging (${battery.chargeSource.label}) · ${battery.levelPercent}%"
                    } else {
                        "Battery ${battery.levelPercent}% · Ready on plug-in"
                    },
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = DockTextSecondary
                )
            }
        }

        Button(
            onClick = onLaunchStandBy,
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = DockObsidian
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("launch_standby_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = "StandBy",
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun LiveStandByPreviewCard(
    uiState: StandByUiState,
    accent: Color,
    surgeTriggerKey: Int,
    onTriggerSurge: () -> Unit,
    onLaunchStandBy: () -> Unit,
    onRefreshWeather: () -> Unit
) {
    val settings = uiState.settings
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF141B29), Color(0xFF0A0D14))
                )
            )
            .border(1.dp, DockBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onLaunchStandBy)
            .testTag("live_preview_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LIVE LANDSCAPE PREVIEW",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 10.sp,
                    color = accent,
                    letterSpacing = 1.1.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(accent.copy(alpha = 0.16f))
                            .clickable(onClick = onTriggerSurge)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("preview_charge_fx_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Test charging animation",
                            tint = accent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "Charge FX",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    Text(
                        text = "Tap to dock",
                        fontFamily = PlusJakartaSansFamily,
                        fontSize = 11.sp,
                        color = DockTextSecondary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClockWidgetView(
                    style = settings.clockStyle,
                    now = uiState.now,
                    battery = uiState.battery,
                    nextAlarmLabel = uiState.nextAlarmLabel,
                    accentColor = accent,
                    clockFont = settings.clockFont,
                    clockTextColor = settings.clockTextColor,
                    clockBackground = settings.clockBackground,
                    isNightTint = false,
                    use24Hour = settings.use24HourClock,
                    showSeconds = settings.showSeconds,
                    modifier = Modifier.weight(1f)
                )

                WeatherWidgetView(
                    style = settings.weatherStyle,
                    weatherState = uiState.weatherState,
                    unit = settings.temperatureUnit,
                    accentColor = accent,
                    isNightTint = false,
                    onRefresh = onRefreshWeather,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        ChargingDockEffectsOverlay(
            isCharging = uiState.battery.isCharging,
            battery = uiState.battery,
            accentColor = accent,
            isNightTint = false,
            enabled = settings.chargingAnimationsEnabled,
            surgeTriggerKey = surgeTriggerKey,
            modifier = Modifier.matchParentSize()
        )
    }
}

@Composable
internal fun SectionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DockSurface),
        border = BorderStroke(1.dp, DockBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = DockTextPrimary
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
internal fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accent: Color,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .minimumInteractiveComponentSize()
            .padding(vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                fontFamily = PlusJakartaSansFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = DockTextPrimary
            )
            Text(
                text = subtitle,
                fontFamily = PlusJakartaSansFamily,
                fontSize = 12.sp,
                color = DockTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DockObsidian,
                checkedTrackColor = accent
            )
        )
    }
}

@Composable
private fun PermissionReadinessBlock(
    hasNotificationPermission: Boolean,
    hasFullScreenIntentPermission: Boolean,
    accent: Color,
    onRequestNotificationPermission: () -> Unit,
    onOpenFullScreenIntentSettings: () -> Unit,
    onOpenDreamSettings: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!hasNotificationPermission) {
            ReadinessBanner(
                icon = Icons.Rounded.NotificationsActive,
                title = "Enable Notifications",
                subtitle = "Required on Android 13+ for charging detection",
                actionLabel = "Allow",
                accent = WarningGold,
                onClick = onRequestNotificationPermission,
                testTag = "grant_notifications_button"
            )
        }

        if (!hasFullScreenIntentPermission) {
            ReadinessBanner(
                icon = Icons.Rounded.Bolt,
                title = "Allow Lock-Screen Display",
                subtitle = "Grant Full-Screen Intent so StandBy wakes over lock screen",
                actionLabel = "Grant",
                accent = WarningGold,
                onClick = onOpenFullScreenIntentSettings,
                testTag = "grant_fullscreen_button"
            )
        }

        ReadinessBanner(
            icon = Icons.Rounded.Smartphone,
            title = "Android Screen Saver Mode",
            subtitle = "Set VoltDock as system Screen Saver while charging",
            actionLabel = "Configure",
            accent = accent,
            onClick = onOpenDreamSettings,
            testTag = "dream_settings_button"
        )
    }
}

@Composable
private fun ReadinessBanner(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(DockSurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    fontFamily = PlusJakartaSansFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = DockTextPrimary
                )
                Text(
                    text = subtitle,
                    fontFamily = PlusJakartaSansFamily,
                    fontSize = 11.sp,
                    color = DockTextSecondary
                )
            }
        }

        TextButton(
            onClick = onClick,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag(testTag)
        ) {
            Text(
                text = actionLabel,
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun WidgetStyleCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .width(156.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.14f) else DockSurfaceElevated)
            .border(
                1.5.dp,
                if (selected) accent else DockBorder,
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .padding(12.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = if (selected) accent else DockTextSecondary,
                modifier = Modifier.size(16.dp)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Selected",
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (selected) accent else DockTextPrimary,
            maxLines = 1
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            fontFamily = PlusJakartaSansFamily,
            fontSize = 11.sp,
            color = DockTextSecondary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AccentSwatchButton(
    preset: AccentPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("accent_${preset.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 36.dp else 30.dp)
                .clip(CircleShape)
                .background(preset.color)
                .border(
                    width = if (selected) 2.5.dp else 0.dp,
                    color = if (selected) DockTextPrimary else Color.Transparent,
                    shape = CircleShape
                )
        )
    }
}

@Composable
private fun CitySearchBottomSheetContent(
    query: String,
    results: List<CitySearchResult>,
    isSearching: Boolean,
    accent: Color,
    onQueryChanged: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Choose Weather City",
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = DockTextPrimary
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChanged,
            singleLine = true,
            placeholder = { Text("Type city name (e.g. Tokyo, London)...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = accent
                )
            },
            trailingIcon = {
                if (isSearching) {
                    CircularProgressIndicator(
                        color = accent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp)
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("city_search_input"),
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(14.dp))

        if (results.isEmpty() && query.trim().length >= 2 && !isSearching) {
            Text(
                text = "No matching cities found.",
                fontFamily = PlusJakartaSansFamily,
                fontSize = 13.sp,
                color = DockTextSecondary,
                modifier = Modifier.padding(vertical = 12.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(results, key = { it.id }) { city ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectCity(city) }
                            .minimumInteractiveComponentSize(),
                        color = DockSurfaceElevated
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = city.name,
                                    fontFamily = PlusJakartaSansFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = DockTextPrimary
                                )
                                if (city.region.isNotBlank()) {
                                    Text(
                                        text = city.region,
                                        fontFamily = PlusJakartaSansFamily,
                                        fontSize = 12.sp,
                                        color = DockTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
