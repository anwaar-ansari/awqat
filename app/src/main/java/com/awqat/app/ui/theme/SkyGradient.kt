package com.awqat.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.awqat.app.core.model.AwqatWindow
import kotlin.random.Random

/**
 * Hero sky for a timeline window: a three-stop editorial gradient plus a
 * soft sun / crescent / stars drawn over it. Night windows keep their deep
 * sky in both light and dark themes so the "now" header always reads like
 * a piece of the day itself.
 */
data class SkySpec(
    val colors: List<Color>,
    val lightText: Boolean,
    val night: Boolean,
    val glow: Color,
)

fun skySpecFor(window: AwqatWindow, dark: Boolean): SkySpec = when (window) {
    AwqatWindow.WAKING ->
        if (dark) SkySpec(listOf(Color(0xFF3D2638), Color(0xFF2A1B29), Color(0xFF1B131B)), true, false, Color(0x66FFC58A))
        else SkySpec(listOf(Color(0xFFF6C3A1), Color(0xFFF8DCC4), Color(0xFFFDF3E3)), false, false, Color(0x99FFE0B8))
    AwqatWindow.NIGHT_LAST_THIRD ->
        if (dark) SkySpec(listOf(Color(0xFF080D1C), Color(0xFF111A32), Color(0xFF1B2745)), true, true, Color(0x557B96D9))
        else SkySpec(listOf(Color(0xFF0F1930), Color(0xFF1D2848), Color(0xFF2B3658)), true, true, Color(0x557B96D9))
    AwqatWindow.FAJR_MORNING ->
        if (dark) SkySpec(listOf(Color(0xFF432636), Color(0xFF2D1C28), Color(0xFF1D151C)), true, false, Color(0x66FFB89B))
        else SkySpec(listOf(Color(0xFFEFB2A0), Color(0xFFF5D3BE), Color(0xFFFCF0E2)), false, false, Color(0x99FFD0B0))
    AwqatWindow.DUHA_DAYWORK ->
        if (dark) SkySpec(listOf(Color(0xFF25363C), Color(0xFF1C2629), Color(0xFF161311)), true, false, Color(0x55FFD98A))
        else SkySpec(listOf(Color(0xFFB3CFD0), Color(0xFFE6E2CE), Color(0xFFFCF4E4)), false, false, Color(0x99FFE3A0))
    AwqatWindow.DHUHR_MEALS ->
        if (dark) SkySpec(listOf(Color(0xFF27383F), Color(0xFF1D262B), Color(0xFF171310)), true, false, Color(0x55FFE08A))
        else SkySpec(listOf(Color(0xFF8EB8C9), Color(0xFFCFE0DB), Color(0xFFF9F0DC)), false, false, Color(0x99FFF0C0))
    AwqatWindow.ASR_EVENING ->
        if (dark) SkySpec(listOf(Color(0xFF4B3520), Color(0xFF332515), Color(0xFF1F1711)), true, false, Color(0x66FFC46B))
        else SkySpec(listOf(Color(0xFFEFC670), Color(0xFFF3D9A4), Color(0xFFFCF1DE)), false, false, Color(0x99FFD884))
    AwqatWindow.MAGHRIB_HOME ->
        if (dark) SkySpec(listOf(Color(0xFF5A2E24), Color(0xFF3B1F1B), Color(0xFF211413)), true, false, Color(0x66FF9E73))
        else SkySpec(listOf(Color(0xFFDB8A64), Color(0xFFEEB690), Color(0xFFFBE6D2)), false, false, Color(0x99FFB28A))
    AwqatWindow.ISHA_SLEEP ->
        if (dark) SkySpec(listOf(Color(0xFF080E1C), Color(0xFF111930), Color(0xFF1B2540)), true, true, Color(0x557B96D9))
        else SkySpec(listOf(Color(0xFF0E1830), Color(0xFF1C2745), Color(0xFF2B3557)), true, true, Color(0x557B96D9))
    AwqatWindow.NONE ->
        if (dark) SkySpec(listOf(Color(0xFF2A2113), Color(0xFF1E160A), Color(0xFF150E05)), true, false, Color(0x55FFD98A))
        else SkySpec(listOf(Color(0xFFE7D7BD), Color(0xFFF4EAD7), Color(0xFFFDF6E9)), false, false, Color(0x99FFE3A0))
}

@Composable
fun SkyBackdrop(
    window: AwqatWindow,
    dark: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val spec = remember(window, dark) { skySpecFor(window, dark) }
    Box(modifier.background(Brush.verticalGradient(spec.colors))) {
        Canvas(Modifier.matchParentSize()) { drawCelestial(window, spec) }
        content()
    }
}

/** Convenience: the hero text colour for a window's sky. */
fun SkySpec.textColor(): Color = if (lightText) HeroCream else HeroInk

private fun DrawScope.drawCelestial(window: AwqatWindow, spec: SkySpec) {
    val w = size.width
    val h = size.height
    val bodyCenter = Offset(w * 0.80f, h * 0.34f)

    // Soft ambient glow around the celestial body.
    drawCircle(
        brush = Brush.radialGradient(listOf(spec.glow, Color.Transparent), center = bodyCenter, radius = w * 0.55f),
        radius = w * 0.55f,
        center = bodyCenter,
    )

    if (spec.night) {
        val random = Random(window.ordinal * 31 + 7)
        repeat(28) {
            val point = Offset(random.nextFloat() * w, random.nextFloat() * h * 0.74f)
            val radius = (0.6f + random.nextFloat() * 1.5f).dp.toPx()
            drawCircle(
                color = Color(0xFFFFF3D6).copy(alpha = 0.22f + random.nextFloat() * 0.55f),
                radius = radius,
                center = point,
            )
        }
    }

    // Thin orbit ring around the sun / moon.
    val ringColor = (if (spec.lightText) Color(0xFFFFF3D9) else Color(0xFF3A2413)).copy(alpha = 0.16f)
    drawCircle(color = ringColor, radius = w * 0.18f, center = bodyCenter, style = Stroke(width = 1.dp.toPx()))

    val r = w * 0.085f
    if (spec.night) {
        val outer = Path().apply { addOval(Rect(bodyCenter, r)) }
        val bite = Path().apply {
            addOval(Rect(Offset(bodyCenter.x + r * 0.46f, bodyCenter.y - r * 0.10f), r * 0.86f))
        }
        val crescent = Path()
        crescent.op(outer, bite, PathOperation.Difference)
        drawPath(crescent, Color(0xFFF9E9C8))
        drawCircle(
            color = Color(0xFFFFF3D6).copy(alpha = 0.9f),
            radius = 1.8.dp.toPx(),
            center = Offset(bodyCenter.x + r * 1.35f, bodyCenter.y - r * 0.60f),
        )
        drawCircle(
            color = Color(0xFFFFF3D6).copy(alpha = 0.55f),
            radius = 1.1.dp.toPx(),
            center = Offset(bodyCenter.x + r * 0.95f, bodyCenter.y + r * 0.85f),
        )
    } else {
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFFFFF2CE), Color(0xFFFFD98C)), center = bodyCenter, radius = r),
            radius = r,
            center = bodyCenter,
        )
        drawCircle(
            color = Color(0xFFFFF6E0).copy(alpha = 0.55f),
            radius = r * 1.75f,
            center = bodyCenter,
            style = Stroke(width = 1.dp.toPx()),
        )
    }

    // Layered soft horizon bands for an editorial landscape feel.
    val band = (if (spec.lightText) Color(0xFFFFF3D9) else Color(0xFF3A2413))
    drawOval(color = band.copy(alpha = 0.07f), topLeft = Offset(-w * 0.35f, h * 0.78f), size = Size(w * 1.1f, h * 0.75f))
    drawOval(color = band.copy(alpha = 0.08f), topLeft = Offset(w * 0.25f, h * 0.90f), size = Size(w * 1.1f, h * 0.6f))
}
