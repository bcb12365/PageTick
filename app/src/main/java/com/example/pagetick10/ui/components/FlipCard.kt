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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pagetick10.model.ClockTheme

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
 * Two-stage physical 3D split-flap card with top-half fold-down and bottom-half snap-in,
 * dynamic lighting scrims, center split seam, and mechanical hinge details.
 */
@Composable
fun FlipCard(
    value: String,
    theme: ClockTheme,
    modifier: Modifier = Modifier,
    badgeText: String? = null,
    cornerRadius: Dp = 26.dp,
    showHinges: Boolean = true
) {
    var displayedOld by remember { mutableStateOf(value) }
    var displayedNew by remember { mutableStateOf(value) }
    val flipProgress = remember { Animatable(1f) }

    LaunchedEffect(value) {
        if (value != displayedNew) {
            displayedOld = displayedNew
            displayedNew = value
            flipProgress.snapTo(0f)
            flipProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
            displayedOld = value
        }
    }

    val progress = flipProgress.value
    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(cornerRadius)

    BoxWithConstraints(
        modifier = modifier
            .shadow(elevation = 14.dp, shape = shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(theme.cardBottom)
    ) {
        // Compute responsive numeral size from card height/width
        val cardMinDim = minOf(maxWidth.value, maxHeight.value)
        val digitSp = (cardMinDim * (if (value.length <= 1) 0.72f else 0.64f)).sp
        val badgeSp = (cardMinDim * 0.105f).coerceIn(14f, 26f).sp

        // 1) Static Top Half -> reveals NEW value underneath falling top flap
        FlipHalfFace(
            text = displayedNew,
            digitSp = digitSp,
            backgroundColor = theme.cardTop,
            digitColor = theme.digitColor,
            clipShape = TopHalfShape,
            shadeAlpha = 0f
        )

        // 2) Static Bottom Half -> keeps OLD value until lower flap lands
        FlipHalfFace(
            text = if (progress >= 1f) displayedNew else displayedOld,
            digitSp = digitSp,
            backgroundColor = theme.cardBottom,
            digitColor = theme.digitColor,
            clipShape = BottomHalfShape,
            shadeAlpha = if (progress in 0.5f..1f) (1f - (progress - 0.5f) * 2f) * 0.25f else 0f
        )

        // 3) Animated Top Flap (0f -> 0.5f): OLD value folding from 0° to -90°
        if (progress < 0.5f) {
            val phase1 = (progress * 2f).coerceIn(0f, 1f)
            val angleX = -90f * phase1
            FlipHalfFace(
                text = displayedOld,
                digitSp = digitSp,
                backgroundColor = theme.cardTop,
                digitColor = theme.digitColor,
                clipShape = TopHalfShape,
                shadeAlpha = phase1 * 0.55f,
                modifier = Modifier.graphicsLayer {
                    rotationX = angleX
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    cameraDistance = 14f * density
                }
            )
        }

        // 4) Animated Bottom Flap (0.5f -> 1f): NEW value falling from 90° to 0°
        if (progress >= 0.5f && progress < 1f) {
            val phase2 = ((progress - 0.5f) * 2f).coerceIn(0f, 1f)
            val angleX = 90f * (1f - phase2)
            FlipHalfFace(
                text = displayedNew,
                digitSp = digitSp,
                backgroundColor = theme.cardBottom,
                digitColor = theme.digitColor,
                clipShape = BottomHalfShape,
                shadeAlpha = (1f - phase2) * 0.45f,
                modifier = Modifier.graphicsLayer {
                    rotationX = angleX
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    cameraDistance = 14f * density
                }
            )
        }

        // 5) Crisp Split Seam Line
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(3.dp)
                .background(theme.seamColor)
        )

        // 6) Left & Right Mechanical Hinge Notches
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
                color = theme.digitColor.copy(alpha = 0.9f),
                fontSize = badgeSp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 0.5.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun FlipHalfFace(
    text: String,
    digitSp: androidx.compose.ui.unit.TextUnit,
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
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.SansSerif,
                fontFeatureSettings = "tnum",
                letterSpacing = (-2).sp,
                textAlign = TextAlign.Center
            ),
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.graphicsLayer {
                // Slightly condense horizontally for authentic tall flip-clock typography
                scaleX = 0.84f
                scaleY = 1.06f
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
