package com.example.system

import android.content.Intent
import android.service.dreams.DreamService
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.ui.StandByScreen
import com.example.ui.StandByViewModel
import com.example.ui.theme.VoltDockTheme

class StandByDreamService : DreamService(),
    LifecycleOwner,
    SavedStateRegistryOwner,
    ViewModelStoreOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)
    private val dreamViewModelStore = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    override val viewModelStore: ViewModelStore
        get() = dreamViewModelStore

    override fun onCreate() {
        super.onCreate()
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = true
        isFullscreen = true
        isScreenBright = false

        val viewModel = ViewModelProvider(
            this,
            ViewModelProvider.AndroidViewModelFactory.getInstance(application)
        )[StandByViewModel::class.java]

        val composeView = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@StandByDreamService)
            setViewTreeSavedStateRegistryOwner(this@StandByDreamService)
            setViewTreeViewModelStoreOwner(this@StandByDreamService)

            setContent {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
                            if (asleep) finish()
                        },
                        onCycleNightMode = viewModel::cycleNightModeQuickly,
                        onRefreshWeather = viewModel::refreshWeather,
                        onOpenSettings = {
                            startActivity(
                                Intent(this@StandByDreamService, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                            )
                            finish()
                        },
                        onExitStandBy = { finish() }
                    )
                }
            }
        }
        setContentView(composeView)
    }

    override fun onDreamingStarted() {
        super.onDreamingStarted()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onDreamingStopped() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onDreamingStopped()
    }

    override fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        dreamViewModelStore.clear()
        super.onDestroy()
    }
}
