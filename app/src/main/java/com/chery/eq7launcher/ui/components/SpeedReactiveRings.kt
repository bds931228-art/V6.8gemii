package com.chery.eq7launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.chery.eq7launcher.ui.theme.AlertAmber
import com.chery.eq7launcher.ui.theme.AlertRed
import kotlin.math.max

/**
 * الحلقات الضوئية / النوابض المتفاعلة مع السرعة لجميع الثيمات الأربعة.
 * تزداد سرعة النبض وشدته مع السرعة الفعلية، وتومض باللون التحذيري فور تجاوز الحد المقرر.
 */
@Composable
fun SpeedReactiveRings(
    speedKmh: Float,
    isOverSpeed: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    ringCount: Int = 3
) {
    val speedFactor = (speedKmh / 180f).coerceIn(0f, 1f)
    val pulseDuration = max(280, (1400 - (speedFactor * 950)).toInt())

    val infinite = rememberInfiniteTransition(label = "rings_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isOverSpeed) 260 else pulseDuration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val ringColor by animateColorAsState(
        targetValue = when {
            isOverSpeed && pulse > 0.65f -> AlertRed
            isOverSpeed -> AlertAmber
            else -> accentColor
        },
        animationSpec = tween(160),
        label = "ring_color"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.62f
        val baseRx = size.width * 0.36f
        val baseRy = size.height * 0.14f

        for (i in 0 until ringCount) {
            val scale = 1f + i * 0.22f
            val alpha = ((0.65f - i * 0.18f) * (0.45f + 0.55f * pulse)).coerceIn(0.08f, 0.95f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(ringColor.copy(alpha = alpha), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = baseRx * scale
                ),
                topLeft = Offset(cx - baseRx * scale, cy - baseRy * scale),
                size = Size(baseRx * 2f * scale, baseRy * 2f * scale),
                style = Stroke(width = if (isOverSpeed) 5f else 3f + speedFactor * 2f)
            )
        }
    }
}
