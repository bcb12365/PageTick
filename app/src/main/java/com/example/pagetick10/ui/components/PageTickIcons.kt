package com.example.pagetick10.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun FullscreenIcon(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val pad = size.toPx() * 0.14f
        val boxSize = size.toPx() - pad * 2
        drawRoundRect(
            color = color,
            topLeft = Offset(pad, pad),
            size = Size(boxSize, boxSize),
            cornerRadius = CornerRadius(size.toPx() * 0.18f),
            style = stroke
        )
        val inner = size.toPx() * 0.30f
        val arm = size.toPx() * 0.12f
        val far = size.toPx() - inner
        // Top-left bracket
        drawLine(color, Offset(inner, inner), Offset(inner + arm, inner), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(inner, inner), Offset(inner, inner + arm), stroke.width, StrokeCap.Round)
        // Bottom-right bracket
        drawLine(color, Offset(far, far), Offset(far - arm, far), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(far, far), Offset(far, far - arm), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun RotateScreenIcon(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        // Portrait phone outline
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.15f, h * 0.22f),
            size = Size(w * 0.36f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.09f),
            style = stroke
        )
        // Landscape overlap outline
        val path = Path().apply {
            moveTo(w * 0.52f, h * 0.48f)
            lineTo(w * 0.78f, h * 0.48f)
            quadraticTo(w * 0.88f, h * 0.48f, w * 0.88f, h * 0.58f)
            lineTo(w * 0.88f, h * 0.74f)
            quadraticTo(w * 0.88f, h * 0.84f, w * 0.78f, h * 0.84f)
            lineTo(w * 0.52f, h * 0.84f)
        }
        drawPath(path, color = color, style = stroke)
        // Small rotation arrow top-right
        drawLine(color, Offset(w * 0.64f, h * 0.24f), Offset(w * 0.78f, h * 0.24f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.72f, h * 0.17f), Offset(w * 0.79f, h * 0.24f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.72f, h * 0.31f), Offset(w * 0.79f, h * 0.24f), stroke.width, StrokeCap.Round)
    }
}

@Composable
fun VolumeIcon(muted: Boolean, color: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val speaker = Path().apply {
            moveTo(w * 0.14f, h * 0.38f)
            lineTo(w * 0.34f, h * 0.38f)
            lineTo(w * 0.55f, h * 0.20f)
            lineTo(w * 0.55f, h * 0.80f)
            lineTo(w * 0.34f, h * 0.62f)
            lineTo(w * 0.14f, h * 0.62f)
            close()
        }
        drawPath(speaker, color = color)
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        if (muted) {
            drawLine(color, Offset(w * 0.68f, h * 0.36f), Offset(w * 0.90f, h * 0.64f), stroke.width, StrokeCap.Round)
            drawLine(color, Offset(w * 0.90f, h * 0.36f), Offset(w * 0.68f, h * 0.64f), stroke.width, StrokeCap.Round)
        } else {
            drawArc(
                color = color,
                startAngle = -45f,
                sweepAngle = 90f,
                useCenter = false,
                topLeft = Offset(w * 0.45f, h * 0.28f),
                size = Size(w * 0.32f, h * 0.44f),
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = Offset(w * 0.50f, h * 0.16f),
                size = Size(w * 0.42f, h * 0.68f),
                style = stroke
            )
        }
    }
}

@Composable
fun SettingsGearIcon(color: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        val rOuter = this.size.minDimension * 0.34f
        val rInner = this.size.minDimension * 0.15f
        val stroke = Stroke(width = this.size.minDimension * 0.11f, cap = StrokeCap.Round)
        drawCircle(color = color, radius = rOuter, center = c, style = stroke)
        drawCircle(color = color, radius = rInner, center = c)
        for (i in 0 until 8) {
            val rad = Math.toRadians(i * 45.0)
            val sx = c.x + kotlin.math.cos(rad).toFloat() * (rOuter * 1.05f)
            val sy = c.y + kotlin.math.sin(rad).toFloat() * (rOuter * 1.05f)
            val ex = c.x + kotlin.math.cos(rad).toFloat() * (rOuter * 1.38f)
            val ey = c.y + kotlin.math.sin(rad).toFloat() * (rOuter * 1.38f)
            drawLine(color, Offset(sx, sy), Offset(ex, ey), stroke.width * 0.9f, StrokeCap.Round)
        }
    }
}

@Composable
fun BackArrowIcon(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.1f
        drawLine(color, Offset(w * 0.82f, h * 0.5f), Offset(w * 0.22f, h * 0.5f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.46f, h * 0.24f), Offset(w * 0.20f, h * 0.5f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.46f, h * 0.76f), Offset(w * 0.20f, h * 0.5f), sw, StrokeCap.Round)
    }
}

@Composable
fun MusicNoteIcon(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val sw = w * 0.1f
        drawCircle(color = color, radius = w * 0.16f, center = Offset(w * 0.36f, h * 0.74f))
        drawLine(color, Offset(w * 0.50f, h * 0.72f), Offset(w * 0.50f, h * 0.20f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.22f), Offset(w * 0.78f, h * 0.30f), sw * 1.3f, StrokeCap.Round)
    }
}

@Composable
fun BurnInIcon(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.20f, h * 0.12f),
            size = Size(w * 0.46f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.10f),
            style = stroke
        )
        drawCircle(color = color, radius = w * 0.18f, center = Offset(w * 0.70f, h * 0.72f), style = stroke)
        drawLine(color, Offset(w * 0.70f, h * 0.62f), Offset(w * 0.70f, h * 0.72f), stroke.width * 0.85f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.70f, h * 0.72f), Offset(w * 0.78f, h * 0.76f), stroke.width * 0.85f, StrokeCap.Round)
    }
}

@Composable
fun TrophyIcon(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val cup = Path().apply {
            moveTo(w * 0.28f, h * 0.18f)
            lineTo(w * 0.72f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.48f)
            quadraticTo(w * 0.50f, h * 0.66f, w * 0.32f, h * 0.48f)
            close()
        }
        drawPath(cup, color = color, style = stroke)
        drawLine(color, Offset(w * 0.50f, h * 0.59f), Offset(w * 0.50f, h * 0.80f), stroke.width, StrokeCap.Round)
        drawLine(color, Offset(w * 0.32f, h * 0.82f), Offset(w * 0.68f, h * 0.82f), stroke.width, StrokeCap.Round)
        // Handles
        drawArc(color, 90f, 180f, false, Offset(w * 0.14f, h * 0.24f), Size(w * 0.16f, h * 0.22f), style = stroke)
        drawArc(color, -90f, 180f, false, Offset(w * 0.70f, h * 0.24f), Size(w * 0.16f, h * 0.22f), style = stroke)
    }
}

@Composable
fun GalleryWallpaperIcon(color: Color, size: Dp = 28.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.12f, h * 0.15f),
            size = Size(w * 0.76f, h * 0.70f),
            cornerRadius = CornerRadius(w * 0.18f),
            style = stroke
        )
        drawCircle(
            color = color,
            radius = w * 0.08f,
            center = Offset(w * 0.34f, h * 0.38f),
            style = Stroke(width = w * 0.065f)
        )
        val wave = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.42f, h * 0.56f)
            lineTo(w * 0.60f, h * 0.68f)
            lineTo(w * 0.74f, h * 0.50f)
            lineTo(w * 0.87f, h * 0.66f)
        }
        drawPath(wave, color = color, style = stroke)
    }
}

@Composable
fun SoundCircleIcon(color: Color, size: Dp = 28.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(
            color = color,
            radius = w * 0.39f,
            center = Offset(w * 0.50f, h * 0.50f),
            style = stroke
        )
        // Minimalist music note / headphone-style 'b' emblem inside circle (matching Screenshot 3)
        drawLine(
            color = color,
            start = Offset(w * 0.42f, h * 0.28f),
            end = Offset(w * 0.42f, h * 0.63f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = color,
            radius = w * 0.12f,
            center = Offset(w * 0.52f, h * 0.60f),
            style = stroke
        )
    }
}

@Composable
fun MountainWallpaperIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        // Sun dot
        drawCircle(color = Color(0xFF38BDF8), radius = w * 0.09f, center = Offset(w * 0.70f, h * 0.22f))
        // Back mountain
        val backMtn = Path().apply {
            moveTo(w * 0.42f, h * 0.86f)
            lineTo(w * 0.68f, h * 0.34f)
            lineTo(w * 0.94f, h * 0.86f)
            close()
        }
        drawPath(backMtn, color = Color(0xFF0284C7))
        // Front glowing glass mountain
        val frontMtn = Path().apply {
            moveTo(w * 0.08f, h * 0.88f)
            lineTo(w * 0.40f, h * 0.22f)
            lineTo(w * 0.72f, h * 0.88f)
            close()
        }
        drawPath(
            frontMtn,
            brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF93C5FD)))
        )
    }
}
