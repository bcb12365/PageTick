package com.example.pagetick10.ui.clock

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockTheme
import com.example.pagetick10.model.DailyQuotes
import com.example.pagetick10.ui.components.FlipCard
import com.example.pagetick10.ui.components.FullscreenIcon
import com.example.pagetick10.ui.components.RotateScreenIcon
import com.example.pagetick10.viewmodel.PageTickUiState
import kotlinx.coroutines.delay
import java.time.DayOfWeek

@Composable
fun FlipClockScreen(
    uiState: PageTickUiState,
    theme: ClockTheme,
    onOpenMenu: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleSecondsCard: () -> Unit,
    onCycleQuote: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val settings = uiState.settings
    val now = uiState.now

    var currentBrightness by remember { mutableFloatStateOf(0.65f) }
    var showBrightnessHud by remember { mutableStateOf(false) }
    var brightnessInteractionTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(brightnessInteractionTick) {
        if (brightnessInteractionTick > 0) {
            showBrightnessHud = true
            delay(1100L)
            showBrightnessHud = false
        }
    }

    // OLED Burn-in subtle drift animation
    val driftX by animateDpAsState(
        targetValue = uiState.burnInOffsetX.dp,
        animationSpec = tween(durationMillis = 1200),
        label = "burnInX"
    )
    val driftY by animateDpAsState(
        targetValue = uiState.burnInOffsetY.dp,
        animationSpec = tween(durationMillis = 1200),
        label = "burnInY"
    )

    val h24 = now.hour
    val primaryVal = if (settings.is24Hour) {
        h24.toString().padStart(2, '0')
    } else {
        val h12 = if (h24 % 12 == 0) 12 else h24 % 12
        h12.toString()
    }
    val secondaryVal = now.minute.toString().padStart(2, '0')
    val tertiaryVal = now.second.toString().padStart(2, '0')
    val amPmBadge = if (settings.is24Hour) null else if (h24 >= 12) "PM" else "AM"

    val chineseDate = remember(now.monthValue, now.dayOfMonth, now.dayOfWeek) {
        val dow = when (now.dayOfWeek) {
            DayOfWeek.MONDAY -> "周一"
            DayOfWeek.TUESDAY -> "周二"
            DayOfWeek.WEDNESDAY -> "周三"
            DayOfWeek.THURSDAY -> "周四"
            DayOfWeek.FRIDAY -> "周五"
            DayOfWeek.SATURDAY -> "周六"
            DayOfWeek.SUNDAY -> "周日"
        }
        "${now.monthValue}月${now.dayOfMonth}日$dow"
    }

    val quoteText = settings.customQuote.ifBlank {
        DailyQuotes.items[settings.quoteIndex % DailyQuotes.items.size]
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .pointerInput(Unit) {
                var startedNearBottom = false
                var cumulativeDragY = 0f
                var menuTriggered = false
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        startedNearBottom = offset.y >= size.height * 0.78f
                        cumulativeDragY = 0f
                        menuTriggered = false
                    },
                    onVerticalDrag = { _, dragAmount ->
                        cumulativeDragY += dragAmount
                        if (startedNearBottom && cumulativeDragY < -70f && !menuTriggered) {
                            menuTriggered = true
                            onOpenMenu()
                        } else if (!startedNearBottom) {
                            val delta = -dragAmount / 850f
                            val next = (currentBrightness + delta).coerceIn(0.04f, 1.0f)
                            currentBrightness = next
                            onBrightnessChange(next)
                            brightnessInteractionTick++
                        }
                    }
                )
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Single tap hides/shows everything outside the flip clock (zero shift!)
                onToggleFullscreen()
            }
    ) {
        // Optional subtle radial theme ambient glow
        if (theme.glowTop != Color.Transparent || theme.glowBottom != Color.Transparent) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (theme.glowTop != Color.Transparent) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.glowTop, Color.Transparent),
                            center = Offset(size.width * 0.22f, size.height * 0.18f),
                            radius = size.maxDimension * 0.55f
                        ),
                        radius = size.maxDimension * 0.55f,
                        center = Offset(size.width * 0.22f, size.height * 0.18f)
                    )
                }
                if (theme.glowBottom != Color.Transparent) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(theme.glowBottom, Color.Transparent),
                            center = Offset(size.width * 0.80f, size.height * 0.82f),
                            radius = size.maxDimension * 0.58f
                        ),
                        radius = size.maxDimension * 0.58f,
                        center = Offset(size.width * 0.80f, size.height * 0.82f)
                    )
                }
            }
        }

        // LAYER 1: ABSOLUTE-CENTERED FLIP CARDS (Never shifts or resizes when chrome hides!)
        val showThirdSecondsCard = settings.showSecondsCard
        val screenW = maxWidth
        val screenH = maxHeight

        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = driftX, y = driftY),
            contentAlignment = Alignment.Center
        ) {
            if (isLandscape) {
                if (showThirdSecondsCard) {
                    val cardH = minOf(screenH * 0.78f, (screenW - 96.dp) / 3f * 1.02f)
                    val cardW = cardH * 0.98f
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = tertiaryVal,
                            theme = theme,
                            cornerRadius = 24.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW * 0.78f, height = cardH * 0.82f)
                        )
                    }
                } else {
                    // Iconic oversized landscape 2-card proportion (matching Screenshots 3 & 4)
                    val cardH = minOf(screenH * 0.80f, (screenW - 108.dp) / 2f * 0.98f)
                    val cardW = cardH * 1.02f
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                    }
                }
            } else {
                if (showThirdSecondsCard) {
                    val cardW = minOf(screenW * 0.72f, (screenH - 250.dp) / 2.55f * 1.04f)
                    val cardH = cardW * 0.94f
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = tertiaryVal,
                            theme = theme,
                            cornerRadius = 22.dp,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW * 0.64f, height = cardH * 0.50f)
                        )
                    }
                } else {
                    // Iconic oversized portrait 2-card proportion (matching Screenshots 1 & 2)
                    val maxCardH = (screenH - 210.dp) / 2f
                    val cardW = minOf(screenW * 0.82f, maxCardH * 1.06f)
                    val cardH = minOf(maxCardH, cardW * 0.96f)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            animationStyle = settings.flipAnimationStyle,
                            modifier = Modifier.size(width = cardW, height = cardH)
                        )
                    }
                }
            }
        }

        // LAYER 2: FLOATING OVERLAY CHROME (Top & Bottom fade out cleanly without shifting clock!)
        AnimatedVisibility(
            visible = !uiState.isFullscreen,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(240)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = if (isLandscape) 26.dp else 22.dp, vertical = if (isLandscape) 12.dp else 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                if (settings.showDateAndQuote) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onCycleQuote)
                            .padding(end = 12.dp, bottom = 4.dp)
                    ) {
                        Text(
                            text = chineseDate,
                            color = theme.textPrimary,
                            fontSize = if (isLandscape) 16.sp else 19.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = quoteText,
                            color = theme.textSecondary,
                            fontSize = if (isLandscape) 12.sp else 13.sp,
                            maxLines = 1
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleFullscreen),
                    contentAlignment = Alignment.Center
                ) {
                    FullscreenIcon(color = theme.textPrimary.copy(alpha = 0.88f), size = 24.dp)
                }
            }
        }

        AnimatedVisibility(
            visible = !uiState.isFullscreen,
            enter = fadeIn(tween(240)),
            exit = fadeOut(tween(240)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeDrawingPadding()
                    .padding(horizontal = if (isLandscape) 26.dp else 22.dp, vertical = if (isLandscape) 12.dp else 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleOrientation),
                    contentAlignment = Alignment.Center
                ) {
                    RotateScreenIcon(color = theme.textPrimary.copy(alpha = 0.85f), size = 25.dp)
                }

                // Tapping this hint pill (or swiping up from bottom) opens Function Menu cleanly
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onOpenMenu)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "轻触打开功能菜单",
                        color = theme.textSecondary,
                        fontSize = 13.sp,
                        letterSpacing = 0.3.sp
                    )
                }

                if (isLandscape) {
                    // Clean balanced spacer in landscape (no seconds badge per design)
                    Spacer(modifier = Modifier.width(44.dp))
                } else {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = 1.6.dp,
                                color = if (settings.showSecondsCard) theme.accentColor else theme.textPrimary.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(onClick = onToggleSecondsCard),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = now.second.toString().padStart(2, '0'),
                            color = if (settings.showSecondsCard) theme.accentColor else theme.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // LAYER 3: Brightness Swipe HUD Pill
        AnimatedVisibility(
            visible = showBrightnessHud,
            enter = fadeIn(tween(150)),
            exit = fadeOut(tween(300)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 18.dp)
        ) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color(0xD918181D))
                    .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("☀️", fontSize = 14.sp)
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.18f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(currentBrightness)
                            .clip(CircleShape)
                            .background(Color(0xFFFDE68A))
                    )
                }
                Text(
                    text = "${(currentBrightness * 100).toInt()}%",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
