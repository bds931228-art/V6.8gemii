package com.chery.eq7launcher.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.chery.eq7launcher.model.AppStrings
import com.chery.eq7launcher.model.LauncherState
import com.chery.eq7launcher.model.SubPage
import com.chery.eq7launcher.ui.components.Eq7GlassCard
import com.chery.eq7launcher.ui.theme.*

private data class InstalledAppEntry(
    val packageName: String,
    val label: String,
    val icon: ImageBitmap?
)

@Composable
fun SubPagesContent(
    state: LauncherState,
    onSelectPage: (SubPage) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pm = context.packageManager

    val installedApps = remember {
        val intent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        pm.queryIntentActivities(intent, 0)
            .sortedBy { it.loadLabel(pm).toString().lowercase() }
            .map { info ->
                val bmp = runCatching {
                    info.loadIcon(pm).toBitmap(width = 112, height = 112).asImageBitmap()
                }.getOrNull()
                InstalledAppEntry(
                    packageName = info.activityInfo.packageName,
                    label = info.loadLabel(pm).toString(),
                    icon = bmp
                )
            }
    }

    Column(modifier = modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(Color(0xD9162533), Color(0xE60A131C))))
                .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            SubPage.entries.forEach { page ->
                val selected = state.subPage == page
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (selected) state.accentColor.copy(alpha = 0.24f) else Color.Transparent)
                        .border(1.dp, if (selected) state.accentColor.copy(alpha = 0.75f) else Color.Transparent, RoundedCornerShape(13.dp))
                        .clickable { onSelectPage(page) }
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (state.isEnglish) page.titleEn else page.titleAr,
                        color = if (selected) Color.White else TextSecondary,
                        fontFamily = CairoFont,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when (state.subPage) {
            SubPage.APPS -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(installedApps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier
                                .height(108.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xCC182736), Color(0xE00C1620))))
                                .border(1.dp, GlassBorder, RoundedCornerShape(18.dp))
                                .clickable {
                                    pm.getLaunchIntentForPackage(app.packageName)?.let {
                                        context.startActivity(it)
                                    }
                                }
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (app.icon != null) {
                                Image(
                                    bitmap = app.icon,
                                    contentDescription = app.label,
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(13.dp))
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            Text(
                                app.label,
                                color = Color.White,
                                fontFamily = IbmArabicFont,
                                fontSize = 12.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            SubPage.FILES -> Eq7GlassCard(modifier = Modifier.fillMaxWidth(), accentGlow = state.accentColor) {
                Text(AppStrings.tr(state.isEnglish, "مدير الملفات", "File Manager"), color = state.accentColor, fontFamily = CairoFont, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(AppStrings.tr(state.isEnglish, "استعراض خلفيات النظام المخصصة وملفات الخرائط غير المتصلة (.mbtiles) من الذاكرة أو USB.", "Browse custom wallpapers and offline maps (.mbtiles) from storage or USB."), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 14.sp)
            }
            SubPage.STORE -> Eq7GlassCard(modifier = Modifier.fillMaxWidth(), accentGlow = state.accentColor) {
                Text(AppStrings.tr(state.isEnglish, "المتجر", "Store"), color = state.accentColor, fontFamily = CairoFont, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(AppStrings.tr(state.isEnglish, "تحميل الثيمات الإضافية وحزم الأيقونات.", "Download additional themes and icon packs."), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 14.sp)
            }
            SubPage.UPDATES -> Eq7GlassCard(modifier = Modifier.fillMaxWidth(), accentGlow = state.accentColor) {
                Text(AppStrings.tr(state.isEnglish, "التحديثات", "Updates"), color = state.accentColor, fontFamily = CairoFont, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Chery eQ7 Launcher v6.8.0 • Android 9 (API 28)", color = TextSecondary, fontFamily = OutfitFont, fontSize = 14.sp)
            }
            SubPage.HOME -> Unit
        }
    }
}
