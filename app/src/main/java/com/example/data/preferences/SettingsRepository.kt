package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.standByDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "voltdock_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val AUTO_LAUNCH_ON_CHARGE = booleanPreferencesKey("auto_launch_on_charge")
        val AUTO_DISMISS_ON_UNPLUG = booleanPreferencesKey("auto_dismiss_on_unplug")
        val CHARGING_ANIMATIONS_ENABLED = booleanPreferencesKey("charging_animations_enabled")
        val LAYOUT_MODE = stringPreferencesKey("layout_mode")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_FONT = stringPreferencesKey("clock_font")
        val CLOCK_TEXT_COLOR = stringPreferencesKey("clock_text_color")
        val CLOCK_BACKGROUND = stringPreferencesKey("clock_background")
        val WEATHER_STYLE = stringPreferencesKey("weather_style")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val NIGHT_MODE_POLICY = stringPreferencesKey("night_mode_policy")
        val TEMPERATURE_UNIT = stringPreferencesKey("temperature_unit")
        val USE_24_HOUR_CLOCK = booleanPreferencesKey("use_24_hour_clock")
        val SHOW_SECONDS = booleanPreferencesKey("show_seconds")
        val OLED_BURN_IN_PROTECTION = booleanPreferencesKey("oled_burn_in_protection")
        val SLEEP_MODE_ENABLED = booleanPreferencesKey("sleep_mode_enabled")
        val SLEEP_TIMEOUT_MINUTES = intPreferencesKey("sleep_timeout_minutes")
        val SLEEP_TIMEOUT_SECONDS = intPreferencesKey("sleep_timeout_seconds")
        val USE_DEVICE_LOCATION = booleanPreferencesKey("use_device_location")
        val SAVED_CITY_NAME = stringPreferencesKey("saved_city_name")
        val SAVED_REGION_NAME = stringPreferencesKey("saved_region_name")
        val SAVED_LATITUDE = doublePreferencesKey("saved_latitude")
        val SAVED_LONGITUDE = doublePreferencesKey("saved_longitude")
    }

    val settingsFlow: Flow<StandBySettings> = context.standByDataStore.data.map { prefs ->
        StandBySettings(
            autoLaunchOnCharge = prefs[Keys.AUTO_LAUNCH_ON_CHARGE] ?: true,
            autoDismissOnUnplug = prefs[Keys.AUTO_DISMISS_ON_UNPLUG] ?: true,
            chargingAnimationsEnabled = prefs[Keys.CHARGING_ANIMATIONS_ENABLED] ?: true,
            layoutMode = enumOrDefault(prefs[Keys.LAYOUT_MODE], StandByLayoutMode.FULLSCREEN_PAGES),
            clockStyle = enumOrDefault(prefs[Keys.CLOCK_STYLE], ClockStyle.FLIP_CHRONOS),
            clockFont = enumOrDefault(prefs[Keys.CLOCK_FONT], ClockFontOption.STYLE_DEFAULT),
            clockTextColor = enumOrDefault(prefs[Keys.CLOCK_TEXT_COLOR], ClockTextColorPreset.CRISP_WHITE),
            clockBackground = enumOrDefault(prefs[Keys.CLOCK_BACKGROUND], ClockBackgroundPreset.OBSIDIAN_SLATE),
            weatherStyle = enumOrDefault(prefs[Keys.WEATHER_STYLE], WeatherWidgetStyle.ATMOSPHERE_NOW),
            accentPreset = enumOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.AMBER_EMBER),
            nightModePolicy = enumOrDefault(prefs[Keys.NIGHT_MODE_POLICY], NightModePolicy.AUTO_AMBIENT_LIGHT),
            temperatureUnit = enumOrDefault(prefs[Keys.TEMPERATURE_UNIT], TemperatureUnit.CELSIUS),
            use24HourClock = prefs[Keys.USE_24_HOUR_CLOCK] ?: false,
            showSeconds = prefs[Keys.SHOW_SECONDS] ?: true,
            oledBurnInProtection = prefs[Keys.OLED_BURN_IN_PROTECTION] ?: true,
            sleepModeEnabled = prefs[Keys.SLEEP_MODE_ENABLED] ?: false,
            sleepTimeoutSeconds = (prefs[Keys.SLEEP_TIMEOUT_SECONDS]
                ?: ((prefs[Keys.SLEEP_TIMEOUT_MINUTES] ?: 15) * 60)).coerceIn(5, 10800),
            useDeviceLocation = prefs[Keys.USE_DEVICE_LOCATION] ?: true,
            savedCityName = prefs[Keys.SAVED_CITY_NAME] ?: "San Francisco",
            savedRegionName = prefs[Keys.SAVED_REGION_NAME] ?: "California, United States",
            savedLatitude = prefs[Keys.SAVED_LATITUDE] ?: 37.7749,
            savedLongitude = prefs[Keys.SAVED_LONGITUDE] ?: -122.4194
        )
    }

    suspend fun setAutoLaunchOnCharge(enabled: Boolean) {
        context.standByDataStore.edit { it[Keys.AUTO_LAUNCH_ON_CHARGE] = enabled }
    }

    suspend fun setAutoDismissOnUnplug(enabled: Boolean) {
        context.standByDataStore.edit { it[Keys.AUTO_DISMISS_ON_UNPLUG] = enabled }
    }

    suspend fun setChargingAnimationsEnabled(enabled: Boolean) {
        context.standByDataStore.edit { it[Keys.CHARGING_ANIMATIONS_ENABLED] = enabled }
    }

    suspend fun setLayoutMode(mode: StandByLayoutMode) {
        context.standByDataStore.edit { it[Keys.LAYOUT_MODE] = mode.name }
    }

    suspend fun setClockStyle(style: ClockStyle) {
        context.standByDataStore.edit { it[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun setClockFont(font: ClockFontOption) {
        context.standByDataStore.edit { it[Keys.CLOCK_FONT] = font.name }
    }

    suspend fun setClockTextColor(colorPreset: ClockTextColorPreset) {
        context.standByDataStore.edit { it[Keys.CLOCK_TEXT_COLOR] = colorPreset.name }
    }

    suspend fun setClockBackground(bgPreset: ClockBackgroundPreset) {
        context.standByDataStore.edit { it[Keys.CLOCK_BACKGROUND] = bgPreset.name }
    }

    suspend fun setWeatherStyle(style: WeatherWidgetStyle) {
        context.standByDataStore.edit { it[Keys.WEATHER_STYLE] = style.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.standByDataStore.edit { it[Keys.ACCENT_PRESET] = preset.name }
    }

    suspend fun setNightModePolicy(policy: NightModePolicy) {
        context.standByDataStore.edit { it[Keys.NIGHT_MODE_POLICY] = policy.name }
    }

    suspend fun setTemperatureUnit(unit: TemperatureUnit) {
        context.standByDataStore.edit { it[Keys.TEMPERATURE_UNIT] = unit.name }
    }

    suspend fun setUse24HourClock(use24Hour: Boolean) {
        context.standByDataStore.edit { it[Keys.USE_24_HOUR_CLOCK] = use24Hour }
    }

    suspend fun setShowSeconds(showSeconds: Boolean) {
        context.standByDataStore.edit { it[Keys.SHOW_SECONDS] = showSeconds }
    }

    suspend fun setOledBurnInProtection(enabled: Boolean) {
        context.standByDataStore.edit { it[Keys.OLED_BURN_IN_PROTECTION] = enabled }
    }

    suspend fun setSleepModeEnabled(enabled: Boolean) {
        context.standByDataStore.edit { it[Keys.SLEEP_MODE_ENABLED] = enabled }
    }

    suspend fun setSleepTimeoutSeconds(seconds: Int) {
        context.standByDataStore.edit {
            it[Keys.SLEEP_TIMEOUT_SECONDS] = seconds.coerceIn(5, 10800)
        }
    }

    suspend fun setUseDeviceLocation(useDeviceLocation: Boolean) {
        context.standByDataStore.edit { it[Keys.USE_DEVICE_LOCATION] = useDeviceLocation }
    }

    suspend fun setLocation(
        cityName: String,
        regionName: String,
        latitude: Double,
        longitude: Double,
        useDeviceLocation: Boolean
    ) {
        context.standByDataStore.edit {
            it[Keys.SAVED_CITY_NAME] = cityName
            it[Keys.SAVED_REGION_NAME] = regionName
            it[Keys.SAVED_LATITUDE] = latitude
            it[Keys.SAVED_LONGITUDE] = longitude
            it[Keys.USE_DEVICE_LOCATION] = useDeviceLocation
        }
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
