package com.example.pagetick10.ui.focus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockSettings
import com.example.pagetick10.model.DailyQuotes
import com.example.pagetick10.model.FlipAnimationStyle
import com.example.pagetick10.model.FlipStylePreset
import com.example.pagetick10.model.FocusMode
import com.example.pagetick10.ui.components.BackArrowIcon
import com.example.pagetick10.ui.components.FlipCard

@Composable
fun FocusSetupScreen(
    settings: ClockSettings,
    onBack: () -> Unit,
    onSelectMode: (FocusMode) -> Unit,
    onSetDuration: (Int) -> Unit,
    onSetUnlimited: (Boolean) -> Unit,
    onSelectTag: (String) -> Unit,
    onSelectFlipStyle: (FlipStylePreset) -> Unit,
    onSelectFlipAnim: (FlipAnimationStyle) -> Unit,
    onStartFocus: () -> Unit
) {
    var showFlipStyleModal by remember { mutableStateOf(false) }
    var showCustomDurationModal by remember { mutableStateOf(false) }
    var showTagModal by remember { mutableStateOf(false) }

    val isFlipMode = settings.focusMode == FocusMode.POMODORO

    val bgGradient = if (isFlipMode) {
        Brush.linearGradient(
            listOf(Color(0xFF7B7F9A), Color(0xFF9790A7), Color(0xFFAFA1AA))
        )
    } else {
        Brush.linearGradient(
            listOf(Color(0xFF6B7890), Color(0xFF818AA1), Color(0xFF9395A6))
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP NAVIGATION & MODE TABS
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        BackArrowIcon(color = Color.White, size = 21.dp)
                    }

                    FocusMode.entries.forEach { mode ->
                        val selected = settings.focusMode == mode
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) Color.White.copy(alpha = 0.24f) else Color.Transparent
                                )
                                .clickable { onSelectMode(mode) }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = mode.tabLabel,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.72f),
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = if (settings.focusMode == FocusMode.NORMAL) "普通专注" else settings.focusMode.displayName,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = settings.focusMode.subtitle,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // FLIP STYLE PREVIEW CARD (Only shown in 翻页模式 — auto 2-card or 3-card HH|MM|SS!)
            if (isFlipMode) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val previewTheme = settings.focusFlipStyle.toClockTheme()
                    val previewTotalSec = if (settings.focusUnlimited) 0 else (settings.focusDurationMinutes * 60 - 1).coerceAtLeast(0)
                    val isThreeCardPreview = !settings.focusUnlimited && settings.focusDurationMinutes >= 60

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(24.dp))
                            .clickable { showFlipStyleModal = true }
                            .padding(12.dp)
                    ) {
                        if (isThreeCardPreview) {
                            val hh = (previewTotalSec / 3600).toString().padStart(2, '0')
                            val mm = ((previewTotalSec % 3600) / 60).toString().padStart(2, '0')
                            val ss = (previewTotalSec % 60).toString().padStart(2, '0')
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FlipCard(
                                    value = hh,
                                    theme = previewTheme,
                                    cornerRadius = 15.dp,
                                    animationStyle = settings.flipAnimationStyle,
                                    modifier = Modifier.size(width = 84.dp, height = 88.dp)
                                )
                                FlipCard(
                                    value = mm,
                                    theme = previewTheme,
                                    cornerRadius = 15.dp,
                                    animationStyle = settings.flipAnimationStyle,
                                    modifier = Modifier.size(width = 84.dp, height = 88.dp)
                                )
                                FlipCard(
                                    value = ss,
                                    theme = previewTheme,
                                    cornerRadius = 15.dp,
                                    animationStyle = settings.flipAnimationStyle,
                                    modifier = Modifier.size(width = 84.dp, height = 88.dp)
                                )
                            }
                        } else {
                            val previewMin = (previewTotalSec / 60).toString().padStart(2, '0')
                            val previewSec = (previewTotalSec % 60).toString().padStart(2, '0')
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FlipCard(
                                    value = previewMin,
                                    theme = previewTheme,
                                    cornerRadius = 18.dp,
                                    animationStyle = settings.flipAnimationStyle,
                                    modifier = Modifier.size(width = 114.dp, height = 114.dp)
                                )
                                FlipCard(
                                    value = previewSec,
                                    theme = previewTheme,
                                    cornerRadius = 18.dp,
                                    animationStyle = settings.flipAnimationStyle,
                                    modifier = Modifier.size(width = 114.dp, height = 114.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "翻页样式",
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showFlipStyleModal = true }
                            .padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(36.dp))
            }

            Spacer(modifier = Modifier.height(22.dp))

            // DURATION DISPLAY + TAG SELECTOR + SLIDER + QUICK PRESETS
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showCustomDurationModal = true }
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "✎",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 18.sp,
                        modifier = Modifier.padding(end = 8.dp, bottom = 10.dp)
                    )
                    Text(
                        text = if (settings.focusUnlimited) "不限时" else "${settings.focusDurationMinutes}",
                        color = Color.White,
                        fontSize = if (settings.focusUnlimited) 36.sp else 54.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (!settings.focusUnlimited) {
                        Text(
                            text = " min",
                            color = Color.White.copy(alpha = 0.82f),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Focus Tag Pill
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                        .clickable { showTagModal = true }
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🏷", fontSize = 13.sp)
                    Text(
                        text = if (settings.focusTag == "默认") "专注标签" else "专注标签 · ${settings.focusTag}",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                    Text("↕", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp)
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Smooth Duration Slider (5..180 min)
                Slider(
                    value = settings.focusDurationMinutes.coerceIn(5, 180).toFloat(),
                    onValueChange = { value ->
                        val snapped = ((value / 5f).toInt() * 5).coerceIn(5, 180)
                        onSetDuration(snapped)
                    },
                    valueRange = 5f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4 Quick Presets: 25 min, 60 min, 120 min, 不限时
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PresetDurationPill(
                        label = "25 min",
                        selected = !settings.focusUnlimited && settings.focusDurationMinutes == 25,
                        onClick = { onSetDuration(25) }
                    )
                    PresetDurationPill(
                        label = "60 min",
                        selected = !settings.focusUnlimited && settings.focusDurationMinutes == 60,
                        onClick = { onSetDuration(60) }
                    )
                    PresetDurationPill(
                        label = "120 min",
                        selected = !settings.focusUnlimited && settings.focusDurationMinutes == 120,
                        onClick = { onSetDuration(120) }
                    )
                    PresetDurationPill(
                        label = "不限时",
                        selected = settings.focusUnlimited,
                        onClick = { onSetUnlimited(true) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            // START FOCUS BUTTON
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        .clickable(onClick = onStartFocus)
                        .padding(horizontal = 44.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("▶", color = Color.White, fontSize = 14.sp)
                    Text(
                        text = "开始专注",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // MODAL 1: FLIP STYLE & ANIMATION PICKER
        if (showFlipStyleModal) {
            FlipStylePickerModal(
                selectedStyle = settings.focusFlipStyle,
                selectedAnim = settings.flipAnimationStyle,
                onSelectStyle = onSelectFlipStyle,
                onSelectAnim = onSelectFlipAnim,
                onDismiss = { showFlipStyleModal = false }
            )
        }

        // MODAL 2: CUSTOM DURATION INPUT
        if (showCustomDurationModal) {
            CustomDurationModal(
                initialMinutes = settings.focusDurationMinutes,
                onConfirm = { mins ->
                    onSetDuration(mins)
                    showCustomDurationModal = false
                },
                onDismiss = { showCustomDurationModal = false }
            )
        }

        // MODAL 3: FOCUS TAG PICKER
        if (showTagModal) {
            FocusTagPickerModal(
                selectedTag = settings.focusTag,
                onSelectTag = { tag ->
                    onSelectTag(tag)
                    showTagModal = false
                },
                onDismiss = { showTagModal = false }
            )
        }
    }
}

@Composable
private fun PresetDurationPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent)
            .border(
                width = if (selected) 1.4.dp else 0.dp,
                color = if (selected) Color.White else Color.Transparent,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun FlipStylePickerModal(
    selectedStyle: FlipStylePreset,
    selectedAnim: FlipAnimationStyle,
    onSelectStyle: (FlipStylePreset) -> Unit,
    onSelectAnim: (FlipAnimationStyle) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color(0xFF16161B))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("调整翻页样式", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "完成",
                    color = Color(0xFFA78BFA),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // 5 Flip Card Themes
            Text("翻页表盘外观", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FlipStylePreset.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { preset ->
                            val active = preset == selectedStyle
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(preset.screenBg)
                                    .border(
                                        width = if (active) 2.dp else 1.dp,
                                        color = if (active) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectStyle(preset) }
                                    .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MiniStyleTile("24", preset)
                                    MiniStyleTile("59", preset)
                                }
                                Spacer(modifier = Modifier.height(7.dp))
                                Text(
                                    text = preset.displayName,
                                    color = preset.accentText,
                                    fontSize = 12.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                        if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // 2 Flip Animation Styles
            Text("翻页动效风格", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FlipAnimationStyle.entries.forEach { anim ->
                    val active = anim == selectedAnim
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (active) Color(0x388B5CF6) else Color(0xFF202026))
                            .border(
                                1.dp,
                                if (active) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.08f),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectAnim(anim) }
                            .padding(12.dp)
                    ) {
                        Text(anim.displayName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(anim.description, color = Color.White.copy(alpha = 0.55f), fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun MiniStyleTile(text: String, preset: FlipStylePreset) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 46.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(preset.cardTop),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = preset.digitColor,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(1.5.dp)
                .background(preset.seamColor)
        )
    }
}

@Composable
private fun CustomDurationModal(
    initialMinutes: Int,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var input by remember { mutableStateOf(initialMinutes.toString()) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1A1A20))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("自定义专注时长（分钟）", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = input,
                onValueChange = { s -> input = s.filter { it.isDigit() }.take(3) },
                placeholder = { Text("1 ~ 240", color = Color.White.copy(alpha = 0.4f)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFA78BFA),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f)
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "取消",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 14.sp,
                    modifier = Modifier.clickable(onClick = onDismiss).padding(horizontal = 14.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF8B5CF6))
                        .clickable {
                            val mins = input.toIntOrNull()?.coerceIn(1, 240) ?: initialMinutes
                            onConfirm(mins)
                        }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text("确定", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FocusTagPickerModal(
    selectedTag: String,
    onSelectTag: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var customTag by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB8000000))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color(0xFF16161B))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("选择专注标签", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DailyQuotes.focusTags.chunked(3).forEach { rowTags ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowTags.forEach { tag ->
                            val active = tag == selectedTag
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (active) Color(0xFF8B5CF6) else Color(0xFF23232A))
                                    .clickable { onSelectTag(tag) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = tag,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = customTag,
                    onValueChange = { customTag = it.take(10) },
                    placeholder = { Text("输入自定义标签", color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFA78BFA),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.16f)
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF8B5CF6))
                        .clickable {
                            if (customTag.isNotBlank()) onSelectTag(customTag.trim())
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("使用", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
