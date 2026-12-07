package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun standby_defaults_to_fullscreen_widget_pages() {
    val settings = com.example.data.model.StandBySettings()
    assertEquals(com.example.data.model.StandByLayoutMode.FULLSCREEN_PAGES, settings.layoutMode)
    assertEquals(5, com.example.data.model.StandByWidgetPage.entries.size)
    assertEquals(
      com.example.data.model.StandByWidgetPage.DIGITAL_CLOCK,
      com.example.data.model.StandByWidgetPage.entries.first()
    )
    assertEquals(false, settings.sleepModeEnabled)
    assertEquals(900, settings.sleepTimeoutSeconds)
    val fontNames = com.example.data.model.ClockFontOption.entries.map { it.displayName }
    assertTrue(
      listOf(
        "SF Pro",
        "SF Pro Soft",
        "SF Pro Rails",
        "SF Rounded",
        "SF Mono",
        "SF Serif",
        "SF Compact"
      ).all { it in fontNames }
    )
  }
}
