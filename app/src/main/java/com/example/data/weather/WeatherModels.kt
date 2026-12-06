package com.example.data.weather

import com.example.data.model.TemperatureUnit
import kotlin.math.roundToInt

enum class WeatherCondition(val label: String) {
    CLEAR("Clear Sky"),
    PARTLY_CLOUDY("Partly Cloudy"),
    OVERCAST("Overcast"),
    FOG("Foggy"),
    DRIZZLE("Light Drizzle"),
    RAIN("Rain"),
    SNOW("Snow"),
    SHOWERS("Rain Showers"),
    THUNDERSTORM("Thunderstorm")
}

data class HourlyForecastPoint(
    val isoTime: String,
    val hourLabel: String,
    val temperatureCelsius: Double,
    val condition: WeatherCondition,
    val precipitationProbability: Int,
    val isDay: Boolean
)

data class DailyForecastItem(
    val isoDate: String,
    val dayLabel: String,
    val condition: WeatherCondition,
    val minTemperatureCelsius: Double,
    val maxTemperatureCelsius: Double,
    val precipitationProbability: Int,
    val uvIndexMax: Double
)

data class WeatherSnapshot(
    val cityName: String,
    val regionName: String,
    val currentTempCelsius: Double,
    val apparentTempCelsius: Double,
    val todayHighCelsius: Double,
    val todayLowCelsius: Double,
    val humidityPercent: Int,
    val windSpeedKmh: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
    val hourlyNext12h: List<HourlyForecastPoint>,
    val dailyForecast: List<DailyForecastItem>,
    val fetchedAtMillis: Long
)

data class CitySearchResult(
    val id: Long,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double
)

sealed class WeatherUiState {
    data object Loading : WeatherUiState()
    data class Success(val snapshot: WeatherSnapshot) : WeatherUiState()
    data class Error(val message: String, val cached: WeatherSnapshot? = null) : WeatherUiState()
}

fun Double.formatTemp(unit: TemperatureUnit): String {
    val converted = when (unit) {
        TemperatureUnit.CELSIUS -> this
        TemperatureUnit.FAHRENHEIT -> (this * 9.0 / 5.0) + 32.0
    }
    return "${converted.roundToInt()}°"
}

fun Double.toDisplayTemp(unit: TemperatureUnit): Int {
    val converted = when (unit) {
        TemperatureUnit.CELSIUS -> this
        TemperatureUnit.FAHRENHEIT -> (this * 9.0 / 5.0) + 32.0
    }
    return converted.roundToInt()
}

fun Double.formatWind(unit: TemperatureUnit): String {
    return when (unit) {
        TemperatureUnit.CELSIUS -> "${this.roundToInt()} km/h"
        TemperatureUnit.FAHRENHEIT -> "${(this * 0.621371).roundToInt()} mph"
    }
}

fun wmoCodeToCondition(code: Int): WeatherCondition {
    return when (code) {
        0 -> WeatherCondition.CLEAR
        1, 2 -> WeatherCondition.PARTLY_CLOUDY
        3 -> WeatherCondition.OVERCAST
        45, 48 -> WeatherCondition.FOG
        51, 53, 55, 56, 57 -> WeatherCondition.DRIZZLE
        61, 63, 65, 66, 67 -> WeatherCondition.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherCondition.SNOW
        80, 81, 82 -> WeatherCondition.SHOWERS
        95, 96, 99 -> WeatherCondition.THUNDERSTORM
        else -> WeatherCondition.PARTLY_CLOUDY
    }
}
