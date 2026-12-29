package com.irvingguerra.litedash

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

// Coordinates refer to the original 960 x 640 ix35_hero artwork; no second photograph
// or body change. Draw in the exact same centered Fit rectangle as the Image.
private val LedWhite = Color(0xFFF9FDFF)
private val LedGlow = Color(0xFFD8EDFF)

@Composable
internal fun Ix35HeadlampGlow(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val factor = minOf(size.width / 960f, size.height / 640f)
        if (factor <= 0f) return@Canvas
        val left = (size.width - 960f * factor) / 2f
        val top = (size.height - 640f * factor) / 2f
        withTransform({
            translate(left, top)
            scale(factor, factor, pivot = Offset.Zero)
        }) {
            // Near headlamp: white LED eyebrow follows the upper edge of the lens.
            val nearStrip = Path().apply {
                moveTo(375f, 301f)
                cubicTo(419f, 280f, 479f, 265f, 530f, 253f)
            }
            val farStrip = Path().apply {
                moveTo(51f, 290f)
                quadraticTo(64f, 267f, 77f, 263f)
            }
            ledStrip(nearStrip, 5.4f)
            ledStrip(farStrip, 3.6f)
            // Both projector cores have a restrained neutral-white bloom.
            projector(Offset(469f, 288f), 14f, 31f)
            projector(Offset(65f, 291f), 7.5f, 18f)

            // Fill only the original fog lenses, leaving the trim and bumper untouched.
            val nearFog = Path().apply {
                moveTo(389f, 416f)
                cubicTo(405f, 409f, 435f, 404f, 448f, 407f)
                quadraticTo(457f, 409f, 461f, 429f)
                cubicTo(450f, 435f, 416f, 434f, 404f, 430f)
                quadraticTo(394f, 425f, 389f, 416f)
                close()
            }
            val farFog = Path().apply {
                moveTo(33f, 402f)
                quadraticTo(39f, 398f, 48f, 403f)
                lineTo(61f, 410f)
                quadraticTo(56f, 423f, 46f, 426f)
                quadraticTo(36f, 425f, 33f, 418f)
                close()
            }
            fog(nearFog, Offset(428f, 420f), 46f)
            fog(farFog, Offset(46f, 414f), 25f)
        }
    }
}

private fun DrawScope.ledStrip(path: Path, width: Float) {
    for ((w, a) in listOf(3f to 0.10f, 1.8f to 0.25f, 1f to 1f)) {
        drawPath(path, if (a == 1f) LedWhite else LedGlow.copy(alpha = a),
            style = Stroke(width * w, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.projector(center: Offset, lensRadius: Float, haloRadius: Float) {
    drawCircle(Brush.radialGradient(0f to LedWhite.copy(alpha = 0.85f),
        0.42f to LedGlow.copy(alpha = 0.30f), 1f to Color.Transparent,
        center = center, radius = haloRadius), haloRadius, center)
    drawCircle(Brush.radialGradient(0f to Color.White, 0.65f to LedWhite,
        1f to LedGlow.copy(alpha = 0.65f), center = center, radius = lensRadius), lensRadius, center)
}

private fun DrawScope.fog(path: Path, center: Offset, radius: Float) {
    drawCircle(Brush.radialGradient(0f to LedGlow.copy(alpha = 0.55f),
        0.48f to LedGlow.copy(alpha = 0.15f), 1f to Color.Transparent,
        center = center, radius = radius), radius, center)
    drawPath(path, LedGlow.copy(alpha = 0.18f), style = Stroke(6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, Brush.radialGradient(0f to Color.White, 0.68f to LedWhite,
        1f to LedGlow, center = center, radius = radius))
}
