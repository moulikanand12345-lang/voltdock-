package com.example.data.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

data class ResolvedDeviceLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val regionName: String
)

class WeatherRepository(private val context: Context) {

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val forecastApi: OpenMeteoForecastApi = Retrofit.Builder()
        .baseUrl("https://api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoForecastApi::class.java)

    private val geocodingApi: OpenMeteoGeocodingApi = Retrofit.Builder()
        .baseUrl("https://geocoding-api.open-meteo.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OpenMeteoGeocodingApi::class.java)

    suspend fun fetchWeather(
        latitude: Double,
        longitude: Double,
        cityName: String,
        regionName: String
    ): Result<WeatherSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val response = forecastApi.getForecast(latitude = latitude, longitude = longitude)
            val isoDateTimeParser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            val hourLabelFormatter = SimpleDateFormat("ha", Locale.getDefault())
            val isoDateParser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val shortDayFormatter = SimpleDateFormat("EEE", Locale.getDefault())

            val nowMillis = runCatching {
                isoDateTimeParser.parse(response.current.time)?.time
            }.getOrNull() ?: System.currentTimeMillis()
            val cutoffMillis = nowMillis - 30L * 60L * 1000L

            val hourlyPoints = mutableListOf<HourlyForecastPoint>()
            val hourlyTimes = response.hourly.time
            for (i in hourlyTimes.indices) {
                val parsedDate = runCatching {
                    isoDateTimeParser.parse(hourlyTimes[i])
                }.getOrNull() ?: continue

                if (parsedDate.time >= cutoffMillis && hourlyPoints.size < 12) {
                    val temp = response.hourly.temperaturesCelsius.getOrNull(i) ?: continue
                    val code = response.hourly.weatherCodes.getOrNull(i) ?: 0
                    val precip = response.hourly.precipitationProbabilities.getOrNull(i) ?: 0
                    val isDay = (response.hourly.isDayFlags.getOrNull(i) ?: 1) == 1
                    val hourLabel = if (hourlyPoints.isEmpty()) {
                        "Now"
                    } else {
                        hourLabelFormatter.format(parsedDate).lowercase(Locale.getDefault())
                    }
                    hourlyPoints.add(
                        HourlyForecastPoint(
                            isoTime = hourlyTimes[i],
                            hourLabel = hourLabel,
                            temperatureCelsius = temp,
                            condition = wmoCodeToCondition(code),
                            precipitationProbability = precip,
                            isDay = isDay
                        )
                    )
                }
            }

            val dailyItems = mutableListOf<DailyForecastItem>()
            for (i in response.daily.time.indices) {
                if (dailyItems.size >= 5) break
                val isoDate = response.daily.time[i]
                val parsedDate: Date? = runCatching { isoDateParser.parse(isoDate) }.getOrNull()
                val dayLabel = when {
                    i == 0 -> "Today"
                    parsedDate != null -> shortDayFormatter.format(parsedDate)
                    else -> isoDate
                }
                dailyItems.add(
                    DailyForecastItem(
                        isoDate = isoDate,
                        dayLabel = dayLabel,
                        condition = wmoCodeToCondition(response.daily.weatherCodes.getOrNull(i) ?: 0),
                        minTemperatureCelsius = response.daily.minTemperaturesCelsius.getOrNull(i)
                            ?: response.current.temperatureCelsius,
                        maxTemperatureCelsius = response.daily.maxTemperaturesCelsius.getOrNull(i)
                            ?: response.current.temperatureCelsius,
                        precipitationProbability = response.daily.precipitationProbabilityMax.getOrNull(i) ?: 0,
                        uvIndexMax = response.daily.uvIndexMax.getOrNull(i) ?: 0.0
                    )
                )
            }

            val todayHigh = dailyItems.firstOrNull()?.maxTemperatureCelsius
                ?: response.current.temperatureCelsius
            val todayLow = dailyItems.firstOrNull()?.minTemperatureCelsius
                ?: response.current.temperatureCelsius

            WeatherSnapshot(
                cityName = cityName,
                regionName = regionName,
                currentTempCelsius = response.current.temperatureCelsius,
                apparentTempCelsius = response.current.apparentTemperatureCelsius,
                todayHighCelsius = todayHigh,
                todayLowCelsius = todayLow,
                humidityPercent = response.current.relativeHumidity,
                windSpeedKmh = response.current.windSpeedKmh,
                condition = wmoCodeToCondition(response.current.weatherCode),
                isDay = response.current.isDay == 1,
                hourlyNext12h = hourlyPoints,
                dailyForecast = dailyItems,
                fetchedAtMillis = System.currentTimeMillis()
            )
        }
    }

    suspend fun searchCities(query: String): Result<List<CitySearchResult>> = withContext(Dispatchers.IO) {
        runCatching {
            if (query.trim().length < 2) return@runCatching emptyList()
            val response = geocodingApi.searchCities(query = query.trim())
            response.results.orEmpty().map { dto ->
                val regionParts = listOfNotNull(
                    dto.admin1?.takeIf { it.isNotBlank() },
                    dto.country?.takeIf { it.isNotBlank() }
                )
                CitySearchResult(
                    id = dto.id,
                    name = dto.name,
                    region = regionParts.joinToString(", "),
                    latitude = dto.latitude,
                    longitude = dto.longitude
                )
            }
        }
    }

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun resolveDeviceLocation(): ResolvedDeviceLocation? {
        if (!hasCoarseLocationPermission()) return null

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)
        val lastLocation: Location? = suspendCancellableCoroutine { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }

        val freshLocation: Location? = lastLocation ?: suspendCancellableCoroutine { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc -> cont.resume(loc) }
                .addOnFailureListener { cont.resume(null) }
        }

        val fallbackManagerLocation: Location? = if (freshLocation == null) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
            }.getOrNull()
        } else {
            null
        }

        val location = freshLocation ?: fallbackManagerLocation ?: return null
        val (city, region) = reverseGeocode(location.latitude, location.longitude)
        return ResolvedDeviceLocation(
            latitude = location.latitude,
            longitude = location.longitude,
            cityName = city,
            regionName = region
        )
    }

    private suspend fun reverseGeocode(lat: Double, lon: Double): Pair<String, String> {
        if (!Geocoder.isPresent()) {
            return "Current Location" to String.format(Locale.US, "%.2f, %.2f", lat, lon)
        }
        val geocoder = Geocoder(context, Locale.getDefault())
        val address: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        cont.resume(addresses.firstOrNull())
                    }
                }.onFailure {
                    cont.resume(null)
                }
            }
        } else {
            withContext(Dispatchers.IO) {
                runCatching {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }.getOrNull()
            }
        }

        val city = address?.locality
            ?: address?.subAdminArea
            ?: address?.adminArea
            ?: "Current Location"
        val region = listOfNotNull(
            address?.adminArea?.takeIf { it != city && it.isNotBlank() },
            address?.countryName?.takeIf { it.isNotBlank() }
        ).joinToString(", ").ifBlank {
            String.format(Locale.US, "%.2f, %.2f", lat, lon)
        }
        return city to region
    }
}
