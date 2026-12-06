<div align="center">
<img src="app/src/main/res/drawable/voltdock_icon_fg_1795015132111.jpg" alt="VoltDock App Icon" width="110" />
VoltDock

Automatic Landscape StandBy Mode for Android

Turn your Android phone into an ambient bedside or desk clock & weather dock the moment you plug in or set it on a wireless charger — complete with lock-screen wake, 7 customizable clock faces, live Open-Meteo weather widgets, fluid charging animations, and OLED Night Vision mode.

![Image](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Image](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Image](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Image](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-informational?style=flat-square)
![Image](https://img.shields.io/badge/Target%20SDK-36-informational?style=flat-square)
</div>
Screenshots
Landscape StandBy Dock (Day & Charging Surge)

    Side-by-side swipeable clock and live weather widgets in forced landscape (sensorLandscape), paired with a sweeping perimeter charging surge animation when power connects.

Night Vision Crimson Mode (OLED Bedside)

    Automatically switches to an ultra-low-luminance crimson tint below 10 lux via the ambient light sensor (or continuously via settings), with minute-by-minute OLED pixel shift to prevent burn-in.

Home Configurator & Live Studio Preview

    Configure auto-launch rules, preview your landscape dock live, trigger Charge FX, customize clock typography/colors/backgrounds, and select GPS or city weather.

<div align="center">
<img src="app/src/main/res/drawable/voltdock_configurator_1796562030501.jpg" alt="VoltDock Home Configurator Screen" width="360" />
</div>
Features
⚡ Automatic Lock-Screen Launch & Dock Lifecycle

    Plug-in Auto-Launch: Foreground monitor (ChargingMonitorService) detects AC, USB, and Wireless charging transitions and launches StandByActivity directly over the lock screen (showWhenLocked + turnScreenOn + keepScreenOn).

    Auto-Dismiss on Unplug: Automatically closes StandBy mode as soon as the charger is disconnected.

    Boot Persistence: PowerBootReceiver resumes the charging monitor after device reboot or app update (BOOT_COMPLETED, MY_PACKAGE_REPLACED).

    Android Screen Saver (DreamService): Includes StandByDreamService so you can also set VoltDock as your native Android Screen Saver while docked.

🕒 7 Customizable Clock Faces

Swipe horizontally on the left widget pane in StandBy mode or pick your favorite in the configurator:

    Flip Chronos — Mechanical split-flap digital tiles

    Solar Analog — Precision analog dial with sweep-second hand

    Editorial Mono — Asymmetric stacked numerals

    Minimal Horizon — Wide, low-glow bedside time

    Orbit Ring — Concentric live progress rings

    Neon Matrix — Futurist grid-glow display

    Chrono Split — Dual-column studio timepiece

Deep Clock Styling:

    7 Bundled Fonts: Auto (style default), Space Grotesk, JetBrains Mono, Outfit, Orbitron, Bebas Neue, Playfair Display

    7 Digit Colors: White, Match Accent, Ivory, Ice Blue, Rose Quartz, Mint Frost, Solar Gold

    7 Clock Backgrounds: Obsidian, Pure AMOLED, Midnight Navy, Deep Forest, Wine Noir, Carbon Graphite, Sunset Umber

    7 Accent Glows: Amber, Electric Cyan, Mint, Crimson, Violet, Coral, Glacier

    Time Options: 12h / 24h clock format, optional live seconds, next system alarm pill

🌦️ 3 Live Weather Widgets (Open-Meteo)

Swipe horizontally on the right widget pane in StandBy mode:

    Atmosphere Now — Current temperature, high/low, animated Canvas weather symbol, humidity, wind speed, and feels-like telemetry

    Hourly Tide — Smooth 12-hour temperature curve with precipitation probability bars

    5-Day Outlook — Multi-day forecast with proportional high/low temperature range bars

Supports both Device GPS (ACCESS_COARSE_LOCATION) and Global City Search via Open-Meteo Geocoding, with °C / °F toggle and zero API keys required.
✨ Fluid Charging Effects & OLED Care

    Charging Surge Overlay (ChargingDockEffectsOverlay): Sweeping glowing perimeter border and charging progress wave triggered on power connect or previewed on demand.

    Night Vision Tint: Uses Sensor.TYPE_LIGHT to enter crimson OLED mode below 10 lux (configurable: Auto, Always Crimson, or Off).

    OLED Burn-In Protection: Smoothly shifts StandBy widgets every minute when enabled.

Tech Stack
Layer	Technology
Language	Kotlin
UI Framework	Jetpack Compose + Material Design 3
Architecture	MVVM + StateFlow (StandByViewModel, lifecycle-aware state)
Persistence	Jetpack DataStore Preferences (SettingsRepository)
Networking	Retrofit + OkHttp + Moshi (OpenMeteoApi)
Location	Google Play Services Location (FusedLocationProviderClient)
System Integration	Foreground Service (specialUse), DreamService, BatteryManager, SensorManager, AlarmManager
Testing	JUnit 4, Kotlinx Coroutines Test, Robolectric
Permissions
Permission	Purpose
INTERNET & ACCESS_NETWORK_STATE	Fetch live forecasts and city geocoding from Open-Meteo
ACCESS_COARSE_LOCATION	Optional local weather using coarse GPS coordinates
FOREGROUND_SERVICE & FOREGROUND_SERVICE_SPECIAL_USE	Keep the lightweight charger connection listener active
POST_NOTIFICATIONS	Foreground monitor notification required on Android 13+
USE_FULL_SCREEN_INTENT	Wake and display StandBy over the lock screen on Android 14+
RECEIVE_BOOT_COMPLETED	Restart the charging monitor after reboot
WAKE_LOCK	Keep the dock screen awake while charging
