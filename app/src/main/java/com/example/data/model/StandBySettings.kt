package com.example.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentGlacier
import com.example.ui.theme.AccentMint
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.ClockBgAmoled
import com.example.ui.theme.ClockBgCarbon
import com.example.ui.theme.ClockBgDeepForest
import com.example.ui.theme.ClockBgMidnightNavy
import com.example.ui.theme.ClockBgObsidian
import com.example.ui.theme.ClockBgWarmUmber
import com.example.ui.theme.ClockBgWineNoir
import com.example.ui.theme.DigitCrispWhite
import com.example.ui.theme.DigitIceBlue
import com.example.ui.theme.DigitMintFrost
import com.example.ui.theme.DigitRoseQuartz
import com.example.ui.theme.DigitSolarGold
import com.example.ui.theme.DigitWarmIvory
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.OrbitronFamily
import com.example.ui.theme.OutfitFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.SfCompactFamily
import com.example.ui.theme.SfMonoFamily
import com.example.ui.theme.SfProFamily
import com.example.ui.theme.SfProRailsFamily
import com.example.ui.theme.SfProSoftFamily
import com.example.ui.theme.SfRoundedFamily
import com.example.ui.theme.SfSerifFamily
import com.example.ui.theme.SpaceGroteskFamily

enum class ClockStyle(
    val displayName: String,
    val subtitle: String
) {
    FLIP_CHRONOS("Flip Chronos", "Mechanical split-flap tiles"),
    SOLAR_ANALOG("Solar Analog", "Sweep-second precision dial"),
    EDITORIAL_MONO("Editorial Mono", "Asymmetric stacked numerals"),
    MINIMAL_HORIZON("Minimal Horizon", "Wide low-glow bedside time"),
    ORBIT_RING("Orbit Ring", "Concentric live progress rings"),
    NEON_MATRIX("Neon Matrix", "Futurist grid-glow display"),
    CHRONO_SPLIT("Chrono Split", "Dual-column studio timepiece")
}

enum class ClockFontOption(
    val displayName: String,
    val fontFamily: FontFamily?
) {
    STYLE_DEFAULT("Auto", null),
    SF_PRO("SF Pro", SfProFamily),
    SF_PRO_SOFT("SF Pro Soft", SfProSoftFamily),
    SF_PRO_RAILS("SF Pro Rails", SfProRailsFamily),
    SF_ROUNDED("SF Rounded", SfRoundedFamily),
    SF_MONO("SF Mono", SfMonoFamily),
    SF_SERIF("SF Serif", SfSerifFamily),
    SF_COMPACT("SF Compact", SfCompactFamily),
    SPACE_GROTESK("Grotesk", SpaceGroteskFamily),
    JETBRAINS_MONO("Mono", JetBrainsMonoFamily),
    OUTFIT("Rounded", OutfitFamily),
    ORBITRON("Orbitron", OrbitronFamily),
    BEBAS_NEUE("Condensed", BebasNeueFamily),
    PLAYFAIR_DISPLAY("Serif", PlayfairDisplayFamily)
}

enum class ClockTextColorPreset(
    val displayName: String,
    val color: Color?
) {
    CRISP_WHITE("White", DigitCrispWhite),
    MATCH_ACCENT("Accent", null),
    WARM_IVORY("Ivory", DigitWarmIvory),
    ICE_BLUE("Ice", DigitIceBlue),
    ROSE_QUARTZ("Rose", DigitRoseQuartz),
    MINT_FROST("Mint", DigitMintFrost),
    SOLAR_GOLD("Gold", DigitSolarGold)
}

enum class ClockBackgroundPreset(
    val displayName: String,
    val surfaceColor: Color
) {
    OBSIDIAN_SLATE("Obsidian", ClockBgObsidian),
    PURE_AMOLED("AMOLED", ClockBgAmoled),
    MIDNIGHT_NAVY("Navy", ClockBgMidnightNavy),
    DEEP_FOREST("Forest", ClockBgDeepForest),
    WINE_NOIR("Wine", ClockBgWineNoir),
    CARBON_GRAPHITE("Graphite", ClockBgCarbon),
    SUNSET_UMBER("Umber", ClockBgWarmUmber)
}

enum class WeatherWidgetStyle(
    val displayName: String,
    val subtitle: String
) {
    ATMOSPHERE_NOW("Atmosphere Now", "Live sky canvas & telemetry"),
    HOURLY_TIDE("Hourly Tide", "12-hour temperature curve"),
    FIVE_DAY_OUTLOOK("5-Day Outlook", "Daily high/low range bars")
}

enum class AccentPreset(
    val displayName: String,
    val color: Color
) {
    AMBER_EMBER("Amber", AccentAmber),
    ELECTRIC_CYAN("Cyan", AccentCyan),
    MINT_PULSE("Mint", AccentMint),
    CRIMSON_NIGHT("Crimson", AccentCrimson),
    VIOLET_GLOW("Violet", AccentViolet),
    CORAL_HEAT("Coral", AccentCoral),
    GLACIER_WHITE("Glacier", AccentGlacier)
}

enum class NightModePolicy(
    val displayName: String,
    val subtitle: String
) {
    AUTO_AMBIENT_LIGHT("Auto (Light Sensor)", "Switches to crimson tint below 10 lux"),
    ALWAYS_ON("Always Crimson", "OLED red-tint active continuously"),
    OFF("Off", "Always show full accent palette")
}

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F")
}

enum class StandByLayoutMode(
    val displayName: String,
    val subtitle: String
) {
    FULLSCREEN_PAGES("Fullscreen Pages", "Separate full-screen page for each widget"),
    SPLIT_DOCK("Split Dual Dock", "Clock and weather widgets side by side")
}

enum class StandByWidgetPage(val label: String) {
    DIGITAL_CLOCK("Digital Clock"),
    STUDIO_CLOCK("Studio Clock"),
    WEATHER_NOW("Weather Now"),
    WEATHER_HOURLY("Hourly Tide"),
    WEATHER_OUTLOOK("5-Day Outlook")
}

data class StandBySettings(
    val autoLaunchOnCharge: Boolean = true,
    val autoDismissOnUnplug: Boolean = true,
    val chargingAnimationsEnabled: Boolean = true,
    val layoutMode: StandByLayoutMode = StandByLayoutMode.FULLSCREEN_PAGES,
    val clockStyle: ClockStyle = ClockStyle.FLIP_CHRONOS,
    val clockFont: ClockFontOption = ClockFontOption.STYLE_DEFAULT,
    val clockTextColor: ClockTextColorPreset = ClockTextColorPreset.CRISP_WHITE,
    val clockBackground: ClockBackgroundPreset = ClockBackgroundPreset.OBSIDIAN_SLATE,
    val weatherStyle: WeatherWidgetStyle = WeatherWidgetStyle.ATMOSPHERE_NOW,
    val accentPreset: AccentPreset = AccentPreset.AMBER_EMBER,
    val nightModePolicy: NightModePolicy = NightModePolicy.AUTO_AMBIENT_LIGHT,
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val use24HourClock: Boolean = false,
    val showSeconds: Boolean = true,
    val oledBurnInProtection: Boolean = true,
    val sleepModeEnabled: Boolean = false,
    val sleepTimeoutSeconds: Int = 900,
    val useDeviceLocation: Boolean = true,
    val savedCityName: String = "San Francisco",
    val savedRegionName: String = "California, United States",
    val savedLatitude: Double = 37.7749,
    val savedLongitude: Double = -122.4194
)
