package com.chery.eq7launcher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.ui.theme.*

@Composable
fun Eq7GlassCard(
    modifier: Modifier = Modifier,
    accentGlow: Color? = null,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val borderBrush = if (accentGlow != null) {
        Brush.verticalGradient(
            listOf(accentGlow.copy(alpha = 0.65f), Color.White.copy(alpha = 0.14f), accentGlow.copy(alpha = 0.28f))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
        )
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xD9162533), Color(0xE60B141D))
                )
            )
            .border(1.dp, borderBrush, RoundedCornerShape(cornerRadius))
            .padding(contentPadding),
        content = content
    )
}

@Composable
fun Eq7GlowingSlider(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    trackHeight: Dp = 10.dp
) {
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .pointerInput(valueRange) {
                detectTapGestures { offset ->
                    val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * span)
                }
            }
            .pointerInput(valueRange) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    val frac = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(valueRange.start + frac * span)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(28.dp)) {
            val cy = size.height / 2f
            val th = trackHeight.toPx()
            val cr = CornerRadius(th / 2f, th / 2f)
            val fillW = (size.width * fraction).coerceAtLeast(th)

            // Background frosted track
            drawRoundRect(
                color = Color.White.copy(alpha = 0.12f),
                topLeft = Offset(0f, cy - th / 2f),
                size = Size(size.width, th),
                cornerRadius = cr
            )
            // Soft outer glow under active bar
            drawRoundRect(
                color = accentColor.copy(alpha = 0.28f),
                topLeft = Offset(0f, cy - th * 0.85f),
                size = Size(fillW, th * 1.7f),
                cornerRadius = CornerRadius(th, th)
            )
            // Glowing gradient fill
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    listOf(accentColor.copy(alpha = 0.65f), accentColor)
                ),
                topLeft = Offset(0f, cy - th / 2f),
                size = Size(fillW, th),
                cornerRadius = cr
            )
            // Luminous thumb
            val thumbX = (size.width * fraction).coerceIn(th * 0.6f, size.width - th * 0.6f)
            drawCircle(color = accentColor.copy(alpha = 0.35f), radius = th * 1.15f, center = Offset(thumbX, cy))
            drawCircle(color = Color.White, radius = th * 0.68f, center = Offset(thumbX, cy))
        }
    }
}

@Composable
fun Eq7PillSwitch(
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.16f),
        animationSpec = tween(180),
        label = "sw_bg"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(180),
        label = "sw_off"
    )
    Box(
        modifier = Modifier
            .width(46.dp)
            .height(26.dp)
            .clip(CircleShape)
            .background(bg)
            .border(1.dp, if (checked) accentColor else GlassBorder, CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}

@Composable
fun Eq7IconToggleTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderCol = if (active) accentColor else Color.White.copy(alpha = 0.16f)
    val bgBrush = if (active) {
        Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.28f), accentColor.copy(alpha = 0.10f)))
    } else {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.03f)))
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgBrush)
            .border(1.dp, borderCol, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accentColor else Color.White.copy(alpha = 0.78f),
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.85f),
            fontFamily = IbmArabicFont,
            fontSize = 11.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
