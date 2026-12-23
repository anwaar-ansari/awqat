package com.awqat.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Awqat's signature sparkle motif: thin four- and eight-point stars, inspired
 * by the starburst ornaments of the editorial sites in our reference study.
 */
internal fun starPath(center: Offset, outer: Float, inner: Float, lobes: Int): Path {
    val path = Path()
    val count = lobes * 2
    for (i in 0 until count) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + i * PI / lobes
        val x = center.x + (radius * cos(angle)).toFloat()
        val y = center.y + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

/** A small constellation of sparkles; scales to whatever size the modifier gives. */
@Composable
fun Sparkles(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.tertiary,
    secondary: Color = color.copy(alpha = 0.55f),
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val s = min(w, h)
        fun star(fx: Float, fy: Float, radius: Float, lobes: Int, tint: Color) {
            drawPath(
                path = starPath(Offset(w * fx, h * fy), s * radius, s * radius * 0.17f, lobes),
                color = tint,
            )
        }
        star(0.70f, 0.28f, 0.27f, 8, color)
        star(0.26f, 0.44f, 0.15f, 4, secondary)
        star(0.86f, 0.66f, 0.10f, 4, color.copy(alpha = 0.85f))
        star(0.42f, 0.82f, 0.08f, 8, secondary)
        star(0.16f, 0.14f, 0.055f, 4, secondary)
    }
}

/** Renders the same sparkle path into an Android Canvas (share card PNG). */
internal fun drawAndroidSparkle(
    canvas: android.graphics.Canvas,
    cx: Float,
    cy: Float,
    outer: Float,
    inner: Float,
    lobes: Int,
    paint: android.graphics.Paint,
) {
    val path = android.graphics.Path()
    val count = lobes * 2
    for (i in 0 until count) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + i * PI / lobes
        val x = cx + (radius * cos(angle)).toFloat()
        val y = cy + (radius * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    canvas.drawPath(path, paint)
}
