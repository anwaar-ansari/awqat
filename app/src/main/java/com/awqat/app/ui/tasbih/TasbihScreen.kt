package com.awqat.app.ui.tasbih

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.awqat.app.core.model.AwqatWindow
import com.awqat.app.ui.components.Kicker
import com.awqat.app.ui.components.Sparkles
import com.awqat.app.ui.theme.DisplaySerif
import com.awqat.app.ui.theme.HeroCream
import com.awqat.app.ui.theme.SkyBackdrop

private val TasbihGold = Color(0xFFF1D18A)

/**
 * Digital tasbih on a night-sky backdrop: a large tap ring drawn around a
 * serif counter, with 33 / 100 / free targets and gentle round counting.
 * Nothing is recorded or scored; counts stay on this device only.
 */
@Composable
fun TasbihScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    var target: Int? by rememberSaveable { mutableStateOf(33) }
    var count by rememberSaveable { mutableStateOf(0) }
    var rounds by rememberSaveable { mutableStateOf(0) }
    val haptics = LocalHapticFeedback.current

    fun bump() {
        val t = target
        if (t != null && count + 1 >= t) {
            count = 0
            rounds += 1
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            count += 1
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    val fraction = if (target == null) 0f else count.toFloat() / target!!.toFloat()
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 260),
        label = "tasbihRing",
    )

    SkyBackdrop(
        window = AwqatWindow.NIGHT_LAST_THIRD,
        dark = isSystemInDarkTheme(),
        modifier = modifier.fillMaxSize(),
    ) {
        Sparkles(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 78.dp, end = 22.dp)
                .size(118.dp),
            color = TasbihGold.copy(alpha = 0.55f),
            secondary = HeroCream.copy(alpha = 0.28f),
        )
        Column(Modifier.fillMaxSize().padding(horizontal = 22.dp)) {
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = HeroCream.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, HeroCream.copy(alpha = 0.2f)),
                    modifier = Modifier.size(48.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = HeroCream,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column(Modifier.padding(start = 14.dp)) {
                    Kicker("Remembrance", color = TasbihGold)
                    Text("Tasbih", style = MaterialThemeTypographyTitleLarge, color = HeroCream)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TargetPill("33", selected = target == 33) { target = 33; count = 0; rounds = 0 }
                    TargetPill("100", selected = target == 100) { target = 100; count = 0; rounds = 0 }
                    TargetPill("Free", selected = target == null) { target = null; count = 0; rounds = 0 }
                }

                Spacer(Modifier.height(36.dp))

                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.size(276.dp)) {
                        val stroke = 5.dp.toPx()
                        val inset = stroke / 2f
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        drawArc(
                            color = HeroCream.copy(alpha = 0.14f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        if (animatedFraction > 0.001f) {
                            drawArc(
                                color = TasbihGold,
                                startAngle = -90f,
                                sweepAngle = 360f * animatedFraction,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = arcSize,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                            )
                        }
                    }
                    Surface(
                        onClick = { bump() },
                        shape = CircleShape,
                        color = HeroCream.copy(alpha = 0.07f),
                        border = BorderStroke(1.dp, HeroCream.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .size(214.dp)
                            .semantics {
                                contentDescription = "Tasbih counter. Current count $count." +
                                    if (target != null) " Target $target." else ""
                            },
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = count.toString(),
                                    style = TextStyle(
                                        fontFamily = DisplaySerif,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 92.sp,
                                        lineHeight = 96.sp,
                                        color = HeroCream,
                                    ),
                                )
                                Text(
                                    text = target?.let { "of $it" } ?: "tap to count",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.4.sp),
                                    color = HeroCream.copy(alpha = 0.7f),
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(30.dp))

                if (target != null) {
                    Text(
                        "✦   Rounds completed · $rounds",
                        style = androidx.compose.material3.MaterialTheme.typography.titleSmall,
                        color = HeroCream.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.height(6.dp))
                }
                Text(
                    "Tap the circle to count. Counts stay on this device only.",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = HeroCream.copy(alpha = 0.62f),
                )
                Spacer(Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        count = 0
                        rounds = 0
                    },
                    enabled = count > 0 || rounds > 0,
                ) {
                    Text(
                        "Reset",
                        color = if (count > 0 || rounds > 0) TasbihGold else HeroCream.copy(alpha = 0.35f),
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TargetPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) TasbihGold else HeroCream.copy(alpha = 0.08f),
        contentColor = if (selected) Color(0xFF2A1B10) else HeroCream,
        border = if (selected) null else BorderStroke(1.dp, HeroCream.copy(alpha = 0.18f)),
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 11.dp),
            style = androidx.compose.material3.MaterialTheme.typography.labelLarge,
        )
    }
}

private val MaterialThemeTypographyTitleLarge: TextStyle
    @Composable get() = androidx.compose.material3.MaterialTheme.typography.titleLarge.copy(
        fontSize = 26.sp,
        color = HeroCream,
    )
