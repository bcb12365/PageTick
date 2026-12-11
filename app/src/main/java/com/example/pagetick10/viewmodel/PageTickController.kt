package com.example.pagetick10.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.pagetick10.audio.SoundEngine
import com.example.pagetick10.data.FocusDatabaseHelper
import com.example.pagetick10.data.SettingsRepository
import com.example.pagetick10.model.ClockSettings
import com.example.pagetick10.model.DailyQuotes
import com.example.pagetick10.model.FlipAnimationStyle
import com.example.pagetick10.model.FlipSoundStyle
import com.example.pagetick10.model.FlipStylePreset
import com.example.pagetick10.model.FocusBackgroundPreset
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.FocusSession
import com.example.pagetick10.model.SoundScene
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime

enum class AppScreen {
    CLOCK, MENU, FOCUS_SETUP, FOCUS_RUNNING, THEMES, SOUNDS, STATS, SETTINGS
}

data class FocusTimerState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val isUnlimited: Boolean = false,
    val mode: FocusMode = FocusMode.POMODORO,
    val tag: String = "默认",
    val targetSeconds: Int = 25 * 60,
    val elapsedSeconds: Int = 0,
    val startTimeMillis: Long = 0L
) {
    val activeSeconds: Int
        get() = if (isUnlimited) elapsedSeconds else (targetSeconds - elapsedSeconds).coerceAtLeast(0)

    val useThreeCards: Boolean
        get() = if (isUnlimited) elapsedSeconds >= 3600 else targetSeconds >= 3600

    val displayHours: Int
        get() = activeSeconds / 3600

    val displayMinutesOfHour: Int
        get() = (activeSeconds % 3600) / 60

    val displayMinutes: Int
        get() = activeSeconds / 60

    val displaySeconds: Int
        get() = activeSeconds % 60

    val progress: Float
        get() = if (isUnlimited || targetSeconds <= 0) {
            (elapsedSeconds % 3600) / 3600f
        } else {
            (elapsedSeconds.toFloat() / targetSeconds.toFloat()).coerceIn(0f, 1f)
        }
}

data class PageTickUiState(
    val now: LocalDateTime = LocalDateTime.now(),
    val screen: AppScreen = AppScreen.CLOCK,
    val isFullscreen: Boolean = false,
    val settings: ClockSettings = ClockSettings(),
    val focusTimer: FocusTimerState = FocusTimerState(),
    val sessions: List<FocusSession> = emptyList(),
    val burnInOffsetX: Float = 0f,
    val burnInOffsetY: Float = 0f,
    val toastMessage: String? = null
)

class PageTickController(context: Context) {

    private val appContext = context.applicationContext
    private val settingsRepo = SettingsRepository(appContext)
    private val dbHelper = FocusDatabaseHelper(appContext)
    private val soundEngine = SoundEngine()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _uiState = MutableStateFlow(
        PageTickUiState(
            now = LocalDateTime.now(),
            settings = settingsRepo.settings.value
        )
    )
    val uiState: StateFlow<PageTickUiState> = _uiState.asStateFlow()

    private val burnInOffsets = listOf(
        0f to 0f,
        6f to -5f,
        -7f to 4f,
        5f to 7f,
        -6f to -6f,
        8f to 2f,
        -4f to 8f
    )
    private var burnInStep = 0
    private var lastMinute = LocalDateTime.now().minute
    private var lastHour = LocalDateTime.now().hour

    init {
        loadSessions()
        scope.launch {
            settingsRepo.settings.collect { settings ->
                _uiState.update { it.copy(settings = settings) }
                soundEngine.updateAmbient(
                    scene = settings.activeSoundScene,
                    volume = settings.soundVolume,
                    muted = settings.soundMuted
                )
            }
        }
        startClockLoop()
    }

    private fun startClockLoop() {
        scope.launch {
            while (isActive) {
                val now = LocalDateTime.now()
                val state = _uiState.value

                // Minute change -> flip sound + burn-in shift + hourly chime
                if (now.minute != lastMinute) {
                    lastMinute = now.minute
                    if (!state.focusTimer.isActive && state.settings.flipSoundEnabled && !state.settings.soundMuted) {
                        soundEngine.playFlipClick(state.settings.flipSoundStyle)
                    }
                    if (state.settings.burnInProtection) {
                        burnInStep = (burnInStep + 1) % burnInOffsets.size
                        val (dx, dy) = burnInOffsets[burnInStep]
                        _uiState.update { it.copy(burnInOffsetX = dx, burnInOffsetY = dy) }
                    } else if (state.burnInOffsetX != 0f || state.burnInOffsetY != 0f) {
                        _uiState.update { it.copy(burnInOffsetX = 0f, burnInOffsetY = 0f) }
                    }
                }

                if (now.hour != lastHour && now.minute == 0 && now.second <= 1) {
                    lastHour = now.hour
                    if (state.settings.hourlyChime && !state.settings.soundMuted) {
                        soundEngine.playHourlyChime()
                    }
                }

                // Focus timer tick
                val timer = state.focusTimer
                if (timer.isActive && !timer.isPaused) {
                    val nextElapsed = timer.elapsedSeconds + 1
                    val finished = !timer.isUnlimited && nextElapsed >= timer.targetSeconds
                    if (finished) {
                        completeFocusSession(timer.copy(elapsedSeconds = timer.targetSeconds), completed = true)
                    } else {
                        _uiState.update { it.copy(now = now, focusTimer = timer.copy(elapsedSeconds = nextElapsed)) }
                    }
                } else {
                    _uiState.update { it.copy(now = now) }
                }

                delay(1000L)
            }
        }
    }

    private fun loadSessions() {
        scope.launch(Dispatchers.IO) {
            val all = dbHelper.getAllSessions()
            _uiState.update { it.copy(sessions = all) }
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { it.copy(screen = screen) }
    }

    fun toggleFullscreen() {
        _uiState.update { it.copy(isFullscreen = !it.isFullscreen) }
    }

    fun exitFullscreen() {
        _uiState.update { it.copy(isFullscreen = false) }
    }

    fun cycleQuote() {
        settingsRepo.update {
            it.copy(
                customQuote = "",
                quoteIndex = (it.quoteIndex + 1) % DailyQuotes.items.size
            )
        }
    }

    fun setCustomQuote(text: String) {
        settingsRepo.update { it.copy(customQuote = text.trim()) }
    }

    fun toggle24Hour() {
        settingsRepo.update { it.copy(is24Hour = !it.is24Hour) }
    }

    fun toggleSecondsCard() {
        settingsRepo.update { it.copy(showSecondsCard = !it.showSecondsCard) }
    }

    fun toggleDateAndQuote() {
        settingsRepo.update { it.copy(showDateAndQuote = !it.showDateAndQuote) }
    }

    fun toggleBurnInProtection() {
        val next = !_uiState.value.settings.burnInProtection
        settingsRepo.update { it.copy(burnInProtection = next) }
        if (!next) {
            _uiState.update { it.copy(burnInOffsetX = 0f, burnInOffsetY = 0f) }
        }
        showToast(if (next) "防烧屏保护已开启" else "防烧屏保护已关闭")
    }

    fun toggleHourlyChime() {
        val next = !_uiState.value.settings.hourlyChime
        settingsRepo.update { it.copy(hourlyChime = next) }
        if (next && !_uiState.value.settings.soundMuted) {
            soundEngine.playHourlyChime()
        }
        showToast(if (next) "整点报时已开启" else "整点报时已关闭")
    }

    fun toggleMute() {
        val next = !_uiState.value.settings.soundMuted
        settingsRepo.update { it.copy(soundMuted = next) }
        showToast(if (next) "已静音所有音效" else "已恢复声音")
    }

    fun toggleFlipSound() {
        val next = !_uiState.value.settings.flipSoundEnabled
        settingsRepo.update { it.copy(flipSoundEnabled = next) }
        if (next && !_uiState.value.settings.soundMuted) {
            soundEngine.playFlipClick(_uiState.value.settings.flipSoundStyle)
        }
    }

    fun selectFlipSoundStyle(style: FlipSoundStyle) {
        settingsRepo.update { it.copy(flipSoundStyle = style, flipSoundEnabled = true) }
        soundEngine.playFlipClick(style, ignoreMute = true)
    }

    fun toggleKeepScreenOn() {
        settingsRepo.update { it.copy(keepScreenOn = !it.keepScreenOn) }
    }

    fun selectTheme(themeId: String) {
        settingsRepo.update { it.copy(themeId = themeId) }
    }

    fun selectSoundScene(scene: SoundScene) {
        val current = _uiState.value.settings.activeSoundScene
        val next = if (current == scene) SoundScene.NONE else scene
        settingsRepo.update { it.copy(activeSoundScene = next, soundMuted = false) }
    }

    fun setSoundVolume(volume: Float) {
        settingsRepo.update { it.copy(soundVolume = volume.coerceIn(0f, 1f)) }
    }

    fun setFocusDurationMinutes(minutes: Int) {
        settingsRepo.update {
            it.copy(
                focusDurationMinutes = minutes.coerceIn(1, 240),
                focusUnlimited = false
            )
        }
    }

    fun setFocusUnlimited(unlimited: Boolean) {
        settingsRepo.update { it.copy(focusUnlimited = unlimited) }
    }

    fun setFocusMode(mode: FocusMode) {
        settingsRepo.update { it.copy(focusMode = mode) }
    }

    fun setFocusTag(tag: String) {
        settingsRepo.update { it.copy(focusTag = tag) }
    }

    fun selectFocusFlipStyle(style: FlipStylePreset) {
        settingsRepo.update { it.copy(focusFlipStyle = style) }
    }

    fun selectFlipAnimationStyle(animStyle: FlipAnimationStyle) {
        settingsRepo.update { it.copy(flipAnimationStyle = animStyle) }
    }

    fun selectFocusBgPreset(preset: FocusBackgroundPreset) {
        settingsRepo.update { it.copy(focusBgPresetId = preset.id, customFocusBgPath = "") }
    }

    fun setCustomFocusBackgroundFromUri(uri: Uri) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val destFile = File(appContext.filesDir, "focus_bg_${System.currentTimeMillis()}.jpg")
                // Clean previous custom background files
                appContext.filesDir.listFiles { f -> f.name.startsWith("focus_bg_") }?.forEach { it.delete() }

                // Decode with safe downsampling so high-res phone photos never OOM
                val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                appContext.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, boundsOpts)
                }
                val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
                var sample = 1
                while (maxDim / sample > 1920) sample *= 2

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
                val bmp = appContext.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOpts)
                } ?: error("无法读取所选图片")

                FileOutputStream(destFile).use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                bmp.recycle()

                settingsRepo.update { it.copy(customFocusBgPath = destFile.absolutePath) }
                showToast("已更换自定义专注背景")
            }.onFailure {
                showToast("图片加载失败，请重试")
            }
        }
    }

    fun startFocus() {
        val s = _uiState.value.settings
        val timer = FocusTimerState(
            isActive = true,
            isPaused = false,
            isUnlimited = s.focusUnlimited,
            mode = s.focusMode,
            tag = s.focusTag,
            targetSeconds = s.focusDurationMinutes * 60,
            elapsedSeconds = 0,
            startTimeMillis = System.currentTimeMillis()
        )
        _uiState.update { it.copy(focusTimer = timer, screen = AppScreen.FOCUS_RUNNING) }
        if (s.flipSoundEnabled && !s.soundMuted) {
            soundEngine.playFlipClick(s.flipSoundStyle)
        }
    }

    fun toggleFocusPause() {
        _uiState.update { state ->
            if (!state.focusTimer.isActive) state
            else state.copy(focusTimer = state.focusTimer.copy(isPaused = !state.focusTimer.isPaused))
        }
    }

    fun stopFocusEarly() {
        val timer = _uiState.value.focusTimer
        if (!timer.isActive) return
        completeFocusSession(timer, completed = timer.isUnlimited)
    }

    private fun completeFocusSession(timer: FocusTimerState, completed: Boolean) {
        _uiState.update {
            it.copy(
                focusTimer = FocusTimerState(),
                screen = if (it.screen == AppScreen.FOCUS_RUNNING) AppScreen.CLOCK else it.screen
            )
        }
        if (completed) {
            vibrateFocusComplete()
            if (!_uiState.value.settings.soundMuted) {
                soundEngine.playHourlyChime()
            }
        }
        if (timer.elapsedSeconds >= 10) {
            val endTime = System.currentTimeMillis()
            val session = FocusSession(
                mode = timer.mode,
                tag = timer.tag,
                startTimeMillis = timer.startTimeMillis.takeIf { it > 0 } ?: (endTime - timer.elapsedSeconds * 1000L),
                endTimeMillis = endTime,
                durationSeconds = timer.elapsedSeconds,
                completed = completed
            )
            scope.launch(Dispatchers.IO) {
                dbHelper.insertSession(session)
                val updated = dbHelper.getAllSessions()
                _uiState.update { it.copy(sessions = updated) }
            }
            val mins = (timer.elapsedSeconds / 60).coerceAtLeast(1)
            showToast(if (completed) "专注完成！已记录 ${mins} 分钟" else "已结束并保存 ${mins} 分钟专注记录")
        } else {
            showToast("专注不足 10 秒，未计入记录")
        }
    }

    fun seedSampleFocusData() {
        scope.launch(Dispatchers.IO) {
            dbHelper.seedSampleSessions()
            val all = dbHelper.getAllSessions()
            _uiState.update { it.copy(sessions = all) }
            showToast("已生成示例专注统计数据")
        }
    }

    fun clearFocusData() {
        scope.launch(Dispatchers.IO) {
            dbHelper.clearAllSessions()
            _uiState.update { it.copy(sessions = emptyList()) }
            showToast("已清空所有专注记录")
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
        scope.launch {
            delay(2200L)
            _uiState.update { state ->
                if (state.toastMessage == message) state.copy(toastMessage = null) else state
            }
        }
    }

    private fun vibrateFocusComplete() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            vibrator?.vibrate(
                VibrationEffect.createWaveform(longArrayOf(0, 140, 90, 220), -1)
            )
        }
    }

    fun release() {
        soundEngine.release()
        scope.cancel()
    }
}
