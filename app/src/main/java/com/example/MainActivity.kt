package com.example

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.HomeConfiguratorScreen
import com.example.ui.StandByViewModel
import com.example.ui.theme.VoltDockTheme

class MainActivity : ComponentActivity() {

    private val viewModel: StandByViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val lifecycleOwner = LocalLifecycleOwner.current

            var hasNotifications by remember { mutableStateOf(checkNotificationPermission()) }
            var hasFullScreenIntent by remember { mutableStateOf(checkFullScreenIntentPermission()) }
            var hasCoarseLocation by remember { mutableStateOf(checkLocationPermission()) }

            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        hasNotifications = checkNotificationPermission()
                        hasFullScreenIntent = checkFullScreenIntentPermission()
                        hasCoarseLocation = checkLocationPermission()
                        viewModel.syncMonitorServiceState()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
            }

            val notificationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasNotifications = granted
                if (granted && uiState.settings.autoLaunchOnCharge) {
                    viewModel.syncMonitorServiceState()
                }
            }

            val locationLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->
                hasCoarseLocation = granted
                viewModel.onLocationPermissionResult(granted)
            }

            VoltDockTheme(accentColor = uiState.settings.accentPreset.color) {
                HomeConfiguratorScreen(
                    uiState = uiState,
                    hasNotificationPermission = hasNotifications,
                    hasFullScreenIntentPermission = hasFullScreenIntent,
                    hasCoarseLocationPermission = hasCoarseLocation,
                    onLaunchStandBy = {
                        startActivity(
                            Intent(this, StandByActivity::class.java).apply {
                                putExtra(StandByActivity.EXTRA_LAUNCHED_BY_CHARGE, false)
                            }
                        )
                    },
                    onToggleAutoLaunch = { enabled ->
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotifications) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        viewModel.setAutoLaunchOnCharge(enabled)
                    },
                    onToggleAutoDismiss = viewModel::setAutoDismissOnUnplug,
                    onToggleChargingAnimations = viewModel::setChargingAnimationsEnabled,
                    onSelectLayoutMode = viewModel::setLayoutMode,
                    onSelectClockStyle = viewModel::setClockStyle,
                    onSelectClockFont = viewModel::setClockFont,
                    onSelectClockTextColor = viewModel::setClockTextColor,
                    onSelectClockBackground = viewModel::setClockBackground,
                    onSelectWeatherStyle = viewModel::setWeatherStyle,
                    onSelectAccentPreset = viewModel::setAccentPreset,
                    onSelectNightMode = viewModel::setNightModePolicy,
                    onSelectTemperatureUnit = viewModel::setTemperatureUnit,
                    onToggle24Hour = viewModel::setUse24HourClock,
                    onToggleShowSeconds = viewModel::setShowSeconds,
                    onToggleOledShift = viewModel::setOledBurnInProtection,
                    onToggleSleepMode = viewModel::setSleepModeEnabled,
                    onSelectSleepTimeoutSeconds = viewModel::setSleepTimeoutSeconds,
                    onRequestNotificationPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenFullScreenIntentSettings = {
                        openFullScreenIntentSettings()
                    },
                    onOpenDreamSettings = {
                        openDreamSettings()
                    },
                    onRequestLocationWeather = {
                        if (hasCoarseLocation) {
                            viewModel.onLocationPermissionResult(true)
                        } else {
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                    },
                    onRefreshWeather = viewModel::refreshWeather,
                    onSearchQueryChanged = viewModel::updateCitySearchQuery,
                    onSelectCity = viewModel::selectCity,
                    onDismissLocationMessage = viewModel::clearLocationMessage
                )
            }
        }
    }

    private fun checkNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    private fun checkFullScreenIntentPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.canUseFullScreenIntent() ?: true
        } else {
            true
        }
    }

    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun openFullScreenIntentSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val intent = Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = Uri.parse("package:$packageName")
            }
            runCatching { startActivity(intent) }
        }
    }

    private fun openDreamSettings() {
        val intent = Intent(Settings.ACTION_DREAM_SETTINGS)
        val fallback = Intent(Settings.ACTION_DISPLAY_SETTINGS)
        runCatching { startActivity(intent) }
            .onFailure { runCatching { startActivity(fallback) } }
    }
}
