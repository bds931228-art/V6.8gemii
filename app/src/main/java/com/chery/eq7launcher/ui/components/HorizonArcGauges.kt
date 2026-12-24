package com.chery.eq7launcher.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.chery.eq7launcher.R
import com.chery.eq7launcher.ui.theme.AlertRed
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HorizonSpeedArcGauge(
    speedKmh: Float,
    isOverSpeed: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val outfitTypeface = remember {
        runCatching { ResourcesCompat.getFont(context, R.font.outfit_bold) }.getOrNull()
            ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val animatedSpeed by animateFloatAsState(
        targetValue = speedKmh.coerceIn(0f, 180f),
        animationSpec = tween(220),
        label = "horizon_speed"
    )
    val activeColor = if (isOverSpeed) AlertRed else accentColor

    Canvas(modifier = modifier.width(176.dp).fillMaxHeight()) {
        val radius = size.height * 0.72f
        val center = Offset(x = -radius * 0.56f, y = size.height * 0.50f)
        val halfSpanDeg = 28f
        val windowRange = 46f

        val paint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.LEFT
            typeface = outfitTypeface
        }

        drawArc(
            color = Color.White.copy(alpha = 0.18f),
            startAngle = -halfSpanDeg,
            sweepAngle = halfSpanDeg * 2f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
        )

        for (v in 0..180 step 2) {
            val delta = v - animatedSpeed
            if (abs(delta) > windowRange) continue
            val norm = (delta / windowRange).coerceIn(-1f, 1f)
            val fade = (1f - abs(norm) * abs(norm)).coerceIn(0f, 1f)
            val angleRad = (norm * halfSpanDeg) * (PI / 180.0)
            val isMajor = (v % 20 == 0)
            val tickLen = if (isMajor) 22f else 11f
            val rIn = radius - tickLen
            val start = Offset(center.x + (cos(angleRad) * rIn).toFloat(), center.y + (sin(angleRad) * rIn).toFloat())
            val end = Offset(center.x + (cos(angleRad) * radius).toFloat(), center.y + (sin(angleRad) * radius).toFloat())
            drawLine(
                color = (if (isMajor && abs(delta) < 10f) activeColor else Color.White).copy(alpha = fade * if (isMajor) 0.95f else 0.45f),
                start = start,
                end = end,
                strokeWidth = if (isMajor) 3.4f else 1.8f,
                cap = StrokeCap.Round
            )

            if (isMajor) {
                val rText = radius + 16f
                val tx = center.x + (cos(angleRad) * rText).toFloat()
                val ty = center.y + (sin(angleRad) * rText).toFloat() + 9f
                paint.textSize = if (abs(delta) < 10f) 34f else 25f
                paint.color = (if (abs(delta) < 10f) activeColor else Color.White).copy(alpha = fade).toArgb()
                drawContext.canvas.nativeCanvas.drawText(v.toString(), tx, ty, paint)
            }
        }

        drawLine(
            color = activeColor,
            start = Offset(center.x + radius - 30f, center.y),
            end = Offset(center.x + radius + 8f, center.y),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun HorizonPowerArcGauge(
    powerKw: Float,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val outfitTypeface = remember {
        runCatching { ResourcesCompat.getFont(context, R.font.outfit_bold) }.getOrNull()
            ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val animatedPower by animateFloatAsState(
        targetValue = powerKw.coerceIn(-99f, 150f),
        animationSpec = tween(220),
        label = "horizon_power"
    )
    val majorValues = listOf(-99, -75, -50, -25, 0, 25, 50, 75, 100, 125, 150)
    val regenColor = Color(0xFF34D399)

    Canvas(modifier = modifier.width(176.dp).fillMaxHeight()) {
        val radius = size.height * 0.72f
        val center = Offset(x = size.width + radius * 0.56f, y = size.height * 0.50f)
        val halfSpanDeg = 28f
        val windowRange = 62f

        val paint = Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.RIGHT
            typeface = outfitTypeface
        }

        drawArc(
            color = Color.White.copy(alpha = 0.18f),
            startAngle = 180f - halfSpanDeg,
            sweepAngle = halfSpanDeg * 2f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5f)
        )

        for (v in -95..150 step 5) {
            val delta = v - animatedPower
            if (abs(delta) > windowRange) continue
            val norm = (delta / windowRange).coerceIn(-1f, 1f)
            val fade = (1f - abs(norm) * abs(norm)).coerceIn(0f, 1f)
            val angleRad = (180f - norm * halfSpanDeg) * (PI / 180.0)
            val isMajor = (v % 25 == 0)
            val tickLen = if (isMajor) 22f else 10f
            val rIn = radius - tickLen
            val start = Offset(center.x + (cos(angleRad) * rIn).toFloat(), center.y + (sin(angleRad) * rIn).toFloat())
            val end = Offset(center.x + (cos(angleRad) * radius).toFloat(), center.y + (sin(angleRad) * radius).toFloat())
            val tickColor = if (v < 0) regenColor else accentColor
            drawLine(
                color = (if (isMajor) tickColor else Color.White).copy(alpha = fade * if (isMajor) 0.9f else 0.4f),
                start = start,
                end = end,
                strokeWidth = if (isMajor) 3.4f else 1.8f,
                cap = StrokeCap.Round
            )
        }

        for (v in majorValues) {
            val delta = v - animatedPower
            if (abs(delta) > windowRange) continue
            val norm = (delta / windowRange).coerceIn(-1f, 1f)
            val fade = (1f - abs(norm) * abs(norm)).coerceIn(0f, 1f)
            val angleRad = (180f - norm * halfSpanDeg) * (PI / 180.0)
            val rText = radius + 16f
            val tx = center.x + (cos(angleRad) * rText).toFloat()
            val ty = center.y + (sin(angleRad) * rText).toFloat() + 9f
            val label = if (v > 0) "+$v" else "$v"
            paint.textSize = if (abs(delta) < 12f) 32f else 24f
            val c = when {
                abs(delta) < 12f -> if (v < 0) regenColor else accentColor
                v < 0 -> regenColor
                else -> Color.White
            }
            paint.color = c.copy(alpha = fade).toArgb()
            drawContext.canvas.nativeCanvas.drawText(label, tx, ty, paint)
        }

        val ptrColor = if (animatedPower < 0f) regenColor else accentColor
        drawLine(
            color = ptrColor,
            start = Offset(center.x - radius + 30f, center.y),
            end = Offset(center.x - radius - 8f, center.y),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )
    }
}
