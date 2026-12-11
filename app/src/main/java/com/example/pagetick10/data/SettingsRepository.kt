package com.example.pagetick10.data

import android.content.Context
import com.example.pagetick10.model.ClockSettings
import com.example.pagetick10.model.ClockThemes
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
            activeSoundScene = SoundScene.fromId(prefs.getString("sound_scene", SoundScene.NONE.id)),
            soundVolume = prefs.getFloat("sound_volume", 0.65f),
            keepScreenOn = prefs.getBoolean("keep_screen_on", true),
            focusDurationMinutes = prefs.getInt("focus_duration", 25).coerceIn(5, 120),
            focusMode = focusMode,
            focusTag = prefs.getString("focus_tag", "默认") ?: "默认"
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
            .putString("sound_scene", updated.activeSoundScene.id)
            .putFloat("sound_volume", updated.soundVolume)
            .putBoolean("keep_screen_on", updated.keepScreenOn)
            .putInt("focus_duration", updated.focusDurationMinutes)
            .putString("focus_mode", updated.focusMode.name)
            .putString("focus_tag", updated.focusTag)
            .apply()
    }
}
