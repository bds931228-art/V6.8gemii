package com.chery.eq7launcher

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.chery.eq7launcher.audio.SpeedAlertPlayer
import com.chery.eq7launcher.data.LauncherPreferences
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.components.BottomGlassDock
import com.chery.eq7launcher.ui.components.TopStatusBar
import com.chery.eq7launcher.ui.panels.*
import com.chery.eq7launcher.ui.screens.HomeThemeStage
import com.chery.eq7launcher.ui.screens.SubPagesContent
import com.chery.eq7launcher.ui.theme.CheryEQ7Theme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val alertPlayer = SpeedAlertPlayer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = LauncherPreferences(applicationContext)

        setContent {
            val scope = rememberCoroutineScope()
            val savedState by prefs.stateFlow.collectAsState(initial = LauncherState())
            var state by remember { mutableStateOf(LauncherState()) }

            LaunchedEffect(savedState) {
                state = savedState.copy(activePanel = state.activePanel, subPage = state.subPage, mediaPlaying = state.mediaPlaying)
            }

            fun updateAndPersist(newState: LauncherState) {
                state = newState
                scope.launch { prefs.saveState(newState) }
            }

            val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                    updateAndPersist(state.copy(customWallpaperUri = uri.toString()))
                }
            }

            LaunchedEffect(state.speedKmh, state.speedLimitKmh, state.speedAlertToneEnabled) {
                alertPlayer.playAlertIfDue(state.speedAlertToneEnabled, state.isOverSpeed)
            }

            CheryEQ7Theme(accent = state.accentColor) {
                Box(modifier = Modifier.fillMaxSize().background(Color(0xFF060B10))) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TopStatusBar(
                            state = state,
                            onToggleLang = { updateAndPersist(state.copy(isEnglish = !state.isEnglish)) },
                            onCycleTheme = {
                                val themes = LauncherTheme.entries
                                val next = themes[(themes.indexOf(state.theme) + 1) % themes.size]
                                updateAndPersist(state.copy(theme = next))
                            },
                            onOpenStatus = { state = state.copy(activePanel = ActivePanel.VEHICLE_STATUS) }
                        )

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (state.subPage == SubPage.HOME) {
                                HomeThemeStage(
                                    state = state,
                                    onSelectCity = { updateAndPersist(state.copy(selectedCity = it)) },
                                    onOpenColorPicker = { state = state.copy(activePanel = ActivePanel.COLOR_PICKER) }
                                )
                            } else {
                                SubPagesContent(state = state, onSelectPage = { state = state.copy(subPage = it) })
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp), contentAlignment = Alignment.Center) {
                            BottomGlassDock(
                                state = state,
                                onSelectPage = { state = state.copy(subPage = it, activePanel = ActivePanel.NONE) },
                                onOpenPanel = { state = state.copy(activePanel = it) },
                                onToggleMedia = { state = state.copy(mediaPlaying = !state.mediaPlaying) }
                            )
                        }
                    }

                    when (state.activePanel) {
                        ActivePanel.SETTINGS -> ControlCenterPanel(
                            state = state,
                            onUpdate = { updateAndPersist(it) },
                            onPickWallpaper = { wallpaperPicker.launch(arrayOf("image/*")) },
                            onClearWallpaper = { updateAndPersist(state.copy(customWallpaperUri = null)) },
                            onSaveAndApply = { scope.launch { prefs.saveState(state) } },
                            onOpenScreenClean = { state = state.copy(activePanel = ActivePanel.SCREEN_CLEAN) },
                            onClose = { state = state.copy(activePanel = ActivePanel.NONE) }
                        )
                        ActivePanel.CLIMATE -> ClimateControlPanel(state, ::updateAndPersist) { state = state.copy(activePanel = ActivePanel.NONE) }
                        ActivePanel.VEHICLE_STATUS -> VehicleStatusPanel(state, ::updateAndPersist) { state = state.copy(activePanel = ActivePanel.NONE) }
                        ActivePanel.COLOR_PICKER -> ThemeColorPickerPanel(state, { updateAndPersist(state.copy(accentColor = it)) }) { state = state.copy(activePanel = ActivePanel.NONE) }
                        ActivePanel.SCREEN_CLEAN -> ScreenCleanOverlay(state.isEnglish) { state = state.copy(activePanel = ActivePanel.NONE) }
                        ActivePanel.NONE -> Unit
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        alertPlayer.release()
        super.onDestroy()
    }
}
