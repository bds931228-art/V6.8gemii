package com.chery.eq7launcher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.R
import com.chery.eq7launcher.model.ActivePanel
import com.chery.eq7launcher.model.LauncherState
import com.chery.eq7launcher.model.LauncherTheme
import com.chery.eq7launcher.model.SubPage
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TopStatusBar(
    state: LauncherState,
    onToggleLang: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(15_000L)
        }
    }
    val timeStr = remember(now) { SimpleDateFormat("HH:mm", Locale.US).format(now) }
    val dateStr = remember(now, state.isEnglish) {
        val loc = if (state.isEnglish) Locale.US else Locale("ar")
        SimpleDateFormat("EEE dd", loc).format(now).uppercase()
    }

    val isLight = state.subPage == SubPage.HOME &&
        state.theme == LauncherTheme.CLASSIC &&
        state.customWallpaperUri == null
    val fg = if (isLight) Color(0xFF0E1B26) else Color.White
    val fgSub = if (isLight) Color(0xFF475B6D) else TextSecondary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f))
                    .clickable { onToggleLang() }
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (state.isEnglish) "AR" else "EN",
                    color = fg,
                    fontFamily = OutfitFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Icon(Icons.Default.Bluetooth, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Icon(Icons.Default.Wifi, contentDescription = null, tint = fg, modifier = Modifier.size(16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.10f))
                    .border(1.dp, if (isLight) GlassBorderDark else Color.White.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                    .clickable { onOpenStatus() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Icon(Icons.Default.BatteryChargingFull, contentDescription = null, tint = state.accentColor, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("${state.batteryPercent}% • ${state.displayedRangeKm} km", color = fg, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Text("☀ ${state.outsideTempC}°C", color = fg, fontFamily = OutfitFont, fontSize = 12.sp)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(timeStr, color = fg, fontFamily = OutfitFont, fontSize = 21.sp, fontWeight = FontWeight.Bold)
            Text(dateStr, color = fgSub, fontFamily = IbmArabicFont, fontSize = 10.sp)
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, state.accentColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                    .background(state.accentColor.copy(alpha = 0.18f))
                    .clickable { onCycleTheme() }
                    .padding(horizontal = 13.dp, vertical = 4.dp)
            ) {
                Text(
                    if (state.isEnglish) state.theme.titleEn else state.theme.titleAr,
                    color = fg,
                    fontFamily = CairoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text("CHERY eQ7", color = fg, fontFamily = OutfitFont, fontSize = 16.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun BottomGlassDock(
    state: LauncherState,
    onSelectPage: (SubPage) -> Unit,
    onOpenPanel: (ActivePanel) -> Unit,
    onToggleMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = state.subPage == SubPage.HOME &&
        state.theme == LauncherTheme.CLASSIC &&
        state.customWallpaperUri == null
    val fg = if (isLight) Color(0xFF0E1B26) else Color.White
    val dockBg = if (isLight) {
        Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xD8E2EBF2)))
    } else {
        Brush.verticalGradient(listOf(Color(0xD9152330), Color(0xEB08111A)))
    }
    val dockBorder = if (isLight) GlassBorderDark else GlassBorder

    Row(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(dockBg)
            .border(1.dp, dockBorder, RoundedCornerShape(24.dp))
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            Icons.Default.Home,
            contentDescription = "Home",
            tint = if (state.subPage == SubPage.HOME && state.activePanel == ActivePanel.NONE) state.accentColor else fg,
            modifier = Modifier.size(24.dp).clickable { onSelectPage(SubPage.HOME) }
        )
        Icon(
            painter = painterResource(R.drawable.ic_fan),
            contentDescription = "AC",
            tint = if (state.activePanel == ActivePanel.CLIMATE) state.accentColor else fg,
            modifier = Modifier.size(24.dp).clickable { onOpenPanel(ActivePanel.CLIMATE) }
        )
        Icon(
            Icons.Default.DirectionsCar,
            contentDescription = "Vehicle",
            tint = if (state.activePanel == ActivePanel.VEHICLE_STATUS) state.accentColor else fg,
            modifier = Modifier.size(24.dp).clickable { onOpenPanel(ActivePanel.VEHICLE_STATUS) }
        )
        Icon(
            Icons.Default.Settings,
            contentDescription = "Settings",
            tint = if (state.activePanel == ActivePanel.SETTINGS) state.accentColor else fg,
            modifier = Modifier.size(24.dp).clickable { onOpenPanel(ActivePanel.SETTINGS) }
        )
        Box(modifier = Modifier.width(1.dp).height(26.dp).background(dockBorder))
        Text("Chery eQ7 Drive Mix • Bluetooth", color = fg, fontFamily = OutfitFont, fontSize = 12.sp)
        Icon(
            if (state.mediaPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = "Play/Pause",
            tint = state.accentColor,
            modifier = Modifier.size(24.dp).clickable { onToggleMedia() }
        )
        Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = fg, modifier = Modifier.size(22.dp))
        Box(modifier = Modifier.width(1.dp).height(26.dp).background(dockBorder))
        Icon(
            Icons.Default.Apps,
            contentDescription = "Apps",
            tint = if (state.subPage == SubPage.APPS) state.accentColor else fg,
            modifier = Modifier.size(24.dp).clickable { onSelectPage(SubPage.APPS) }
        )
    }
}

@Composable
fun ThemeColorIconButton(
    accentColor: Color,
    isLight: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(if (isLight) GlassLight else GlassDark)
            .border(1.5.dp, accentColor.copy(alpha = 0.75f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_palette_btn),
            contentDescription = "Color",
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
    }
}
