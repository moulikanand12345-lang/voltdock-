<div align="center">

<img src="app/src/main/res/drawable/voltdock_icon_fg_1795015132111.jpg" alt="VoltDock App Icon" width="110" />

# VoltDock

**Automatic Landscape StandBy Mode for Android**

Turn your Android phone into an ambient bedside or desk clock & weather dock the moment you plug in or set it on a wireless charger — complete with lock-screen wake, 7 customizable clock faces, live Open-Meteo weather widgets, fluid charging animations, and OLED Night Vision mode.

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Language](https://img.shields.io/badge/Kotlin-2.4-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![UI](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Min SDK](https://img.shields.io/badge/Min%20SDK-24%20(Android%207.0)-informational?style=flat-square)
![Target SDK](https://img.shields.io/badge/Target%20SDK-36-informational?style=flat-square)

</div>

---

## Screenshots

### Landscape StandBy Dock (Day & Charging Surge)
> Side-by-side swipeable clock and live weather widgets in forced landscape (`sensorLandscape`), paired with a sweeping perimeter charging surge animation when power connects.

![VoltDock Landscape StandBy Dock](app/src/main/res/drawable/voltdock_standby_landscape_1796562029545.jpg)

### Night Vision Crimson Mode (OLED Bedside)
> Automatically switches to an ultra-low-luminance crimson tint below `10 lux` via the ambient light sensor (or continuously via settings), with minute-by-minute OLED pixel shift to prevent burn-in.

![VoltDock Night Vision Mode](app/src/main/res/drawable/voltdock_night_tint_1796562030079.jpg)

### Home Configurator & Live Studio Preview
> Configure auto-launch rules, preview your landscape dock live, trigger Charge FX, customize clock typography/colors/backgrounds, and select GPS or city weather.

<div align="center">
  <img src="app/src/main/res/drawable/voltdock_configurator_1796562030501.jpg" alt="VoltDock Home Configurator Screen" width="360" />
</div>

---

## Features

### ⚡ Automatic Lock-Screen Launch & Dock Lifecycle
- **Plug-in Auto-Launch:** Foreground monitor (`ChargingMonitorService`) detects AC, USB, and Wireless charging transitions and launches `StandByActivity` directly over the lock screen (`showWhenLocked` + `turnScreenOn` + `keepScreenOn`).
- **Auto-Dismiss on Unplug:** Automatically closes StandBy mode as soon as the charger is disconnected.
- **Boot Persistence:** `PowerBootReceiver` resumes the charging monitor after device reboot or app update (`BOOT_COMPLETED`, `MY_PACKAGE_REPLACED`).
- **Android Screen Saver (`DreamService`):** Includes `StandByDreamService` so you can also set VoltDock as your native Android Screen Saver while docked.

### 🕒 7 Customizable Clock Faces
Swipe horizontally on the left widget pane in StandBy mode or pick your favorite in the configurator:
1. **Flip Chronos** — Mechanical split-flap digital tiles
2. **Solar Analog** — Precision analog dial with sweep-second hand
3. **Editorial Mono** — Asymmetric stacked numerals
4. **Minimal Horizon** — Wide, low-glow bedside time
5. **Orbit Ring** — Concentric live progress rings
6. **Neon Matrix** — Futurist grid-glow display
7. **Chrono Split** — Dual-column studio timepiece

**Deep Clock Styling:**
- **7 Bundled Fonts:** Auto (style default), Space Grotesk, JetBrains Mono, Outfit, Orbitron, Bebas Neue, Playfair Display
- **7 Digit Colors:** White, Match Accent, Ivory, Ice Blue, Rose Quartz, Mint Frost, Solar Gold
- **7 Clock Backgrounds:** Obsidian, Pure AMOLED, Midnight Navy, Deep Forest, Wine Noir, Carbon Graphite, Sunset Umber
- **7 Accent Glows:** Amber, Electric Cyan, Mint, Crimson, Violet, Coral, Glacier
- **Time Options:** 12h / 24h clock format, optional live seconds, next system alarm pill

### 🌦️ 3 Live Weather Widgets (Open-Meteo)
Swipe horizontally on the right widget pane in StandBy mode:
1. **Atmosphere Now** — Current temperature, high/low, animated Canvas weather symbol, humidity, wind speed, and feels-like telemetry
2. **Hourly Tide** — Smooth 12-hour temperature curve with precipitation probability bars
3. **5-Day Outlook** — Multi-day forecast with proportional high/low temperature range bars

Supports both **Device GPS (`ACCESS_COARSE_LOCATION`)** and **Global City Search** via Open-Meteo Geocoding, with °C / °F toggle and zero API keys required.

### ✨ Fluid Charging Effects & OLED Care
- **Charging Surge Overlay (`ChargingDockEffectsOverlay`):** Sweeping glowing perimeter border and charging progress wave triggered on power connect or previewed on demand.
- **Night Vision Tint:** Uses `Sensor.TYPE_LIGHT` to enter crimson OLED mode below `10 lux` (configurable: Auto, Always Crimson, or Off).
- **OLED Burn-In Protection:** Smoothly shifts StandBy widgets every minute when enabled.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language** | Kotlin |
| **UI Framework** | Jetpack Compose + Material Design 3 |
| **Architecture** | MVVM + StateFlow (`StandByViewModel`, lifecycle-aware state) |
| **Persistence** | Jetpack DataStore Preferences (`SettingsRepository`) |
| **Networking** | Retrofit + OkHttp + Moshi (`OpenMeteoApi`) |
| **Location** | Google Play Services Location (`FusedLocationProviderClient`) |
| **System Integration** | Foreground Service (`specialUse`), `DreamService`, `BatteryManager`, `SensorManager`, `AlarmManager` |
| **Testing** | JUnit 4, Kotlinx Coroutines Test, Robolectric |

---

## Permissions

| Permission | Purpose |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Fetch live forecasts and city geocoding from Open-Meteo |
| `ACCESS_COARSE_LOCATION` | Optional local weather using coarse GPS coordinates |
| `FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE` | Keep the lightweight charger connection listener active |
| `POST_NOTIFICATIONS` | Foreground monitor notification required on Android 13+ |
| `USE_FULL_SCREEN_INTENT` | Wake and display StandBy over the lock screen on Android 14+ |
| `RECEIVE_BOOT_COMPLETED` | Restart the charging monitor after reboot |
| `WAKE_LOCK` | Keep the dock screen awake while charging |

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt                     # Entry point & permission / settings coordinator
├── StandByActivity.kt                  # Forced sensorLandscape lock-screen dock activity
├── data/
│   ├── model/StandBySettings.kt        # Clock styles, fonts, colors, weather & night enums
│   ├── preferences/SettingsRepository.kt # DataStore persistence
│   └── weather/                        # Open-Meteo Retrofit API, models & repository
├── system/
│   ├── AmbientLightMonitor.kt          # Lux sensor listener for Auto Night Vision
│   ├── BatteryTelemetryMonitor.kt      # Charge source (AC/USB/Wireless) & level monitor
│   ├── ChargingMonitorService.kt       # Background power connect/disconnect FGS
│   ├── ClockSnapshot.kt                # API 24+ compatible date/time snapshot helper
│   ├── NextAlarmHelper.kt              # Reads next system alarm for dock display
│   ├── PowerBootReceiver.kt            # Boot & package-replace receiver
│   └── StandByDreamService.kt          # Android Screen Saver (DreamService) integration
└── ui/
    ├── ClockCustomizationCard.kt       # Clock face, font, digit, background & accent UI
    ├── HomeConfiguratorScreen.kt       # Main configurator dashboard & live preview
    ├── StandByScreen.kt                # Landscape StandBy container & auto-hide controls
    ├── StandByViewModel.kt             # Unified UI state & weather/battery orchestration
    ├── theme/                          # Material 3 colors, typography & bundled fonts
    └── widgets/
        ├── ChargingEffects.kt          # Glowing charging border & wave overlay
        ├── ClockWidgets.kt             # Primary clock faces
        ├── ExtraClockWidgets.kt        # Additional studio clock faces
        └── WeatherWidgets.kt           # Atmosphere Now, Hourly Tide & 5-Day Outlook
```

---

## Building & Running Locally

### Prerequisites
- **JDK 21**
- **Android SDK** (compileSdk `36`, minSdk `24`)
- **Gradle 9.3.1** (or use the included Gradle wrapper)

### Build Debug APK
```bash
./gradlew assembleDebug
```
The generated APK will be located at:
```text
app/build/outputs/apk/debug/app-debug.apk
```

### Run Unit & Robolectric Tests
```bash
./gradlew :app:testDebugUnitTest
```

---

## Automated GitHub Actions APK Builds

This repository includes a CI workflow at `.github/workflows/build.yml` that automatically builds a debug APK on every `push`, `pull_request`, or manual `workflow_dispatch`:

1. Sets up **JDK 21** (`temurin`) and **Gradle 9.3.1**.
2. Accepts Android SDK licenses automatically.
3. Restores `debug.keystore` from `debug.keystore.base64` (or generates one via `keytool`).
4. Runs `gradle assembleDebug --no-daemon`.
5. Uploads `app/build/outputs/apk/debug/*.apk` as the `voltdock-debug-apk` workflow artifact.

To download the APK from GitHub: open the **Actions** tab → select the latest **Build VoltDock APK** run → download **voltdock-debug-apk** under **Artifacts**.

---

## First-Time Device Setup

1. Install `app-debug.apk` on your Android phone (Android 7.0+ / API 24+).
2. Open **VoltDock** and tap **Allow** for Notifications (Android 13+) so the background charging detector can run.
3. On Android 14+, tap **Grant** on *Allow Lock-Screen Display* to enable Full-Screen Intent over the lock screen.
4. *(Optional)* Tap **Configure** on *Android Screen Saver Mode* to also set VoltDock as your system Screen Saver.
5. Plug in your charger or place your phone on a wireless stand in landscape to launch StandBy automatically.
