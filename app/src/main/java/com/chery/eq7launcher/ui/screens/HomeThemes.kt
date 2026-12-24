package com.chery.eq7launcher.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.model.AppStrings
import com.chery.eq7launcher.model.LauncherState
import com.chery.eq7launcher.model.LauncherTheme
import com.chery.eq7launcher.ui.components.*
import com.chery.eq7launcher.ui.theme.*

@Composable
fun HomeThemeStage(
    state: LauncherState,
    onSelectCity: (String) -> Unit,
    onOpenColorPicker: () -> Unit
) {
    val context = LocalContext.current
    var cityMenuOpen by remember { mutableStateOf(false) }

    val customBitmap = remember(state.customWallpaperUri) {
        state.customWallpaperUri?.let { uriStr ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                    BitmapFactory.decodeStream(it)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    val isLight = state.theme == LauncherTheme.CLASSIC && customBitmap == null
    val textCol = if (isLight) Color(0xFF0E1B26) else Color.White

    Box(modifier = Modifier.fillMaxSize()) {
        // 1) Custom Wallpaper or Theme-matched visual backdrop
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        } else {
            when (state.theme) {
                LauncherTheme.SPATIAL -> SpatialMapBackdrop(state.accentColor)
                LauncherTheme.DIAGONAL -> DiagonalMapBackdrop(state.accentColor)
                LauncherTheme.HORIZON -> HorizonObsidianBackdrop(state.accentColor)
                LauncherTheme.CLASSIC -> ClassicPearlBackdrop(state.accentColor)
            }
        }

        // 2) Speed-reactive rings behind car across ALL 4 themes
        SpeedReactiveRings(
            speedKmh = state.speedKmh,
            isOverSpeed = state.isOverSpeed,
            accentColor = state.accentColor
        )

        // 3) Official Car Image (0.44f in Spatial & Diagonal, 0.56f in Horizon, 0.48f in Classic)
        val carFraction = when (state.theme) {
            LauncherTheme.SPATIAL, LauncherTheme.DIAGONAL -> 0.44f
            LauncherTheme.HORIZON -> 0.56f
            LauncherTheme.CLASSIC -> 0.48f
        }
        Image(
            painter = painterResource(state.carColor.drawableRes),
            contentDescription = "Chery eQ7",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth(carFraction)
                .align(Alignment.BottomCenter)
                .padding(bottom = if (state.theme == LauncherTheme.HORIZON) 26.dp else 18.dp)
        )

        // 4) Theme-specific gauges & telemetry cards
        when (state.theme) {
            LauncherTheme.HORIZON -> {
                HorizonSpeedArcGauge(
                    speedKmh = state.speedKmh,
                    isOverSpeed = state.isOverSpeed,
                    accentColor = state.accentColor,
                    modifier = Modifier.align(Alignment.CenterStart)
                )
                HorizonPowerArcGauge(
                    powerKw = state.powerKw,
                    accentColor = state.accentColor,
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
            }
            LauncherTheme.SPATIAL, LauncherTheme.DIAGONAL -> {
                Eq7GlassCard(
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 28.dp),
                    accentGlow = if (state.isOverSpeed) AlertRed else state.accentColor,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        "${state.speedKmh.toInt()}",
                        color = if (state.isOverSpeed) AlertRed else Color.White,
                        fontFamily = OutfitFont,
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("km/h • ${state.driveMode.label}", color = state.accentColor, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Eq7GlassCard(
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 28.dp),
                    accentGlow = if (state.powerKw < 0) RegenGreen else state.accentColor,
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Text(
                        "${if (state.powerKw > 0) "+" else ""}${state.powerKw.toInt()}",
                        color = if (state.powerKw < 0) RegenGreen else state.accentColor,
                        fontFamily = OutfitFont,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("kW", color = TextSecondary, fontFamily = OutfitFont, fontSize = 12.sp)
                }
            }
            LauncherTheme.CLASSIC -> {
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 34.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassLight)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        "${state.speedKmh.toInt()}",
                        color = if (state.isOverSpeed) AlertRed else Color(0xFF0E1B26),
                        fontFamily = OutfitFont,
                        fontSize = 58.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("km/h • ${state.driveMode.label}", color = Color(0xFF1F7FA8), fontFamily = OutfitFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 34.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(GlassLight)
                        .border(1.dp, GlassBorderDark, RoundedCornerShape(20.dp))
                        .padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "${if (state.powerKw > 0) "+" else ""}${state.powerKw.toInt()}",
                        color = if (state.powerKw < 0) Color(0xFF0F9D6E) else Color(0xFF0E1B26),
                        fontFamily = OutfitFont,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text("kW", color = Color(0xFF566B7D), fontFamily = OutfitFont, fontSize = 12.sp)
                }
            }
        }

        // 5) City selector via ⋮ icon at top-right
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 10.dp, end = 24.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isLight) GlassLight else GlassDark)
                    .border(1.dp, if (isLight) GlassBorderDark else GlassBorder, RoundedCornerShape(14.dp))
                    .clickable { cityMenuOpen = true }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(state.selectedCity, color = textCol, fontFamily = IbmArabicFont, fontSize = 12.sp)
                Spacer(Modifier.width(6.dp))
                Text("⋮", color = state.accentColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            DropdownMenu(expanded = cityMenuOpen, onDismissRequest = { cityMenuOpen = false }) {
                AppStrings.cities(state.isEnglish).forEach { city ->
                    DropdownMenuItem(
                        text = { Text(city, fontFamily = IbmArabicFont) },
                        onClick = { onSelectCity(city); cityMenuOpen = false }
                    )
                }
            }
        }

        // 6) Single Color Picker icon button (Theme Accent only)
        ThemeColorIconButton(
            accentColor = state.accentColor,
            isLight = isLight,
            onClick = onOpenColorPicker,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 22.dp)
        )
    }
}

@Composable
private fun BoxScope.SpatialMapBackdrop(accent: Color) {
    // Matches mockup_0.png: Deep ocean-cyan 3D map with luminous navigation route & perspective grid
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF050F18), Color(0xFF102C3B), Color(0xFF061019)))))
    Canvas(Modifier.fillMaxSize()) {
        val horizonY = size.height * 0.48f
        // Perspective road grid
        for (i in 1..7) {
            val t = i / 7f
            val y = horizonY * (t * t)
            drawLine(accent.copy(alpha = 0.14f + t * 0.08f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1.3f)
        }
        for (i in -6..6) {
            val topX = size.width * 0.5f + i * (size.width * 0.065f)
            val botX = size.width * 0.5f + i * (size.width * 0.24f)
            drawLine(accent.copy(alpha = 0.13f), Offset(topX, 0f), Offset(botX, horizonY), strokeWidth = 1.2f)
        }
        // Subtle 3D building blocks along map horizon
        val blocks = listOf(0.12f to 26f, 0.20f to 38f, 0.31f to 22f, 0.68f to 30f, 0.77f to 42f, 0.86f to 24f)
        blocks.forEach { (xf, bh) ->
            drawRect(
                color = Color(0xFF193C4E).copy(alpha = 0.55f),
                topLeft = Offset(size.width * xf, horizonY * 0.42f - bh),
                size = Size(size.width * 0.055f, bh)
            )
        }
        // Luminous cyan navigation route curve
        val route = Path().apply {
            moveTo(size.width * 0.50f, horizonY)
            cubicTo(size.width * 0.50f, horizonY * 0.65f, size.width * 0.44f, horizonY * 0.35f, size.width * 0.56f, 0f)
        }
        drawPath(route, color = accent.copy(alpha = 0.25f), style = Stroke(width = 16f, cap = StrokeCap.Round))
        drawPath(route, color = accent.copy(alpha = 0.90f), style = Stroke(width = 4.5f, cap = StrokeCap.Round))
    }
    Box(
        Modifier.fillMaxWidth().fillMaxHeight(0.56f).align(Alignment.BottomCenter)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC061019), Color(0xF5050E18))))
    )
}

@Composable
private fun DiagonalMapBackdrop(accent: Color) {
    // Matches mockup_3.png: Dynamic diagonal split between 3D dark teal map and lower angled deck
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF1D2D39), Color(0xFF1E3645), Color(0xFF111C26)))))
    Canvas(Modifier.fillMaxSize()) {
        // Upper map road network lines
        for (i in 0..8) {
            val y = size.height * 0.06f * i
            drawLine(accent.copy(alpha = 0.14f), Offset(0f, y), Offset(size.width, y - 40f), strokeWidth = 1.2f)
        }
        // Luminous route line in upper map
        val route = Path().apply {
            moveTo(size.width * 0.28f, size.height * 0.42f)
            lineTo(size.width * 0.54f, size.height * 0.22f)
            lineTo(size.width * 0.72f, 0f)
        }
        drawPath(route, color = accent.copy(alpha = 0.26f), style = Stroke(width = 14f, cap = StrokeCap.Round))
        drawPath(route, color = accent, style = Stroke(width = 4f, cap = StrokeCap.Round))

        // Sharp diagonal lower deck
        val diag = Path().apply {
            moveTo(0f, size.height * 0.54f)
            lineTo(size.width, size.height * 0.26f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(diag, brush = Brush.verticalGradient(listOf(Color(0xD90E1A24), Color(0xF5070E14))))
        // Glowing diagonal divider line
        drawLine(accent.copy(alpha = 0.25f), Offset(0f, size.height * 0.54f), Offset(size.width, size.height * 0.26f), strokeWidth = 10f)
        drawLine(accent.copy(alpha = 0.85f), Offset(0f, size.height * 0.54f), Offset(size.width, size.height * 0.26f), strokeWidth = 2.5f)
    }
}

@Composable
private fun BoxScope.HorizonObsidianBackdrop(accent: Color) {
    // Matches mockup_7.png: Obsidian dark sky with warm subtle metallic horizon glow & deep smooth deck fade
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF1A2026), Color(0xFF232524), Color(0xFF060A13)))))
    Canvas(Modifier.fillMaxSize()) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.22f), Color(0x33846C3C), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.52f),
                radius = size.width * 0.45f
            ),
            topLeft = Offset(size.width * 0.05f, size.height * 0.25f),
            size = Size(size.width * 0.90f, size.height * 0.54f)
        )
    }
    Box(
        Modifier.fillMaxWidth().fillMaxHeight(0.58f).align(Alignment.BottomCenter)
            .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xB8060A13), Color(0xF8060A13))))
    )
}

@Composable
private fun ClassicPearlBackdrop(accent: Color) {
    // Matches mockup_1.png: Bright pearl-white / ice-blue studio floor with subtle horizon shadow
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFFF2F5F9), Color(0xFFDFE7EE), Color(0xFFECF0F4)))))
    Canvas(Modifier.fillMaxSize()) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x3354B4E4), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.66f),
                radius = size.width * 0.36f
            ),
            topLeft = Offset(size.width * 0.14f, size.height * 0.50f),
            size = Size(size.width * 0.72f, size.height * 0.32f)
        )
    }
}
