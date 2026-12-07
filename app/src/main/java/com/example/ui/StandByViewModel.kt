package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AccentPreset
import com.example.data.model.ClockBackgroundPreset
import com.example.data.model.ClockFontOption
import com.example.data.model.ClockStyle
import com.example.data.model.ClockTextColorPreset
import com.example.data.model.NightModePolicy
import com.example.data.model.StandByLayoutMode
import com.example.data.model.StandBySettings
import com.example.data.model.TemperatureUnit
import com.example.data.model.WeatherWidgetStyle
import com.example.data.preferences.SettingsRepository
import com.example.data.weather.CitySearchResult
import com.example.data.weather.WeatherRepository
import com.example.data.weather.WeatherSnapshot
import com.example.data.weather.WeatherUiState
import com.example.system.AmbientLightMonitor
import com.example.system.BatteryTelemetry
import com.example.system.BatteryTelemetryMonitor
import com.example.system.ChargingMonitorService
import com.example.system.ClockSnapshot
import com.example.system.NextAlarmHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class StandByUiState(
    val settings: StandBySettings = StandBySettings(),
    val weatherState: WeatherUiState = WeatherUiState.Loading,
    val battery: BatteryTelemetry = BatteryTelemetry(),
    val ambientLux: Float? = null,
    val isMonitorRunning: Boolean = false,
    val now: ClockSnapshot = ClockSnapshot.now(),
    val nextAlarmLabel: String? = null,
    val citySearchQuery: String = "",
    val citySearchResults: List<CitySearchResult> = emptyList(),
    val isSearchingCities: Boolean = false,
    val locationStatusMessage: String? = null
) {
    val isNightTintActive: Boolean
        get() = when (settings.nightModePolicy) {
            NightModePolicy.ALWAYS_ON -> true
            NightModePolicy.OFF -> false
            NightModePolicy.AUTO_AMBIENT_LIGHT -> (ambientLux ?: 100f) < 10f
        }
}

class StandByViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val settingsRepo = SettingsRepository(appContext)
    private val weatherRepo = WeatherRepository(appContext)
    private val batteryMonitor = BatteryTelemetryMonitor(appContext)
    private val lightMonitor = AmbientLightMonitor(appContext)

    private val weatherStateFlow = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    private val cityQueryFlow = MutableStateFlow("")
    private val cityResultsFlow = MutableStateFlow<List<CitySearchResult>>(emptyList())
    private val isSearchingCitiesFlow = MutableStateFlow(false)
    private val locationStatusFlow = MutableStateFlow<String?>(null)

    private var lastCachedSnapshot: WeatherSnapshot? = null
    private var citySearchJob: Job? = null

    private val clockTickerFlow = flow {
        while (true) {
            emit(ClockSnapshot.now())
            delay(1000L)
        }
    }

    private data class CoreTelemetry(
        val settings: StandBySettings,
        val weather: WeatherUiState,
        val battery: BatteryTelemetry,
        val lux: Float?,
        val monitorRunning: Boolean
    )

    private data class SearchBundle(
        val query: String,
        val results: List<CitySearchResult>,
        val searching: Boolean,
        val locationMessage: String?
    )

    private val coreFlow = combine(
        settingsRepo.settingsFlow,
        weatherStateFlow,
        batteryMonitor.observeBattery(),
        lightMonitor.observeLux(),
        ChargingMonitorService.isRunning
    ) { settings, weather, battery, lux, running ->
        CoreTelemetry(settings, weather, battery, lux, running)
    }

    private val searchFlow = combine(
        cityQueryFlow,
        cityResultsFlow,
        isSearchingCitiesFlow,
        locationStatusFlow
    ) { query, results, searching, locMsg ->
        SearchBundle(query, results, searching, locMsg)
    }

    val uiState: StateFlow<StandByUiState> = combine(
        coreFlow,
        searchFlow,
        clockTickerFlow
    ) { core, search, now ->
        val nextAlarm = if (now.second % 10 == 0 || core.settings.use24HourClock) {
            NextAlarmHelper.getNextAlarmLabel(appContext, core.settings.use24HourClock)
        } else {
            NextAlarmHelper.getNextAlarmLabel(appContext, core.settings.use24HourClock)
        }

        StandByUiState(
            settings = core.settings,
            weatherState = core.weather,
            battery = core.battery,
            ambientLux = core.lux,
            isMonitorRunning = core.monitorRunning,
            now = now,
            nextAlarmLabel = nextAlarm,
            citySearchQuery = search.query,
            citySearchResults = search.results,
            isSearchingCities = search.searching,
            locationStatusMessage = search.locationMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = StandByUiState()
    )

    init {
        viewModelScope.launch {
            val initial = settingsRepo.settingsFlow.first()
            if (initial.autoLaunchOnCharge) {
                ChargingMonitorService.start(appContext)
            }
            if (initial.useDeviceLocation && weatherRepo.hasCoarseLocationPermission()) {
                syncDeviceLocationWeather()
            } else {
                refreshWeatherFor(
                    initial.savedLatitude,
                    initial.savedLongitude,
                    initial.savedCityName,
                    initial.savedRegionName
                )
            }
        }

        // React to coordinate changes saved in DataStore
        viewModelScope.launch {
            settingsRepo.settingsFlow
                .map { Triple(it.savedLatitude, it.savedLongitude, it.savedCityName) to it.savedRegionName }
                .distinctUntilChanged()
                .collect { (coords, region) ->
                    refreshWeatherFor(coords.first, coords.second, coords.third, region)
                }
        }

        // Periodic 15-minute weather refresh while active
        viewModelScope.launch {
            while (true) {
                delay(15 * 60 * 1000L)
                refreshWeather()
            }
        }
    }

    fun setAutoLaunchOnCharge(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepo.setAutoLaunchOnCharge(enabled)
            if (enabled) {
                ChargingMonitorService.start(appContext)
            } else {
                ChargingMonitorService.stop(appContext)
            }
        }
    }

    fun syncMonitorServiceState() {
        viewModelScope.launch {
            val settings = settingsRepo.settingsFlow.first()
            if (settings.autoLaunchOnCharge) {
                ChargingMonitorService.start(appContext)
            }
        }
    }

    fun setAutoDismissOnUnplug(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setAutoDismissOnUnplug(enabled) }
    }

    fun setChargingAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setChargingAnimationsEnabled(enabled) }
    }

    fun setLayoutMode(mode: StandByLayoutMode) {
        viewModelScope.launch { settingsRepo.setLayoutMode(mode) }
    }

    fun toggleLayoutModeQuickly() {
        viewModelScope.launch {
            val next = when (uiState.value.settings.layoutMode) {
                StandByLayoutMode.FULLSCREEN_PAGES -> StandByLayoutMode.SPLIT_DOCK
                StandByLayoutMode.SPLIT_DOCK -> StandByLayoutMode.FULLSCREEN_PAGES
            }
            settingsRepo.setLayoutMode(next)
        }
    }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch { settingsRepo.setClockStyle(style) }
    }

    fun setClockFont(font: ClockFontOption) {
        viewModelScope.launch { settingsRepo.setClockFont(font) }
    }

    fun setClockTextColor(colorPreset: ClockTextColorPreset) {
        viewModelScope.launch { settingsRepo.setClockTextColor(colorPreset) }
    }

    fun setClockBackground(bgPreset: ClockBackgroundPreset) {
        viewModelScope.launch { settingsRepo.setClockBackground(bgPreset) }
    }

    fun setWeatherStyle(style: WeatherWidgetStyle) {
        viewModelScope.launch { settingsRepo.setWeatherStyle(style) }
    }

    fun setAccentPreset(preset: AccentPreset) {
        viewModelScope.launch { settingsRepo.setAccentPreset(preset) }
    }

    fun setNightModePolicy(policy: NightModePolicy) {
        viewModelScope.launch { settingsRepo.setNightModePolicy(policy) }
    }

    fun cycleNightModeQuickly() {
        viewModelScope.launch {
            val current = uiState.value.settings.nightModePolicy
            val next = when (current) {
                NightModePolicy.AUTO_AMBIENT_LIGHT -> NightModePolicy.ALWAYS_ON
                NightModePolicy.ALWAYS_ON -> NightModePolicy.OFF
                NightModePolicy.OFF -> NightModePolicy.AUTO_AMBIENT_LIGHT
            }
            settingsRepo.setNightModePolicy(next)
        }
    }

    fun setTemperatureUnit(unit: TemperatureUnit) {
        viewModelScope.launch { settingsRepo.setTemperatureUnit(unit) }
    }

    fun setUse24HourClock(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setUse24HourClock(enabled) }
    }

    fun setShowSeconds(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setShowSeconds(enabled) }
    }

    fun setOledBurnInProtection(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setOledBurnInProtection(enabled) }
    }

    fun setSleepModeEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepo.setSleepModeEnabled(enabled) }
    }

    fun setSleepTimeoutSeconds(seconds: Int) {
        viewModelScope.launch { settingsRepo.setSleepTimeoutSeconds(seconds) }
    }

    fun refreshWeather() {
        val s = uiState.value.settings
        viewModelScope.launch {
            if (s.useDeviceLocation && weatherRepo.hasCoarseLocationPermission()) {
                syncDeviceLocationWeather()
            } else {
                refreshWeatherFor(s.savedLatitude, s.savedLongitude, s.savedCityName, s.savedRegionName)
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        viewModelScope.launch {
            if (granted) {
                locationStatusFlow.value = "Detecting approximate location…"
                syncDeviceLocationWeather()
            } else {
                settingsRepo.setUseDeviceLocation(false)
                locationStatusFlow.value = "Location permission declined. Select a city manually below."
            }
        }
    }

    private suspend fun syncDeviceLocationWeather() {
        val resolved = weatherRepo.resolveDeviceLocation()
        if (resolved != null) {
            locationStatusFlow.value = null
            settingsRepo.setLocation(
                cityName = resolved.cityName,
                regionName = resolved.regionName,
                latitude = resolved.latitude,
                longitude = resolved.longitude,
                useDeviceLocation = true
            )
            refreshWeatherFor(
                resolved.latitude,
                resolved.longitude,
                resolved.cityName,
                resolved.regionName
            )
        } else {
            locationStatusFlow.value = "Unable to read GPS/Network fix; showing saved city."
            val s = settingsRepo.settingsFlow.first()
            refreshWeatherFor(s.savedLatitude, s.savedLongitude, s.savedCityName, s.savedRegionName)
        }
    }

    private suspend fun refreshWeatherFor(
        lat: Double,
        lon: Double,
        city: String,
        region: String
    ) {
        if (lastCachedSnapshot == null) {
            weatherStateFlow.value = WeatherUiState.Loading
        }
        val result = weatherRepo.fetchWeather(lat, lon, city, region)
        result.onSuccess { snapshot ->
            lastCachedSnapshot = snapshot
            weatherStateFlow.value = WeatherUiState.Success(snapshot)
        }.onFailure { err ->
            weatherStateFlow.value = WeatherUiState.Error(
                message = err.localizedMessage ?: "Network unavailable",
                cached = lastCachedSnapshot
            )
        }
    }

    fun updateCitySearchQuery(query: String) {
        cityQueryFlow.value = query
        citySearchJob?.cancel()
        if (query.trim().length < 2) {
            cityResultsFlow.value = emptyList()
            isSearchingCitiesFlow.value = false
            return
        }
        citySearchJob = viewModelScope.launch {
            delay(300L)
            isSearchingCitiesFlow.value = true
            val result = weatherRepo.searchCities(query)
            result.onSuccess { list ->
                cityResultsFlow.value = list
            }.onFailure {
                cityResultsFlow.value = emptyList()
            }
            isSearchingCitiesFlow.value = false
        }
    }

    fun selectCity(city: CitySearchResult) {
        viewModelScope.launch {
            locationStatusFlow.value = null
            settingsRepo.setLocation(
                cityName = city.name,
                regionName = city.region,
                latitude = city.latitude,
                longitude = city.longitude,
                useDeviceLocation = false
            )
            cityQueryFlow.value = ""
            cityResultsFlow.value = emptyList()
        }
    }

    fun clearLocationMessage() {
        locationStatusFlow.value = null
    }
}
