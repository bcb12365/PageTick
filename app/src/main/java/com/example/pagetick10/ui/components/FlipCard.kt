package com.example.pagetick10.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockTheme
import com.example.pagetick10.model.FlipAnimationStyle

private val TopHalfShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width, size.height / 2f)
    lineTo(0f, size.height / 2f)
    close()
}

private val BottomHalfShape = GenericShape { size, _ ->
    moveTo(0f, size.height / 2f)
    lineTo(size.width, size.height / 2f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

/**
 * Calibrated split-flap card with ~84% vertical numeral fill ratio (zero dead font padding),
 * supporting both physical 3D mechanical fold and smooth modern cross-fade animations.
 */
@Composable
fun FlipCard(
    value: String,
    theme: ClockTheme,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    cornerRadius: Dp = 28.dp,
    showHinges: Boolean = false,
    animationStyle: FlipAnimationStyle = FlipAnimationStyle.MECHANICAL_3D
) {
    var displayedOld by remember { mutableStateOf(value) }
    var displayedNew by remember { mutableStateOf(value) }
    val flipProgress = remember { Animatable(1f) }

    LaunchedEffect(value, animationStyle) {
        if (value != displayedNew) {
            displayedOld = displayedNew
            displayedNew = value
            flipProgress.snapTo(0f)
            val duration = if (animationStyle == FlipAnimationStyle.MECHANICAL_3D) 460 else 280
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = duration, easing = FastOutSlowInEasing)
            )
            displayedOld = value
        }
    }

    val progress = flipProgress.value
    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(cornerRadius)

    BoxWithConstraints(
        modifier = modifier
            .shadow(elevation = 10.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(theme.cardBottom)
    ) {
        val h = maxHeight.value
        val w = maxWidth.value
        val charCount = value.length

        // Balanced full-bleed proportions (~80% height, ~76% width for 2 digits, zero right-edge clipping)
        val baseSp = (h * 0.78f).sp
        val cardRatio = (w / h.coerceAtLeast(1f)).coerceIn(0.65f, 1.4f)
        val digitScaleX = when {
            charCount <= 1 -> (0.94f * cardRatio).coerceIn(0.84f, 1.04f)
            charCount == 2 -> (0.80f * cardRatio).coerceIn(0.68f, 0.88f)
            else -> (0.56f * cardRatio).coerceIn(0.46f, 0.64f)
        }
        val digitScaleY = 1.38f
        val badgeSp = (minOf(w, h) * 0.125f).coerceIn(13f, 28f).sp

        if (animationStyle == FlipAnimationStyle.SMOOTH_FADE) {
            // Static Top & Bottom base with smooth cross-fade
            FlipHalfFace(
                text = displayedNew,
                digitSp = baseSp,
                scaleX = digitScaleX,
                scaleY = digitScaleY,
                backgroundColor = theme.cardTop,
                digitColor = theme.digitColor.copy(alpha = progress.coerceIn(0f, 1f)),
                clipShape = TopHalfShape,
                shadeAlpha = 0f
            )
            FlipHalfFace(
                text = displayedNew,
                digitSp = baseSp,
                scaleX = digitScaleX,
                scaleY = digitScaleY,
                backgroundColor = theme.cardBottom,
                digitColor = theme.digitColor.copy(alpha = progress.coerceIn(0f, 1f)),
                clipShape = BottomHalfShape,
                shadeAlpha = 0f
            )
            if (progress < 1f) {
                val oldAlpha = (1f - progress).coerceIn(0f, 1f)
                FlipHalfFace(
                    text = displayedOld,
                    digitSp = baseSp,
                    scaleX = digitScaleX,
                    scaleY = digitScaleY,
                    backgroundColor = Color.Transparent,
                    digitColor = theme.digitColor.copy(alpha = oldAlpha),
                    clipShape = TopHalfShape,
                    shadeAlpha = 0f
                )
                FlipHalfFace(
                    text = displayedOld,
                    digitSp = baseSp,
                    scaleX = digitScaleX,
                    scaleY = digitScaleY,
                    backgroundColor = Color.Transparent,
                    digitColor = theme.digitColor.copy(alpha = oldAlpha),
                    clipShape = BottomHalfShape,
                    shadeAlpha = 0f
                )
            }
        } else {
            // 1) Static Top Half -> reveals NEW value underneath falling top flap
            FlipHalfFace(
                text = displayedNew,
                digitSp = baseSp,
                scaleX = digitScaleX,
                scaleY = digitScaleY,
                backgroundColor = theme.cardTop,
                digitColor = theme.digitColor,
                clipShape = TopHalfShape,
                shadeAlpha = 0f
            )

            // 2) Static Bottom Half -> keeps OLD value until lower flap lands
            FlipHalfFace(
                text = if (progress >= 1f) displayedNew else displayedOld,
                digitSp = baseSp,
                scaleX = digitScaleX,
                scaleY = digitScaleY,
                backgroundColor = theme.cardBottom,
                digitColor = theme.digitColor,
                clipShape = BottomHalfShape,
                shadeAlpha = if (progress in 0.5f..1f) (1f - (progress - 0.5f) * 2f) * 0.25f else 0f
            )

            // 3) Animated Top Flap (0f -> 0.5f): OLD value folding 0° -> -90°
            if (progress < 0.5f) {
                val phase1 = (progress * 2f).coerceIn(0f, 1f)
                FlipHalfFace(
                    text = displayedOld,
                    digitSp = baseSp,
                    scaleX = digitScaleX,
                    scaleY = digitScaleY,
                    backgroundColor = theme.cardTop,
                    digitColor = theme.digitColor,
                    clipShape = TopHalfShape,
                    shadeAlpha = phase1 * 0.55f,
                    modifier = Modifier.graphicsLayer {
                        rotationX = -90f * phase1
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        cameraDistance = 14f * density
                    }
                )
            }

            // 4) Animated Bottom Flap (0.5f -> 1f): NEW value landing 90° -> 0°
            if (progress >= 0.5f && progress < 1f) {
                val phase2 = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)
                FlipHalfFace(
                    text = displayedNew,
                    digitSp = baseSp,
                    scaleX = digitScaleX,
                    scaleY = digitScaleY,
                    backgroundColor = theme.cardBottom,
                    digitColor = theme.digitColor,
                    clipShape = BottomHalfShape,
                    shadeAlpha = (1f - phase2) * 0.45f,
                    modifier = Modifier.graphicsLayer {
                        rotationX = 90f * (1f - phase2)
                        transformOrigin = TransformOrigin(0.5f, 0.5f)
                        cameraDistance = 14f * density
                    }
                )
            }
        }

        // 5) Crisp Center Split Seam Line
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(3.dp)
                .background(theme.seamColor)
        )

        // 6) Optional Left & Right Mechanical Hinge Notches
        if (showHinges) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 4.dp)
                    .width(5.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 4.dp)
                    .width(5.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.Black.copy(alpha = 0.58f))
            )
        }

        // 7) Optional AM / PM Indicator in bottom-left
        if (!badgeText.isNullOrEmpty()) {
            Text(
                text = badgeText,
                color = theme.digitColor.copy(alpha = 0.92f),
                style = TextStyle(
                    fontSize = badgeSp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    )
                ),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, bottom = 18.dp)
                    .graphicsLayer { scaleX = 0.84f }
            )
        }
    }
}

@Composable
private fun FlipHalfFace(
    text: String,
    digitSp: TextUnit,
    scaleX: Float,
    scaleY: Float,
    backgroundColor: Color,
    digitColor: Color,
    clipShape: androidx.compose.ui.graphics.Shape,
    shadeAlpha: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(clipShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = digitColor,
            style = TextStyle(
                fontSize = digitSp,
                lineHeight = digitSp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .wrapContentSize(unbounded = true)
                .graphicsLayer {
                    this.scaleX = scaleX
                    this.scaleY = scaleY
                }
        )
        if (shadeAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = shadeAlpha.coerceIn(0f, 0.7f)))
            )
        }
    }
}
