package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.TemperatureUnit
import com.example.data.weather.WeatherCondition
import com.example.data.weather.formatTemp
import com.example.data.weather.wmoCodeToCondition
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("VoltDock", appName)
    }

    @Test
    fun `weather condition mapping and temperature formatting work accurately`() {
        assertEquals(WeatherCondition.CLEAR, wmoCodeToCondition(0))
        assertEquals(WeatherCondition.THUNDERSTORM, wmoCodeToCondition(95))
        assertEquals("20°", 20.0.formatTemp(TemperatureUnit.CELSIUS))
        assertEquals("68°", 20.0.formatTemp(TemperatureUnit.FAHRENHEIT))
    }
}
