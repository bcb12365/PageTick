package com.example.pagetick10.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockSettings
import com.example.pagetick10.model.ClockTheme
import com.example.pagetick10.model.ClockThemes
import com.example.pagetick10.model.DailyQuotes
import com.example.pagetick10.model.FlipSoundStyle
import com.example.pagetick10.model.SoundScene
import com.example.pagetick10.ui.components.BackArrowIcon

@Composable
fun ThemePickerScreen(
    selectedThemeId: String,
    onSelectTheme: (String) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE80A0A0E))
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenTopBar(title = "表盘与壁纸", onBack = onBack, actionLabel = "完成", onAction = onDone)
        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ClockThemes.all.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { theme ->
                        ThemePreviewCard(
                            theme = theme,
                            selected = theme.id == selectedThemeId,
                            onClick = { onSelectTheme(theme.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ThemePreviewCard(
    theme: ClockTheme,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(theme.background)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.14f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniFlipChip("09", theme)
            MiniFlipChip("39", theme)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = theme.name,
                color = theme.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            if (selected) {
                Text(
                    text = "使用中",
                    color = Color(0xFFA78BFA),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun MiniFlipChip(value: String, theme: ClockTheme) {
    Box(
        modifier = Modifier
            .size(width = 52.dp, height = 58.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(theme.cardTop),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = theme.digitColor,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(theme.seamColor)
        )
    }
}

@Composable
fun SoundSceneScreen(
    settings: ClockSettings,
    onSelectScene: (SoundScene) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onToggleFlipSound: () -> Unit,
    onSelectFlipSoundStyle: (FlipSoundStyle) -> Unit,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB0A0A0E))
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenTopBar(title = "声音与音效", onBack = onBack, actionLabel = "完成", onAction = onDone)
        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Section 1: Flip Sound Presets (4 auditionable styles)
            SectionTitle("翻页音效（点击即刻试听并切换）")
            SettingsToggleRow(
                title = "开启翻页音效",
                subtitle = "每分钟翻页或开始专注时播放提示声",
                checked = settings.flipSoundEnabled,
                onCheckedChange = { onToggleFlipSound() }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlipSoundStyle.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { style ->
                            val selected = settings.flipSoundEnabled && settings.flipSoundStyle == style
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (selected) Color(0x388B5CF6) else Color(0xFF161619)
                                    )
                                    .border(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectFlipSoundStyle(style) }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = style.displayName,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (selected) "已选" else "试听",
                                        color = if (selected) Color(0xFFC4B5FD) else Color.White.copy(alpha = 0.45f),
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = style.description,
                                    color = Color.White.copy(alpha = 0.52f),
                                    fontSize = 11.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            SectionTitle("自然白噪音场景（完全离线合成）")

            SoundScene.playable.forEach { scene ->
                val active = settings.activeSoundScene == scene && !settings.soundMuted
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (active) Color(0x388B5CF6) else Color.White.copy(alpha = 0.06f)
                        )
                        .border(
                            1.dp,
                            if (active) Color(0x99A78BFA) else Color.White.copy(alpha = 0.09f),
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectScene(scene) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = scene.emoji, fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = scene.displayName,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = scene.description,
                                color = Color.White.copy(alpha = 0.55f),
                                fontSize = 12.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) Color(0xFF8B5CF6) else Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (active) "播放中" else "开启",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Volume Slider Footer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.06f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("环境白噪音音量", color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp)
                Text("${(settings.soundVolume * 100).toInt()}%", color = Color(0xFFA78BFA), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = settings.soundVolume,
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFA78BFA),
                    activeTrackColor = Color(0xFF8B5CF6),
                    inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                )
            )
        }
    }
}

@Composable
fun SettingsScreen(
    settings: ClockSettings,
    sessionCount: Int,
    onToggle24Hour: () -> Unit,
    onToggleSeconds: () -> Unit,
    onToggleDateQuote: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleFlipSound: () -> Unit,
    onToggleBurnIn: () -> Unit,
    onToggleChime: () -> Unit,
    onSetCustomQuote: (String) -> Unit,
    onSelectFocusTag: (String) -> Unit,
    onSeedSampleData: () -> Unit,
    onClearData: () -> Unit,
    onBack: () -> Unit
) {
    var quoteDraft by remember(settings.customQuote) { mutableStateOf(settings.customQuote) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0B0D))
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        SubScreenTopBar(title = "设置", onBack = onBack)
        Spacer(modifier = Modifier.height(14.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SectionTitle("时钟显示")
            SettingsToggleRow("24 小时制", "关闭时显示 12 小时制与 AM/PM 标识", settings.is24Hour) { onToggle24Hour() }
            SettingsToggleRow("显示独立秒数翻页卡", "竖屏或横屏时展示大号秒数卡片", settings.showSecondsCard) { onToggleSeconds() }
            SettingsToggleRow("显示日期与每日一言", "主界面左上角显示农历/星期与语录", settings.showDateAndQuote) { onToggleDateQuote() }
            SettingsToggleRow("保持屏幕常亮", "桌面摆件或专注计时期间不自动息屏", settings.keepScreenOn) { onToggleKeepScreenOn() }
            SettingsToggleRow("OLED 防烧屏保护", "每分钟缓慢微移时钟位置保护屏幕", settings.burnInProtection) { onToggleBurnIn() }

            Spacer(modifier = Modifier.height(6.dp))
            SectionTitle("声音与提醒")
            SettingsToggleRow("机械翻页音效", "翻页时触发真实机械咔哒声", settings.flipSoundEnabled) { onToggleFlipSound() }
            SettingsToggleRow("整点报时", "每个整点播放轻柔双音钟声", settings.hourlyChime) { onToggleChime() }

            Spacer(modifier = Modifier.height(6.dp))
            SectionTitle("自定义每日一言")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF161619))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = quoteDraft,
                    onValueChange = { quoteDraft = it },
                    placeholder = { Text("留空则使用内置励志语录", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF8B5CF6),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF8B5CF6))
                            .clickable { onSetCustomQuote(quoteDraft) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("保存一言", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable {
                                quoteDraft = ""
                                onSetCustomQuote("")
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("恢复随机语录", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            SectionTitle("专注默认标签")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DailyQuotes.focusTags.forEach { tag ->
                    val selected = settings.focusTag == tag
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (selected) Color(0xFF8B5CF6) else Color(0xFF1A1A1F))
                            .border(
                                1.dp,
                                if (selected) Color(0xFFC4B5FD) else Color.White.copy(alpha = 0.10f),
                                CircleShape
                            )
                            .clickable { onSelectFocusTag(tag) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(tag, color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            SectionTitle("专注统计数据（当前共 $sessionCount 条记录）")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1A2922))
                        .border(1.dp, Color(0x5534D399), RoundedCornerShape(14.dp))
                        .clickable(onClick = onSeedSampleData)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("写入示例统计数据", color = Color(0xFF6EE7B7), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF291A1C))
                        .border(1.dp, Color(0x55F87171), RoundedCornerShape(14.dp))
                        .clickable(onClick = onClearData)
                        .padding(vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("清空记录", color = Color(0xFFFCA5A5), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun SubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.08f))
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            BackArrowIcon(color = Color.White, size = 20.dp)
        }
        Text(
            text = title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                color = Color(0xFFA78BFA),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        } else {
            Spacer(modifier = Modifier.width(38.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.55f),
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF161619))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, color = Color.White.copy(alpha = 0.48f), fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF8B5CF6),
                uncheckedThumbColor = Color(0xFFA1A1AA),
                uncheckedTrackColor = Color(0xFF27272A)
            )
        )
    }
}
