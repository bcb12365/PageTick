package com.example.pagetick10.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.SoundScene
import com.example.pagetick10.ui.components.BurnInIcon
import com.example.pagetick10.ui.components.MountainWallpaperIllustration
import com.example.pagetick10.ui.components.MusicNoteIcon
import com.example.pagetick10.ui.components.SettingsGearIcon
import com.example.pagetick10.ui.components.TrophyIcon
import com.example.pagetick10.ui.components.VolumeIcon
import com.example.pagetick10.viewmodel.PageTickUiState

@Composable
fun MenuOverlay(
    uiState: PageTickUiState,
    onDismiss: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectFocusMode: (FocusMode) -> Unit,
    onAdjustFocusMinutes: (Int) -> Unit,
    onStartFocus: () -> Unit,
    onOpenSoundScenes: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleHourlyChime: () -> Unit,
    onToggleBurnIn: () -> Unit,
    onToggle24Hour: () -> Unit,
    onOpenStats: () -> Unit,
    onShowPhase2Toast: (String) -> Unit
) {
    val settings = uiState.settings
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBA08080D))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "功能菜单",
                    color = Color.White,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MenuTopIconButton(onClick = onToggleMute) {
                        VolumeIcon(muted = settings.soundMuted, color = Color.White, size = 20.dp)
                    }
                    MenuTopIconButton(onClick = onOpenSettings) {
                        SettingsGearIcon(color = Color.White, size = 20.dp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // BENTO GRID ROW 1: Focus Tall Card + Right 3 Compact Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Tall Card: Focus Mode + Minute Wheel
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0x948B5CF6),
                                    Color(0x7A4C3F80),
                                    Color(0xA62D2A4C)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "专注模式",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                FocusMode.entries.forEach { mode ->
                                    val selected = settings.focusMode == mode
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                if (selected) Color.White.copy(alpha = 0.28f)
                                                else Color.White.copy(alpha = 0.10f)
                                            )
                                            .clickable { onSelectFocusMode(mode) }
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = mode.shortLabel,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                        )
                                    }
                                }
                            }
                        }

                        // Minute Wheel Selector
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            val mins = settings.focusDurationMinutes
                            Text(
                                text = if (settings.focusMode.isCountUp) "正计时" else "${(mins - 1).coerceAtLeast(5)}min",
                                color = Color.White.copy(alpha = 0.38f),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clickable(enabled = !settings.focusMode.isCountUp) {
                                        onAdjustFocusMinutes(mins - 1)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                            )

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (!settings.focusMode.isCountUp) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .clickable { onAdjustFocusMinutes(mins - 5) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("−", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = if (settings.focusMode.isCountUp) "自由计时" else "${mins}min",
                                    color = Color.White,
                                    fontSize = if (settings.focusMode.isCountUp) 20.sp else 24.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                if (!settings.focusMode.isCountUp) {
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .clickable { onAdjustFocusMinutes(mins + 5) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("+", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Text(
                                text = if (settings.focusMode.isCountUp) "不限时长" else "${(mins + 1).coerceAtMost(120)}min",
                                color = Color.White.copy(alpha = 0.38f),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clickable(enabled = !settings.focusMode.isCountUp) {
                                        onAdjustFocusMinutes(mins + 1)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                            )
                        }

                        // Start Focus Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                                .clickable(onClick = onStartFocus)
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.focusTimer.isActive) "重新开始专注" else "开始专注",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Right Column: 3 Compact Glass Cards
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    CompactBentoCard(
                        title = "小组件",
                        subtitle = "阶段二原生扩展",
                        emoji = "🧩",
                        gradient = listOf(Color(0xB3402E62), Color(0x886641A8)),
                        iconTintBg = Color(0x55A855F7),
                        onClick = { onShowPhase2Toast("桌面小组件将在第二阶段通过 Glance 接入") }
                    )

                    CompactBentoCard(
                        title = "悬浮时钟",
                        subtitle = "阶段二原生扩展",
                        emoji = "🪟",
                        gradient = listOf(Color(0xB319444E), Color(0x88146068)),
                        iconTintBg = Color(0x4D2DD4BF),
                        onClick = { onShowPhase2Toast("悬浮时钟将在第二阶段接入系统悬浮窗") }
                    )

                    CompactBentoCard(
                        title = "声音场景",
                        subtitle = if (settings.activeSoundScene == SoundScene.NONE) "开启白噪音吧"
                        else "${settings.activeSoundScene.displayName} · 播放中",
                        emoji = if (settings.activeSoundScene == SoundScene.NONE) "🎵" else settings.activeSoundScene.emoji,
                        gradient = listOf(Color(0xB3482C32), Color(0x887C3E38)),
                        iconTintBg = Color(0x4DFB923C),
                        onClick = onOpenSoundScenes
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BENTO GRID ROW 2: Landscape Mode & Themes/Wallpapers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Landscape Mode Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(174.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xA6423A40), Color(0x8A563E30))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .clickable {
                            onToggleOrientation()
                            onDismiss()
                        }
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "横屏模式",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        // Mini retro orange clock illustration
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(9.dp)
                                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                    .background(Color(0xFFEA580C))
                            )
                            Box(
                                modifier = Modifier
                                    .padding(top = 7.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFFFB923C), Color(0xFFFDBA74))
                                        )
                                    )
                                    .padding(horizontal = 20.dp, vertical = 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "07:29",
                                    color = Color.White,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }
                    }
                }

                // Themes & Wallpapers Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(174.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xB32C3A5C), Color(0x94264654))
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                        .clickable(onClick = onOpenThemes)
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "表盘与壁纸",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        MountainWallpaperIllustration(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .size(width = 86.dp, height = 66.dp)
                                .padding(bottom = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // BOTTOM 4 CIRCULAR FEATURE BUTTONS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MenuCircleAction(
                    label = "整点报时",
                    active = settings.hourlyChime,
                    activeColor = Color(0x8834D399),
                    onClick = onToggleHourlyChime
                ) {
                    MusicNoteIcon(color = Color.White, size = 22.dp)
                }

                MenuCircleAction(
                    label = "防烧屏",
                    active = settings.burnInProtection,
                    activeColor = Color(0x888B5CF6),
                    onClick = onToggleBurnIn
                ) {
                    BurnInIcon(color = Color.White, size = 22.dp)
                }

                MenuCircleAction(
                    label = "时钟制式",
                    active = settings.is24Hour,
                    activeColor = Color(0x8838BDF8),
                    onClick = onToggle24Hour
                ) {
                    Text(
                        text = if (settings.is24Hour) "24H" else "12H",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                MenuCircleAction(
                    label = "专注记录",
                    active = false,
                    activeColor = Color(0x88F59E0B),
                    onClick = onOpenStats
                ) {
                    TrophyIcon(color = Color.White, size = 22.dp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun MenuTopIconButton(
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.12f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun CompactBentoCard(
    title: String,
    subtitle: String,
    emoji: String,
    gradient: List<Color>,
    iconTintBg: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.horizontalGradient(gradient))
            .border(1.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = Color.White.copy(alpha = 0.65f),
                fontSize = 11.sp,
                maxLines = 1
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTintBg),
            contentAlignment = Alignment.Center
        ) {
            Text(text = emoji, fontSize = 19.sp)
        }
    }
}

@Composable
private fun MenuCircleAction(
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(if (active) activeColor else Color.White.copy(alpha = 0.13f))
                .border(
                    1.dp,
                    if (active) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.08f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.78f),
            fontSize = 12.sp
        )
    }
}
