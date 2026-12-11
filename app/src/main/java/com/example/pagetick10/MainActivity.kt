package com.example.pagetick10

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.pagetick10.model.ClockThemes
import com.example.pagetick10.ui.clock.FlipClockScreen
import com.example.pagetick10.ui.menu.MenuOverlay
import com.example.pagetick10.ui.menu.SettingsScreen
import com.example.pagetick10.ui.menu.SoundSceneScreen
import com.example.pagetick10.ui.menu.ThemePickerScreen
import com.example.pagetick10.ui.stats.FocusStatsScreen
import com.example.pagetick10.ui.theme.PageTick10Theme
import com.example.pagetick10.viewmodel.AppScreen
import com.example.pagetick10.viewmodel.PageTickController

class MainActivity : ComponentActivity() {

    private lateinit var controller: PageTickController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        controller = PageTickController(applicationContext)

        setContent {
            PageTick10Theme(darkTheme = true, dynamicColor = false) {
                PageTickApp(
                    controller = controller,
                    onKeepScreenOnChanged = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    },
                    onFullscreenChanged = { fullscreen ->
                        applySystemBarsFullscreen(fullscreen)
                    },
                    onToggleOrientation = {
                        val isLand = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
                        requestedOrientation = if (isLand) {
                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        } else {
                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }
                    }
                )
            }
        }
    }

    private fun applySystemBarsFullscreen(fullscreen: Boolean) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (fullscreen) {
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::controller.isInitialized) {
            controller.release()
        }
    }
}

@Composable
private fun PageTickApp(
    controller: PageTickController,
    onKeepScreenOnChanged: (Boolean) -> Unit,
    onFullscreenChanged: (Boolean) -> Unit,
    onToggleOrientation: () -> Unit
) {
    val uiState by controller.uiState.collectAsState()
    val theme = ClockThemes.byId(uiState.settings.themeId)

    LaunchedEffect(uiState.settings.keepScreenOn) {
        onKeepScreenOnChanged(uiState.settings.keepScreenOn)
    }

    LaunchedEffect(uiState.isFullscreen, uiState.screen) {
        onFullscreenChanged(uiState.isFullscreen && uiState.screen == AppScreen.CLOCK)
    }

    BackHandler(enabled = uiState.screen != AppScreen.CLOCK || uiState.isFullscreen) {
        when (uiState.screen) {
            AppScreen.THEMES, AppScreen.SOUNDS, AppScreen.STATS, AppScreen.SETTINGS -> {
                controller.navigateTo(AppScreen.MENU)
            }
            AppScreen.MENU -> controller.navigateTo(AppScreen.CLOCK)
            AppScreen.CLOCK -> controller.exitFullscreen()
        }
    }

    val shouldBlurClock = uiState.screen == AppScreen.MENU ||
        uiState.screen == AppScreen.THEMES ||
        uiState.screen == AppScreen.SOUNDS

    val clockModifier = if (shouldBlurClock && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(22.dp)
    } else {
        Modifier
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Base Layer: Main 3D Flip Clock (always live underneath the frosted menu)
        FlipClockScreen(
            uiState = uiState,
            theme = theme,
            onOpenMenu = { controller.navigateTo(AppScreen.MENU) },
            onToggleFullscreen = { controller.toggleFullscreen() },
            onToggleOrientation = onToggleOrientation,
            onToggleSecondsCard = { controller.toggleSecondsCard() },
            onCycleQuote = { controller.cycleQuote() },
            onToggleFocusPause = { controller.toggleFocusPause() },
            onStopFocus = { controller.stopFocusEarly() },
            modifier = clockModifier
        )

        // Overlay Layer: Frosted Glass Function Menu (图2)
        AnimatedVisibility(
            visible = uiState.screen == AppScreen.MENU,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            MenuOverlay(
                uiState = uiState,
                onDismiss = { controller.navigateTo(AppScreen.CLOCK) },
                onToggleMute = { controller.toggleMute() },
                onOpenSettings = { controller.navigateTo(AppScreen.SETTINGS) },
                onSelectFocusMode = { controller.setFocusMode(it) },
                onAdjustFocusMinutes = { controller.setFocusDurationMinutes(it) },
                onStartFocus = { controller.startFocus() },
                onOpenSoundScenes = { controller.navigateTo(AppScreen.SOUNDS) },
                onToggleOrientation = onToggleOrientation,
                onOpenThemes = { controller.navigateTo(AppScreen.THEMES) },
                onToggleHourlyChime = { controller.toggleHourlyChime() },
                onToggleBurnIn = { controller.toggleBurnInProtection() },
                onToggle24Hour = { controller.toggle24Hour() },
                onOpenStats = { controller.navigateTo(AppScreen.STATS) },
                onShowPhase2Toast = { controller.showToast(it) }
            )
        }

        // Sub-screen: Themes & Wallpapers
        AnimatedVisibility(
            visible = uiState.screen == AppScreen.THEMES,
            enter = fadeIn() + slideInVertically { it / 12 },
            exit = fadeOut() + slideOutVertically { it / 12 }
        ) {
            ThemePickerScreen(
                selectedThemeId = uiState.settings.themeId,
                onSelectTheme = { controller.selectTheme(it) },
                onBack = { controller.navigateTo(AppScreen.MENU) },
                onDone = { controller.navigateTo(AppScreen.CLOCK) }
            )
        }

        // Sub-screen: Sound Scenes
        AnimatedVisibility(
            visible = uiState.screen == AppScreen.SOUNDS,
            enter = fadeIn() + slideInVertically { it / 12 },
            exit = fadeOut() + slideOutVertically { it / 12 }
        ) {
            SoundSceneScreen(
                settings = uiState.settings,
                onSelectScene = { controller.selectSoundScene(it) },
                onVolumeChange = { controller.setSoundVolume(it) },
                onToggleFlipSound = { controller.toggleFlipSound() },
                onBack = { controller.navigateTo(AppScreen.MENU) },
                onDone = { controller.navigateTo(AppScreen.CLOCK) }
            )
        }

        // Sub-screen: Focus Statistics (图3)
        AnimatedVisibility(
            visible = uiState.screen == AppScreen.STATS,
            enter = fadeIn() + slideInVertically { it / 10 },
            exit = fadeOut() + slideOutVertically { it / 10 }
        ) {
            FocusStatsScreen(
                sessions = uiState.sessions,
                onBack = { controller.navigateTo(AppScreen.MENU) },
                onSeedSampleData = { controller.seedSampleFocusData() }
            )
        }

        // Sub-screen: Settings
        AnimatedVisibility(
            visible = uiState.screen == AppScreen.SETTINGS,
            enter = fadeIn() + slideInVertically { it / 10 },
            exit = fadeOut() + slideOutVertically { it / 10 }
        ) {
            SettingsScreen(
                settings = uiState.settings,
                sessionCount = uiState.sessions.size,
                onToggle24Hour = { controller.toggle24Hour() },
                onToggleSeconds = { controller.toggleSecondsCard() },
                onToggleDateQuote = { controller.toggleDateAndQuote() },
                onToggleKeepScreenOn = { controller.toggleKeepScreenOn() },
                onToggleFlipSound = { controller.toggleFlipSound() },
                onToggleBurnIn = { controller.toggleBurnInProtection() },
                onToggleChime = { controller.toggleHourlyChime() },
                onSetCustomQuote = { controller.setCustomQuote(it) },
                onSelectFocusTag = { controller.setFocusTag(it) },
                onSeedSampleData = { controller.seedSampleFocusData() },
                onClearData = { controller.clearFocusData() },
                onBack = { controller.navigateTo(AppScreen.MENU) }
            )
        }

        // Floating Toast Pill
        AnimatedVisibility(
            visible = uiState.toastMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 52.dp)
        ) {
            uiState.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xEB18181D))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(text = msg, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}
