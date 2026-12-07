package com.example

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.system.ChargingEventBus
import com.example.ui.StandByScreen
import com.example.ui.StandByViewModel
import com.example.ui.theme.VoltDockTheme

class StandByActivity : ComponentActivity() {

    private val viewModel: StandByViewModel by viewModels()
    private var launchedByCharge: Boolean = false
    private var observedChargingYet: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        launchedByCharge = intent?.getBooleanExtra(EXTRA_LAUNCHED_BY_CHARGE, false) ?: false

        configureLockScreenWindow()
        enableEdgeToEdge()
        hideSystemBars()

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val powerConnectedEvent by ChargingEventBus.isPowerConnected.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.battery.isCharging) {
                if (uiState.battery.isCharging) {
                    observedChargingYet = true
                } else if (launchedByCharge && observedChargingYet && uiState.settings.autoDismissOnUnplug) {
                    finish()
                }
            }

            LaunchedEffect(powerConnectedEvent) {
                if (launchedByCharge && powerConnectedEvent == false && uiState.settings.autoDismissOnUnplug) {
                    finish()
                }
            }

            VoltDockTheme(accentColor = uiState.settings.accentPreset.color) {
                StandByScreen(
                    uiState = uiState,
                    onClockStyleChanged = viewModel::setClockStyle,
                    onWeatherStyleChanged = viewModel::setWeatherStyle,
                    onClockFontChanged = viewModel::setClockFont,
                    onClockTextColorChanged = viewModel::setClockTextColor,
                    onClockBackgroundChanged = viewModel::setClockBackground,
                    onToggleLayoutMode = viewModel::toggleLayoutModeQuickly,
                    onToggleSleepMode = {
                        viewModel.setSleepModeEnabled(!uiState.settings.sleepModeEnabled)
                    },
                    onSleepStateChanged = { asleep ->
                        applySleepScreenState(asleep)
                    },
                    onCycleNightMode = viewModel::cycleNightModeQuickly,
                    onRefreshWeather = viewModel::refreshWeather,
                    onOpenSettings = {
                        startActivity(
                            Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                            }
                        )
                        finish()
                    },
                    onExitStandBy = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(EXTRA_LAUNCHED_BY_CHARGE, false)) {
            launchedByCharge = true
        }
        applySleepScreenState(false)
        hideSystemBars()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            hideSystemBars()
        }
    }

    private fun configureLockScreenWindow() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun applySleepScreenState(asleep: Boolean) {
        if (asleep) {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = 0.005f
            window.attributes = params
        } else {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val params = window.attributes
            params.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = params
        }
    }

    private fun hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    companion object {
        const val EXTRA_LAUNCHED_BY_CHARGE = "extra_launched_by_charge"
    }
}
