package com.example.pagetick10.ui.focus

import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.FocusBackgroundPreset
import com.example.pagetick10.ui.components.FlipCard
import com.example.pagetick10.ui.components.GalleryWallpaperIcon
import com.example.pagetick10.ui.components.RotateScreenIcon
import com.example.pagetick10.ui.components.SoundCircleIcon
import com.example.pagetick10.viewmodel.PageTickUiState
import java.io.File
import java.time.DayOfWeek
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FocusRunningScreen(
    uiState: PageTickUiState,
    onTogglePause: () -> Unit,
    onStopFocus: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenSounds: () -> Unit,
    onCycleFlipStyle: () -> Unit,
    onSelectFocusBgPreset: (FocusBackgroundPreset) -> Unit,
    onPickCustomBgUri: (Uri) -> Unit
) {
    val timer = uiState.focusTimer
    if (timer.mode.usesFlipTimer) {
        FlipFocusRunningView(
            uiState = uiState,
            onTogglePause = onTogglePause,
            onStopFocus = onStopFocus,
            onToggleOrientation = onToggleOrientation,
            onOpenSounds = onOpenSounds,
            onCycleFlipStyle = onCycleFlipStyle
        )
    } else {
        RingFocusRunningView(
            uiState = uiState,
            onTogglePause = onTogglePause,
            onStopFocus = onStopFocus,
            onToggleOrientation = onToggleOrientation,
            onOpenSounds = onOpenSounds,
            onSelectFocusBgPreset = onSelectFocusBgPreset,
            onPickCustomBgUri = onPickCustomBgUri
        )
    }
}

/**
 * Pure giant flip-card focus screen:
 * - Auto 2-card (MM:SS) or 3-card (HH:MM:SS when >= 1 hour)
 * - Portrait & Landscape adaptive with single-tap pure chrome hiding
 */
@Composable
private fun FlipFocusRunningView(
    uiState: PageTickUiState,
    onTogglePause: () -> Unit,
    onStopFocus: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenSounds: () -> Unit,
    onCycleFlipStyle: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val settings = uiState.settings
    val timer = uiState.focusTimer
    val now = uiState.now
    val theme = settings.focusFlipStyle.toClockTheme()

    var chromeHidden by remember { mutableStateOf(false) }

    val useThree = timer.useThreeCards
    val hourText = timer.displayHours.toString().padStart(2, '0')
    val minText = (if (useThree) timer.displayMinutesOfHour else timer.displayMinutes).toString().padStart(2, '0')
    val secText = timer.displaySeconds.toString().padStart(2, '0')
    val clockStr = "${now.hour.toString().padStart(2, '0')}:${now.minute.toString().padStart(2, '0')}"
    val dateStr = rememberChineseDate(now.monthValue, now.dayOfMonth, now.dayOfWeek)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { chromeHidden = !chromeHidden }
    ) {
        val screenW = maxWidth
        val screenH = maxHeight

        // LAYER 1: FIXED-CENTER OVERSIZED FLIP TIMER CARDS
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (useThree) {
                if (isLandscape) {
                    val cardW = (screenW - 80.dp) / 3f
                    val cardH = minOf(screenH * 0.72f, cardW * 1.04f)
                    val finalW = minOf(cardW, cardH * 1.04f)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlipCard(
                            value = hourText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = finalW, height = cardH)
                        )
                        FlipCard(
                            value = minText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = finalW, height = cardH)
                        )
                        FlipCard(
                            value = secText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = finalW, height = cardH)
                        )
                    }
                } else {
                    val maxCardH = (screenH - 210.dp) / 3f
                    val cardW = minOf(screenW * 0.62f, maxCardH * 1.08f)
                    val cardH = minOf(maxCardH, cardW * 0.96f)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FlipCard(
                            value = hourText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = minText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secText,
                            theme = theme,
                            cornerRadius = 26.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                    }
                }
            } else {
                if (isLandscape) {
                    val cardH = minOf(screenH * 0.80f, (screenW - 104.dp) / 2f * 0.98f)
                    val cardW = cardH * 1.02f
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlipCard(
                            value = minText,
                            theme = theme,
                            cornerRadius = 28.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secText,
                            theme = theme,
                            cornerRadius = 28.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                    }
                } else {
                    val maxCardH = (screenH - 210.dp) / 2f
                    val cardW = minOf(screenW * 0.84f, maxCardH * 1.06f)
                    val cardH = minOf(maxCardH, cardW * 0.96f)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FlipCard(
                            value = minText,
                            theme = theme,
                            cornerRadius = 28.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secText,
                            theme = theme,
                            cornerRadius = 28.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                    }
                }
            }
        }

        // LAYER 2: PORTRAIT TOP BAR
        if (!isLandscape) {
            AnimatedVisibility(
                visible = !chromeHidden,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(220)),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .safeDrawingPadding()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = clockStr,
                        color = theme.textPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = dateStr,
                        color = theme.textSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // LAYER 3: BOTTOM BAR WITH UNIFORM 28DP OUTLINE ICONS
        AnimatedVisibility(
            visible = !chromeHidden,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(220)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onToggleOrientation),
                        contentAlignment = Alignment.Center
                    ) {
                        RotateScreenIcon(color = theme.textPrimary.copy(alpha = 0.88f), size = 28.dp)
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSounds),
                        contentAlignment = Alignment.Center
                    ) {
                        SoundCircleIcon(color = theme.textPrimary.copy(alpha = 0.88f), size = 28.dp)
                    }
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCycleFlipStyle),
                        contentAlignment = Alignment.Center
                    ) {
                        GalleryWallpaperIcon(color = theme.textPrimary.copy(alpha = 0.88f), size = 28.dp)
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (timer.isPaused) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF3A1D22))
                                .border(1.dp, Color(0x66FCA5A5), CircleShape)
                                .clickable(onClick = onStopFocus),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Color(0xFFFCA5A5))
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(if (theme.isLight) Color(0xFF24211D) else Color(0xFF1F1F24))
                            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                            .clickable(onClick = onTogglePause),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (timer.isPaused) "▶" else "❚❚",
                            color = Color.White,
                            fontSize = if (timer.isPaused) 17.sp else 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Circular progress ring focus view with customizable background presets & custom gallery image picker,
 * touch-through protection, and 28dp stroke-matched bottom icons (matching Screenshot 3).
 */
@Composable
private fun RingFocusRunningView(
    uiState: PageTickUiState,
    onTogglePause: () -> Unit,
    onStopFocus: () -> Unit,
    onToggleOrientation: () -> Unit,
    onOpenSounds: () -> Unit,
    onSelectFocusBgPreset: (FocusBackgroundPreset) -> Unit,
    onPickCustomBgUri: (Uri) -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val settings = uiState.settings
    val timer = uiState.focusTimer
    val now = uiState.now

    var showBgPicker by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onPickCustomBgUri(uri)
            showBgPicker = false
        }
    }

    // Load persisted custom background bitmap if set
    val customBitmap = remember(settings.customFocusBgPath) {
        if (settings.customFocusBgPath.isNotBlank()) {
            val file = File(settings.customFocusBgPath)
            if (file.exists()) {
                runCatching { BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() }.getOrNull()
            } else null
        } else null
    }

    val presetBg = FocusBackgroundPreset.fromId(settings.focusBgPresetId)
    val bgBrush = Brush.linearGradient(presetBg.colors)

    val clockStr = "${now.hour.toString().padStart(2, '0')}:${now.minute.toString().padStart(2, '0')}"
    val dateStr = rememberChineseDate(now.monthValue, now.dayOfMonth, now.dayOfWeek)
    val timerStr = if (timer.useThreeCards) {
        "${timer.displayHours.toString().padStart(2, '0')}:${timer.displayMinutesOfHour.toString().padStart(2, '0')}:${timer.displaySeconds.toString().padStart(2, '0')}"
    } else {
        "${timer.displayMinutes.toString().padStart(2, '0')}:${timer.displaySeconds.toString().padStart(2, '0')}"
    }

    // Root Box consumes ALL clicks so nothing can ever fall through to FlipClockScreen!
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {}
    ) {
        // Optional full-bleed custom gallery photo background + soft readability scrim
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x4D0C111C))
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = if (isLandscape) 14.dp else 18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: current time + date
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = clockStr,
                    color = Color.White.copy(alpha = 0.94f),
                    fontSize = if (isLandscape) 28.sp else 34.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 1.sp
                )
                Text(
                    text = dateStr,
                    color = Color.White.copy(alpha = 0.78f),
                    fontSize = 14.sp
                )
            }

            // Center Ring + Action Buttons
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.width(64.dp))
                    FocusProgressRing(
                        progress = timer.progress,
                        timeText = timerStr,
                        ringSize = 224.dp
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .clickable(onClick = onStopFocus),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(2.dp, Color.White, RoundedCornerShape(4.dp))
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.26f))
                                .clickable(onClick = onTogglePause),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (timer.isPaused) "▶" else "❚❚",
                                color = Color.White,
                                fontSize = if (timer.isPaused) 20.sp else 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    FocusProgressRing(
                        progress = timer.progress,
                        timeText = timerStr,
                        ringSize = 264.dp
                    )
                    Spacer(modifier = Modifier.height(54.dp))
                    if (timer.isPaused) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.3.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                                    .clickable(onClick = onStopFocus)
                                    .padding(horizontal = 34.dp, vertical = 13.dp)
                            ) {
                                Text("结束", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.26f))
                                    .border(1.3.dp, Color.White, CircleShape)
                                    .clickable(onClick = onTogglePause)
                                    .padding(horizontal = 38.dp, vertical = 13.dp)
                            ) {
                                Text("继续", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(1.4.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                .clickable(onClick = onTogglePause)
                                .padding(horizontal = 72.dp, vertical = 14.dp)
                        ) {
                            Text("暂停", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // Bottom bar: 28dp stroke-matched Rotate + Mode Label + Gallery Background + Sound Circle (matching Screenshot 3)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleOrientation),
                    contentAlignment = Alignment.Center
                ) {
                    RotateScreenIcon(color = Color.White.copy(alpha = 0.92f), size = 28.dp)
                }

                Text(
                    text = if (timer.tag == "默认") timer.mode.displayName else "${timer.mode.displayName} · ${timer.tag}",
                    color = Color.White.copy(alpha = 0.76f),
                    fontSize = 14.sp
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { showBgPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        GalleryWallpaperIcon(color = Color.White.copy(alpha = 0.92f), size = 29.dp)
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSounds),
                        contentAlignment = Alignment.Center
                    ) {
                        SoundCircleIcon(color = Color.White.copy(alpha = 0.92f), size = 29.dp)
                    }
                }
            }
        }

        // FOCUS BACKGROUND GALLERY MODAL (3-column visual cards + Gallery Image Picker)
        if (showBgPicker) {
            FocusBackgroundPickerModal(
                selectedPresetId = settings.focusBgPresetId,
                hasCustomImage = customBitmap != null,
                customBitmap = customBitmap,
                onPickFromGallery = { imagePickerLauncher.launch("image/*") },
                onSelectPreset = { preset ->
                    onSelectFocusBgPreset(preset)
                    showBgPicker = false
                },
                onDismiss = { showBgPicker = false }
            )
        }
    }
}

@Composable
private fun FocusBackgroundPickerModal(
    selectedPresetId: String,
    hasCustomImage: Boolean,
    customBitmap: androidx.compose.ui.graphics.ImageBitmap?,
    onPickFromGallery: () -> Unit,
    onSelectPreset: (FocusBackgroundPreset) -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC4000000))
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
                .background(Color(0xFF141418))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {}
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("专注背景", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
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

            // Custom Photo Upload Card Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1E1E26))
                    .border(
                        width = if (hasCustomImage) 1.6.dp else 1.dp,
                        color = if (hasCustomImage) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable(onClick = onPickFromGallery)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0x338B5CF6)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (customBitmap != null) {
                            Image(
                                bitmap = customBitmap,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text("+", color = Color(0xFFC4B5FD), fontSize = 26.sp, fontWeight = FontWeight.Light)
                        }
                    }
                    Column {
                        Text(
                            text = if (hasCustomImage) "更换自定义背景图片" else "从相册添加背景图片",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (hasCustomImage) "当前已应用相册图片 · 点击重新挑选" else "支持手机本地相册任意图片",
                            color = Color.White.copy(alpha = 0.55f),
                            fontSize = 12.sp
                        )
                    }
                }
                Text("›", color = Color.White.copy(alpha = 0.6f), fontSize = 20.sp)
            }

            // 3-Column Visual Grid of 6 Built-in Atmospheric Presets (inspired by Screenshot 2)
            Text("内置氛围背景", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FocusBackgroundPreset.entries.chunked(3).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val selected = !hasCustomImage && selectedPresetId == preset.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onSelectPreset(preset) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(0.72f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.verticalGradient(preset.colors))
                                        .border(
                                            width = if (selected) 2.2.dp else 1.dp,
                                            color = if (selected) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.TopEnd
                                ) {
                                    if (selected) {
                                        Box(
                                            modifier = Modifier
                                                .padding(6.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xCC8B5CF6))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("使用中", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = preset.displayName,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FocusProgressRing(
    progress: Float,
    timeText: String,
    ringSize: androidx.compose.ui.unit.Dp
) {
    Box(
        modifier = Modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeW = 16.dp.toPx()
            val radius = (size.minDimension - strokeW) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = Color.White.copy(alpha = 0.24f),
                radius = radius,
                center = center,
                style = Stroke(width = strokeW)
            )

            val sweep = (progress.coerceIn(0f, 1f)) * 360f
            drawArc(
                color = Color.White.copy(alpha = 0.65f),
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val angleRad = (-90.0 + sweep) * PI / 180.0
            val orbCenter = Offset(
                x = center.x + (radius * cos(angleRad)).toFloat(),
                y = center.y + (radius * sin(angleRad)).toFloat()
            )
            drawCircle(color = Color.White, radius = strokeW * 0.72f, center = orbCenter)
            drawCircle(color = Color(0xFF7B869C), radius = strokeW * 0.26f, center = orbCenter)
        }

        Text(
            text = timeText,
            color = Color.White,
            fontSize = if (timeText.length > 5) 36.sp else 48.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = if (timeText.length > 5) 1.sp else 2.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun rememberChineseDate(month: Int, day: Int, dow: DayOfWeek): String {
    return remember(month, day, dow) {
        val label = when (dow) {
            DayOfWeek.MONDAY -> "周一"
            DayOfWeek.TUESDAY -> "周二"
            DayOfWeek.WEDNESDAY -> "周三"
            DayOfWeek.THURSDAY -> "周四"
            DayOfWeek.FRIDAY -> "周五"
            DayOfWeek.SATURDAY -> "周六"
            DayOfWeek.SUNDAY -> "周日"
        }
        "${month}月${day}日 $label"
    }
}
