package com.example.pagetick10.data

import android.content.Context
import com.example.pagetick10.model.ClockSettings
import com.example.pagetick10.model.ClockThemes
import com.example.pagetick10.model.FlipAnimationStyle
import com.example.pagetick10.model.FlipSoundStyle
import com.example.pagetick10.model.FlipStylePreset
import com.example.pagetick10.model.FocusBackgroundPreset
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.SoundScene
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {

    private val prefs = context.getSharedPreferences("pagetick_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(load())
    val settings: StateFlow<ClockSettings> = _settings.asStateFlow()

    private fun load(): ClockSettings {
        val modeName = prefs.getString("focus_mode", FocusMode.POMODORO.name)
        val focusMode = runCatching { FocusMode.valueOf(modeName ?: "") }.getOrDefault(FocusMode.POMODORO)
        return ClockSettings(
            is24Hour = prefs.getBoolean("is_24h", false),
            showSecondsCard = prefs.getBoolean("show_seconds", false),
            showDateAndQuote = prefs.getBoolean("show_date_quote", true),
            customQuote = prefs.getString("custom_quote", "") ?: "",
            quoteIndex = prefs.getInt("quote_index", 0),
            themeId = prefs.getString("theme_id", ClockThemes.OLED_BLACK.id) ?: ClockThemes.OLED_BLACK.id,
            burnInProtection = prefs.getBoolean("burn_in", true),
            hourlyChime = prefs.getBoolean("hourly_chime", false),
            soundMuted = prefs.getBoolean("sound_muted", false),
            flipSoundEnabled = prefs.getBoolean("flip_sound", true),
            flipSoundStyle = FlipSoundStyle.fromId(prefs.getString("flip_sound_style", FlipSoundStyle.CRISP_TICK.id)),
            activeSoundScene = SoundScene.fromId(prefs.getString("sound_scene", SoundScene.NONE.id)),
            soundVolume = prefs.getFloat("sound_volume", 0.65f),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            focusDurationMinutes = prefs.getInt("focus_duration", 25).coerceIn(1, 240),
            focusUnlimited = prefs.getBoolean("focus_unlimited", false),
            focusMode = focusMode,
            focusTag = prefs.getString("focus_tag", "默认") ?: "默认",
            focusFlipStyle = FlipStylePreset.fromId(prefs.getString("focus_flip_style", FlipStylePreset.CLASSIC_BLACK.id)),
            flipAnimationStyle = FlipAnimationStyle.fromId(prefs.getString("flip_anim_style", FlipAnimationStyle.MECHANICAL_3D.id)),
            focusBgPresetId = prefs.getString("focus_bg_preset", FocusBackgroundPreset.MORANDI_MIST.id)
                ?: FocusBackgroundPreset.MORANDI_MIST.id,
            customFocusBgPath = prefs.getString("custom_focus_bg_path", "") ?: ""
        )
    }

    fun update(transform: (ClockSettings) -> ClockSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        prefs.edit()
            .putBoolean("is_24h", updated.is24Hour)
            .putBoolean("show_seconds", updated.showSecondsCard)
            .putBoolean("show_date_quote", updated.showDateAndQuote)
            .putString("custom_quote", updated.customQuote)
            .putInt("quote_index", updated.quoteIndex)
            .putString("theme_id", updated.themeId)
            .putBoolean("burn_in", updated.burnInProtection)
            .putBoolean("hourly_chime", updated.hourlyChime)
            .putBoolean("sound_muted", updated.soundMuted)
            .putBoolean("flip_sound", updated.flipSoundEnabled)
            .putString("flip_sound_style", updated.flipSoundStyle.id)
            .putString("sound_scene", updated.activeSoundScene.id)
            .putFloat("sound_volume", updated.soundVolume)
            .putBoolean("keep_screen_on", updated.keepScreenOn)
            .putInt("focus_duration", updated.focusDurationMinutes)
            .putBoolean("focus_unlimited", updated.focusUnlimited)
            .putString("focus_mode", updated.focusMode.name)
            .putString("focus_tag", updated.focusTag)
            .putString("focus_flip_style", updated.focusFlipStyle.id)
            .putString("flip_anim_style", updated.flipAnimationStyle.id)
            .putString("focus_bg_preset", updated.focusBgPresetId)
            .putString("custom_focus_bg_path", updated.customFocusBgPath)
            .apply()
    }
}
