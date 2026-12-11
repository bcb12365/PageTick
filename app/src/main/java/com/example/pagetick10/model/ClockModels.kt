package com.example.pagetick10.model

import androidx.compose.ui.graphics.Color

enum class FocusMode(
    val displayName: String,
    val shortLabel: String,
    val tabLabel: String,
    val subtitle: String,
    val usesFlipTimer: Boolean = false
) {
    NORMAL("普通模式", "普通", "专注模式", "适用于简单日常任务，极简圆环沉浸计时", usesFlipTimer = false),
    POMODORO("翻页模式", "翻页", "翻页模式", "沉浸式极简翻页计时，提升专注力", usesFlipTimer = true),
    SCHOLAR("学霸模式", "学霸", "学霸", "深度专注冲刺，自动归入高能学习记录", usesFlipTimer = false)
}

enum class FlipAnimationStyle(val id: String, val displayName: String, val description: String) {
    MECHANICAL_3D("3d", "拟物 3D 机械翻折", "经典实体上下半页立体翻落"),
    SMOOTH_FADE("smooth", "极简平滑切换", "轻盈克制的微距渐变过渡");

    companion object {
        fun fromId(id: String?): FlipAnimationStyle = entries.find { it.id == id } ?: MECHANICAL_3D
    }
}

enum class FlipStylePreset(
    val id: String,
    val displayName: String,
    val screenBg: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val seamColor: Color,
    val digitColor: Color,
    val accentText: Color,
    val isLight: Boolean = false
) {
    CLASSIC_BLACK(
        id = "classic",
        displayName = "经典极简黑",
        screenBg = Color(0xFF000000),
        cardTop = Color(0xFF161618),
        cardBottom = Color(0xFF111113),
        seamColor = Color(0xFF000000),
        digitColor = Color(0xFFD2D3D8),
        accentText = Color(0xFFE5E7EB)
    ),
    WARM_PAPER(
        id = "paper",
        displayName = "纸感象牙白",
        screenBg = Color(0xFFEAE5DC),
        cardTop = Color(0xFFF7F4EE),
        cardBottom = Color(0xFFEEEAE1),
        seamColor = Color(0xFFD5CEC1),
        digitColor = Color(0xFF23201C),
        accentText = Color(0xFF23201C),
        isLight = true
    ),
    FROSTED_GLASS(
        id = "glass",
        displayName = "透明磨砂玻璃",
        screenBg = Color(0xFF1A202C),
        cardTop = Color(0x38FFFFFF),
        cardBottom = Color(0x24FFFFFF),
        seamColor = Color(0x550F172A),
        digitColor = Color(0xFFF8FAFC),
        accentText = Color(0xFFF8FAFC)
    ),
    RETRO_AMBER(
        id = "amber",
        displayName = "复古琥珀金",
        screenBg = Color(0xFF0C0805),
        cardTop = Color(0xFF1F160F),
        cardBottom = Color(0xFF17100B),
        seamColor = Color(0xFF0A0704),
        digitColor = Color(0xFFFCD34D),
        accentText = Color(0xFFFEF3C7)
    ),
    NEON_VIOLET(
        id = "violet",
        displayName = "霓虹暗紫",
        screenBg = Color(0xFF090612),
        cardTop = Color(0xFF1D1533),
        cardBottom = Color(0xFF150F26),
        seamColor = Color(0xFF090612),
        digitColor = Color(0xFFE9D5FF),
        accentText = Color(0xFFF5D0FE)
    );

    fun toClockTheme(): ClockTheme = ClockTheme(
        id = id,
        name = displayName,
        background = screenBg,
        glowTop = Color.Transparent,
        glowBottom = Color.Transparent,
        cardTop = cardTop,
        cardBottom = cardBottom,
        seamColor = seamColor,
        digitColor = digitColor,
        textPrimary = accentText,
        textSecondary = accentText.copy(alpha = 0.55f),
        accentColor = Color(0xFF8B5CF6),
        isLight = isLight
    )

    companion object {
        fun fromId(id: String?): FlipStylePreset = entries.find { it.id == id } ?: CLASSIC_BLACK
    }
}

enum class FlipSoundStyle(
    val id: String,
    val displayName: String,
    val description: String
) {
    CRISP_TICK("tick", "精密表冠微动", "10ms 极短高频阻尼机械咔哒"),
    PAPER("paper", "纸页轻翻", "柔和纸张轻刷与轻柔落位声"),
    MECHANICAL("mechanical", "复古机械翻牌", "干脆利落的两段实体翻片声"),
    WOOD("wood", "温润木质轻嗒", "低频短共振木敲，适合深夜专注");

    companion object {
        fun fromId(id: String?): FlipSoundStyle = entries.find { it.id == id } ?: CRISP_TICK
    }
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

enum class FocusBackgroundPreset(
    val id: String,
    val displayName: String,
    val colors: List<Color>
) {
    MORANDI_MIST("mist", "晨雾莫兰迪", listOf(Color(0xFF6B7890), Color(0xFF838BA2), Color(0xFF9996A8))),
    FOREST_DUSK("forest", "静谧松林", listOf(Color(0xFF3E565B), Color(0xFF5A7578), Color(0xFF798E8A))),
    SUNSET_LAKE("sunset", "暮色江舟", listOf(Color(0xFF6B5E78), Color(0xFF8F7B8E), Color(0xFFB39492))),
    DEEP_OCEAN("ocean", "深海静蓝", listOf(Color(0xFF1D3557), Color(0xFF2E5278), Color(0xFF457B9D))),
    MIDNIGHT_INK("ink", "极夜墨黑", listOf(Color(0xFF12151C), Color(0xFF1E2330), Color(0xFF161A22))),
    WARM_AMBER("amber", "暖日余晖", listOf(Color(0xFF5C4033), Color(0xFF8C5E44), Color(0xFFB5805B)));

    companion object {
        fun fromId(id: String?): FocusBackgroundPreset = entries.find { it.id == id } ?: MORANDI_MIST
    }
}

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
    val flipSoundStyle: FlipSoundStyle = FlipSoundStyle.CRISP_TICK,
    val activeSoundScene: SoundScene = SoundScene.NONE,
    val soundVolume: Float = 0.65f,
    val keepScreenOn: Boolean = true,
    val focusDurationMinutes: Int = 25,
    val focusUnlimited: Boolean = false,
    val focusMode: FocusMode = FocusMode.POMODORO,
    val focusTag: String = "默认",
    val focusFlipStyle: FlipStylePreset = FlipStylePreset.CLASSIC_BLACK,
    val flipAnimationStyle: FlipAnimationStyle = FlipAnimationStyle.MECHANICAL_3D,
    val focusBgPresetId: String = FocusBackgroundPreset.MORANDI_MIST.id,
    val customFocusBgPath: String = ""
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
