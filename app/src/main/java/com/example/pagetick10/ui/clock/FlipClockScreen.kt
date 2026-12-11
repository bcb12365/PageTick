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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
    onToggleFocusPause: () -> Unit,
    onStopFocus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val settings = uiState.settings
    val focus = uiState.focusTimer
    val now = uiState.now

    // Burn-in subtle drift animation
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

    // Compute displayed card values
    val primaryVal: String
    val secondaryVal: String
    val tertiaryVal: String
    val amPmBadge: String?

    if (focus.isActive) {
        primaryVal = focus.displayMinutes.toString().padStart(2, '0')
        secondaryVal = focus.displaySeconds.toString().padStart(2, '0')
        tertiaryVal = ""
        amPmBadge = null
    } else {
        val h24 = now.hour
        primaryVal = if (settings.is24Hour) {
            h24.toString().padStart(2, '0')
        } else {
            val h12 = if (h24 % 12 == 0) 12 else h24 % 12
            h12.toString()
        }
        secondaryVal = now.minute.toString().padStart(2, '0')
        tertiaryVal = now.second.toString().padStart(2, '0')
        amPmBadge = if (settings.is24Hour) null else if (h24 >= 12) "PM" else "AM"
    }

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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(theme.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (uiState.isFullscreen) {
                    onToggleFullscreen()
                } else {
                    onOpenMenu()
                }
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = if (isLandscape) 28.dp else 20.dp, vertical = if (isLandscape) 12.dp else 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP BAR: Date + Quote + Fullscreen toggle
            AnimatedVisibility(
                visible = !uiState.isFullscreen,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(250))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

            // ACTIVE FOCUS PILL
            if (focus.isActive) {
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(CircleShape)
                        .background(theme.accentColor.copy(alpha = 0.22f))
                        .border(1.dp, theme.accentColor.copy(alpha = 0.45f), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {}
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (focus.isPaused) Color(0xFFF59E0B) else Color(0xFF34D399))
                    )
                    Text(
                        text = "${focus.mode.shortLabel}专注 · ${focus.tag}",
                        color = theme.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (focus.isPaused) "继续" else "暂停",
                        color = theme.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .clickable(onClick = onToggleFocusPause)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                    Text(
                        text = "结束",
                        color = Color(0xFFFCA5A5),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.28f))
                            .clickable(onClick = onStopFocus)
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }

            // CENTER FLIP CARDS (Portrait vertical stack vs Landscape horizontal row)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .offset(x = driftX, y = driftY)
                    .padding(vertical = if (isLandscape) 6.dp else 12.dp),
                contentAlignment = Alignment.Center
            ) {
                val showThirdSecondsCard = !focus.isActive && settings.showSecondsCard

                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxHeight(0.92f),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1.04f)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(1.04f)
                        )
                        if (showThirdSecondsCard) {
                            FlipCard(
                                value = tertiaryVal,
                                theme = theme,
                                cornerRadius = 22.dp,
                                showHinges = false,
                                modifier = Modifier
                                    .fillMaxHeight(0.76f)
                                    .aspectRatio(0.92f)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(if (showThirdSecondsCard) 12.dp else 18.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val cardFraction = if (showThirdSecondsCard) 0.70f else 0.82f
                        FlipCard(
                            value = primaryVal,
                            theme = theme,
                            badgeText = amPmBadge,
                            modifier = Modifier
                                .fillMaxWidth(cardFraction)
                                .aspectRatio(1.06f)
                        )
                        FlipCard(
                            value = secondaryVal,
                            theme = theme,
                            modifier = Modifier
                                .fillMaxWidth(cardFraction)
                                .aspectRatio(1.06f)
                        )
                        if (showThirdSecondsCard) {
                            FlipCard(
                                value = tertiaryVal,
                                theme = theme,
                                cornerRadius = 20.dp,
                                showHinges = false,
                                modifier = Modifier
                                    .fillMaxWidth(0.52f)
                                    .height(104.dp)
                            )
                        }
                    }
                }
            }

            // BOTTOM BAR: Rotate + Hint + Seconds Badge
            AnimatedVisibility(
                visible = !uiState.isFullscreen,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(250))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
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

                    Text(
                        text = if (focus.isActive) "轻触屏幕打开功能菜单 · 专注进行中" else "轻触屏幕打开功能菜单",
                        color = theme.textSecondary,
                        fontSize = 13.sp,
                        letterSpacing = 0.3.sp
                    )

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
                            text = if (focus.isActive) focus.mode.shortLabel else now.second.toString().padStart(2, '0'),
                            color = if (settings.showSecondsCard) theme.accentColor else theme.textPrimary,
                            fontSize = if (focus.isActive) 12.sp else 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
