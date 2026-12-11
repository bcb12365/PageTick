package com.example.pagetick10.ui.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockThemes
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.model.SoundScene
import com.example.pagetick10.ui.components.BurnInIcon
import com.example.pagetick10.ui.components.MountainWallpaperIllustration
import com.example.pagetick10.ui.components.MusicNoteIcon
import com.example.pagetick10.ui.components.SettingsGearIcon
import com.example.pagetick10.ui.components.TrophyIcon
import com.example.pagetick10.ui.components.VolumeIcon
import com.example.pagetick10.viewmodel.PageTickUiState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs

@Composable
fun MenuOverlay(
    uiState: PageTickUiState,
    onDismiss: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectFocusMode: (FocusMode) -> Unit,
    onAdjustFocusMinutes: (Int) -> Unit,
    onOpenFocusSetup: () -> Unit,
    onStartFocus: () -> Unit,
    onOpenSoundScenes: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenThemes: () -> Unit,
    onToggleHourlyChime: () -> Unit,
    onToggleBurnIn: () -> Unit,
    onToggle24Hour: () -> Unit,
    onCycleQuote: () -> Unit,
    onOpenStats: () -> Unit
) {
    val settings = uiState.settings
    val scrollState = rememberScrollState()
    val activeTheme = ClockThemes.byId(settings.themeId)

    // Compute today's focus summary for the Stats Bento card
    val (todayMinutes, todayCount) = remember(uiState.sessions) {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now()
        val todayList = uiState.sessions.filter {
            Instant.ofEpochMilli(it.startTimeMillis).atZone(zone).toLocalDate() == today
        }
        val mins = todayList.sumOf { it.durationSeconds } / 60
        mins to todayList.size
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBC08080D))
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

            Spacer(modifier = Modifier.height(20.dp))

            // LAYOUT OPTION 2: Full-Width Focus Banner Card + 2x2 Balanced Bento Grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // TOP FULL-WIDTH CARD: Focus Mode -> tap card to enter Focus Setup Screen!
                FocusBannerCard(
                    selectedMode = settings.focusMode,
                    selectedMinutes = settings.focusDurationMinutes,
                    isUnlimited = settings.focusUnlimited,
                    isFocusing = uiState.focusTimer.isActive,
                    onSelectMode = onSelectFocusMode,
                    onMinutesChanged = onAdjustFocusMinutes,
                    onOpenFocusSetup = onOpenFocusSetup,
                    onStartFocus = onStartFocus
                )

                // 2x2 BALANCED BENTO ROW 1: Sound & Flip Tone + Focus Records
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Sound & Flip Tone Card
                    BentoGridCard(
                        title = "声音与音效",
                        gradient = listOf(Color(0xBF562E38), Color(0x94864236)),
                        onClick = onOpenSoundScenes,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (settings.activeSoundScene == SoundScene.NONE) "🎵"
                                    else settings.activeSoundScene.emoji,
                                    fontSize = 22.sp
                                )
                                Text(
                                    text = if (settings.flipSoundEnabled) settings.flipSoundStyle.displayName else "翻页静音",
                                    color = Color(0xFFFFEDD5),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (settings.activeSoundScene == SoundScene.NONE) "白噪音 · 未开启"
                                else "白噪音 · ${settings.activeSoundScene.displayName}",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Focus Records Live Summary Card
                    BentoGridCard(
                        title = "专注记录",
                        gradient = listOf(Color(0xBF14483E), Color(0x9410604C)),
                        onClick = onOpenStats,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TrophyIcon(color = Color(0xFF6EE7B7), size = 18.dp)
                                Text(
                                    text = if (todayMinutes >= 60) {
                                        "${todayMinutes / 60}h ${todayMinutes % 60}m"
                                    } else {
                                        "${todayMinutes} min"
                                    },
                                    color = Color(0xFF6EE7B7),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = if (todayCount > 0) "今日已专注 · ${todayCount}次" else "今日尚未开始专注",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }
                }

                // 2x2 BALANCED BENTO ROW 2: Landscape Mode + Themes & Wallpapers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Landscape Mode Card (wide horizontal mini flip clock illustration)
                    BentoGridCard(
                        title = "横屏模式",
                        gradient = listOf(Color(0xB3423A40), Color(0x945C402E)),
                        onClick = {
                            onToggleOrientation()
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(contentAlignment = Alignment.TopCenter) {
                                Box(
                                    modifier = Modifier
                                        .width(34.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(Color(0xFFEA580C))
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(top = 5.dp)
                                        .width(96.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFFB923C), Color(0xFFFDBA74))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "07:29",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.sp,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Text(
                                text = "桌面摆件视图",
                                color = Color.White.copy(alpha = 0.62f),
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                    }

                    // Themes & Wallpapers Card
                    BentoGridCard(
                        title = "表盘与壁纸",
                        gradient = listOf(Color(0xBF2C3A5C), Color(0x94264654)),
                        onClick = onOpenThemes,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text(
                                text = activeTheme.name,
                                color = Color(0xFFBAE6FD),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            MountainWallpaperIllustration(
                                modifier = Modifier.size(width = 48.dp, height = 38.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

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
                    label = "换句一言",
                    active = false,
                    activeColor = Color(0x88F59E0B),
                    onClick = onCycleQuote
                ) {
                    Text(
                        text = "文",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FocusBannerCard(
    selectedMode: FocusMode,
    selectedMinutes: Int,
    isUnlimited: Boolean,
    isFocusing: Boolean,
    onSelectMode: (FocusMode) -> Unit,
    onMinutesChanged: (Int) -> Unit,
    onOpenFocusSetup: () -> Unit,
    onStartFocus: () -> Unit
) {
    val minuteChoices = remember { (5..120).toList() }
    val initialIndex = (selectedMinutes - 5).coerceIn(0, minuteChoices.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val centeredIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
            layoutInfo.visibleItemsInfo.minByOrNull { item ->
                abs((item.offset + item.size / 2) - viewportCenter)
            }?.index ?: initialIndex
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { centeredIndex }
            .distinctUntilChanged()
            .collect { idx ->
                val targetMin = minuteChoices.getOrNull(idx) ?: return@collect
                if (!isUnlimited && targetMin != selectedMinutes) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onMinutesChanged(targetMin)
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0x9E8B5CF6),
                        Color(0x8A564396),
                        Color(0xB32F2B52)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenFocusSetup)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header: Title + Setup Arrow + Mode Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "专注模式",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "设置 ›",
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 12.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FocusMode.entries.forEach { mode ->
                    val selected = selectedMode == mode
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) Color.White.copy(alpha = 0.28f)
                                else Color.White.copy(alpha = 0.10f)
                            )
                            .clickable { onSelectMode(mode) }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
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

        // Bottom Row: Smooth Snapping Horizontal Minute Picker + Start Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (isUnlimited) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "不限时正计时",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "点击卡片进入完整专注模式设置",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 11.sp
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .padding(end = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LazyRow(
                        state = listState,
                        flingBehavior = flingBehavior,
                        contentPadding = PaddingValues(horizontal = 54.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(minuteChoices.size) { idx ->
                            val min = minuteChoices[idx]
                            val isCenter = idx == centeredIndex
                            Box(
                                modifier = Modifier
                                    .width(if (isCenter) 74.dp else 44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        scope.launch { listState.animateScrollToItem(idx) }
                                    }
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isCenter) "${min}min" else "$min",
                                    color = if (isCenter) Color.White else Color.White.copy(alpha = 0.36f),
                                    fontSize = if (isCenter) 22.sp else 14.sp,
                                    fontWeight = if (isCenter) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.24f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onStartFocus)
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isFocusing) "重新开始" else "开始专注",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun BentoGridCard(
    title: String,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .height(142.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(gradient))
            .border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        content()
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
