package com.example.pagetick10.model

import androidx.compose.ui.graphics.Color

enum class FocusMode(val displayName: String, val shortLabel: String, val isCountUp: Boolean = false) {
    POMODORO("番茄模式", "番茄"),
    SCHOLAR("学霸模式", "学霸"),
    NORMAL("普通模式", "普通", isCountUp = true)
}

enum class SoundScene(
    val id: String,
    val displayName: String,
    val description: String,
    val emoji: String
) {
    NONE("none", "已关闭", "无环境音", "🔇"),
    RAIN("rain", "窗外细雨", "轻柔粉红噪声 · 助眠专注", "🌧️"),
    FIREPLACE("fireplace", "冬夜壁炉", "温暖木柴微响", "🔥"),
    OCEAN("ocean", "午后海浪", "低频潮汐节律", "🌊"),
    WIND("wind", "林间微风", "松林沙沙风声", "🍃"),
    CAFE("cafe", "静谧自习", "温和环境底噪", "☕");

    companion object {
        fun fromId(id: String?): SoundScene = entries.find { it.id == id } ?: NONE
        val playable: List<SoundScene> = entries.filter { it != NONE }
    }
}

data class ClockTheme(
    val id: String,
    val name: String,
    val background: Color,
    val glowTop: Color,
    val glowBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val seamColor: Color,
    val digitColor: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentColor: Color,
    val isLight: Boolean = false
)

object ClockThemes {
    val OLED_BLACK = ClockTheme(
        id = "oled",
        name = "极简纯黑 OLED",
        background = Color(0xFF000000),
        glowTop = Color.Transparent,
        glowBottom = Color.Transparent,
        cardTop = Color(0xFF17171A),
        cardBottom = Color(0xFF121214),
        seamColor = Color(0xFF000000),
        digitColor = Color(0xFFD4D4D8),
        textPrimary = Color(0xFFE5E7EB),
        textSecondary = Color(0x88E5E7EB),
        accentColor = Color(0xFF8B5CF6)
    )

    val WARM_PAPER = ClockTheme(
        id = "paper",
        name = "暖杏纸感",
        background = Color(0xFFEAE5DC),
        glowTop = Color.Transparent,
        glowBottom = Color.Transparent,
        cardTop = Color(0xFFF7F4EE),
        cardBottom = Color(0xFFEFECE4),
        seamColor = Color(0xFFD6CFC2),
        digitColor = Color(0xFF26231F),
        textPrimary = Color(0xFF26231F),
        textSecondary = Color(0x8C26231F),
        accentColor = Color(0xFFD97706),
        isLight = true
    )

    val MIDNIGHT_AURORA = ClockTheme(
        id = "aurora",
        name = "深夜极光",
        background = Color(0xFF060A14),
        glowTop = Color(0x2E38BDF8),
        glowBottom = Color(0x388B5CF6),
        cardTop = Color(0xFF111A2E),
        cardBottom = Color(0xFF0D1526),
        seamColor = Color(0xFF060A14),
        digitColor = Color(0xFFE0F2FE),
        textPrimary = Color(0xFFE0F2FE),
        textSecondary = Color(0x8CBAE6FD),
        accentColor = Color(0xFF38BDF8)
    )

    val RETRO_AMBER = ClockTheme(
        id = "amber",
        name = "复古琥珀",
        background = Color(0xFF0E0A07),
        glowTop = Color(0x22F59E0B),
        glowBottom = Color(0x18B45309),
        cardTop = Color(0xFF1E1610),
        cardBottom = Color(0xFF18110C),
        seamColor = Color(0xFF0B0805),
        digitColor = Color(0xFFFCD34D),
        textPrimary = Color(0xFFFEF3C7),
        textSecondary = Color(0x88FDE68A),
        accentColor = Color(0xFFF59E0B)
    )

    val FOREST_JADE = ClockTheme(
        id = "forest",
        name = "森系墨绿",
        background = Color(0xFF06110D),
        glowTop = Color(0x2610B981),
        glowBottom = Color(0x1E047857),
        cardTop = Color(0xFF0F221B),
        cardBottom = Color(0xFF0C1B15),
        seamColor = Color(0xFF050E0A),
        digitColor = Color(0xFFA7F3D0),
        textPrimary = Color(0xFFD1FAE5),
        textSecondary = Color(0x88A7F3D0),
        accentColor = Color(0xFF34D399)
    )

    val CYBER_GLOW = ClockTheme(
        id = "cyber",
        name = "赛博微光",
        background = Color(0xFF090612),
        glowTop = Color(0x2EEC4899),
        glowBottom = Color(0x366366F1),
        cardTop = Color(0xFF1A132B),
        cardBottom = Color(0xFF140E23),
        seamColor = Color(0xFF090612),
        digitColor = Color(0xFFF5D0FE),
        textPrimary = Color(0xFFFAE8FF),
        textSecondary = Color(0x8CF5D0FE),
        accentColor = Color(0xFFE879F9)
    )

    val all: List<ClockTheme> = listOf(
        OLED_BLACK, WARM_PAPER, MIDNIGHT_AURORA, RETRO_AMBER, FOREST_JADE, CYBER_GLOW
    )

    fun byId(id: String): ClockTheme = all.find { it.id == id } ?: OLED_BLACK
}

data class FocusSession(
    val id: Long = 0L,
    val mode: FocusMode,
    val tag: String,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val durationSeconds: Int,
    val completed: Boolean
)

data class ClockSettings(
    val is24Hour: Boolean = false,
    val showSecondsCard: Boolean = false,
    val showDateAndQuote: Boolean = true,
    val customQuote: String = "",
    val quoteIndex: Int = 0,
    val themeId: String = ClockThemes.OLED_BLACK.id,
    val burnInProtection: Boolean = true,
    val hourlyChime: Boolean = false,
    val soundMuted: Boolean = false,
    val flipSoundEnabled: Boolean = true,
    val activeSoundScene: SoundScene = SoundScene.NONE,
    val soundVolume: Float = 0.65f,
    val keepScreenOn: Boolean = true,
    val focusDurationMinutes: Int = 25,
    val focusMode: FocusMode = FocusMode.POMODORO,
    val focusTag: String = "默认"
)

object DailyQuotes {
    val items = listOf(
        "一个今天抵得上两个昨天",
        "保持热爱，奔赴下一场山海",
        "慢慢来，一切都会如期而至",
        "专注当下这一分钟，已是极好",
        "流水不争先，争的是滔滔不绝",
        "把每一件简单的事做好就是不简单",
        "心之所向，素履以往",
        "星光不问赶路人，时光不负有心人"
    )

    val focusTags = listOf("默认", "编程学习", "深度阅读", "考研刷题", "工作项目", "写作思考")
}
