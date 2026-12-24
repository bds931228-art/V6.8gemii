package com.chery.eq7launcher.ui.panels

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.R
import com.chery.eq7launcher.model.*
import com.chery.eq7launcher.ui.components.*
import com.chery.eq7launcher.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun ControlCenterPanel(
    state: LauncherState,
    onUpdate: (LauncherState) -> Unit,
    onPickWallpaper: () -> Unit,
    onClearWallpaper: () -> Unit,
    onSaveAndApply: () -> Unit,
    onOpenScreenClean: () -> Unit,
    onClose: () -> Unit
) {
    val en = state.isEnglish
    PanelOverlayShell(title = AppStrings.tr(en, "مركز التحكم والضبط", "Control Center & Settings"), accent = state.accentColor, onClose = onClose) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            // Left Column: Car Color, Drive Mode, Wallpaper & Screen Clean
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eq7GlassCard {
                    Text(AppStrings.tr(en, "لون السيارة (ثابت عبر جميع الثيمات)", "Car Color (Consistent Across Themes)"), color = Color.White, fontFamily = CairoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CarColor.entries.forEach { carCol ->
                            val selected = state.carColor == carCol
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) state.accentColor.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                    .border(1.5.dp, if (selected) state.accentColor else GlassBorder, RoundedCornerShape(12.dp))
                                    .clickable { onUpdate(state.copy(carColor = carCol)) }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(Modifier.size(14.dp).clip(CircleShape).background(carCol.swatchHex).border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape))
                                Spacer(Modifier.width(5.dp))
                                Text(if (en) carCol.titleEn else carCol.titleAr, color = Color.White, fontFamily = IbmArabicFont, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Eq7GlassCard {
                    Text(AppStrings.tr(en, "وضع القيادة", "Drive Mode"), color = Color.White, fontFamily = CairoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DriveMode.entries.forEach { mode ->
                            val selected = state.driveMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) state.accentColor.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.05f))
                                    .border(1.dp, if (selected) state.accentColor else GlassBorder, RoundedCornerShape(12.dp))
                                    .clickable { onUpdate(state.copy(driveMode = mode)) }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(mode.label, color = if (selected) Color.White else TextSecondary, fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Eq7IconToggleTile(AppStrings.tr(en, "تنظيف الشاشة", "Screen Clean"), Icons.Default.CleaningServices, false, state.accentColor, Modifier.weight(1f), onOpenScreenClean)
                    Eq7IconToggleTile(
                        if (state.customWallpaperUri != null) AppStrings.tr(en, "إزالة الخلفية", "Reset Wallpaper")
                        else AppStrings.tr(en, "خلفية مخصصة", "Custom Wallpaper"),
                        Icons.Default.Wallpaper,
                        state.customWallpaperUri != null,
                        state.accentColor,
                        Modifier.weight(1f)
                    ) { if (state.customWallpaperUri != null) onClearWallpaper() else onPickWallpaper() }
                }
            }

            // Right Column: Speed Limit + Brightness & Volume glowing sliders
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Eq7GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(AppStrings.tr(en, "السرعة المحددة", "Speed Limit Alert"), color = Color.White, fontFamily = CairoFont, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${state.speedLimitKmh} km/h", color = state.accentColor, fontFamily = OutfitFont, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(AppStrings.tr(en, "نغمة التنبيه", "Alert Tone"), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 12.sp)
                            Spacer(Modifier.width(8.dp))
                            Eq7PillSwitch(state.speedAlertToneEnabled, state.accentColor) {
                                onUpdate(state.copy(speedAlertToneEnabled = it))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Eq7GlowingSlider(state.speedLimitKmh.toFloat(), 40f..180f, state.accentColor, { onUpdate(state.copy(speedLimitKmh = it.toInt())) })
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(80, 100, 120, 140).forEach { preset ->
                            val selected = state.speedLimitKmh == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) state.accentColor else Color.White.copy(alpha = 0.08f))
                                    .clickable { onUpdate(state.copy(speedLimitKmh = preset)) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$preset", color = if (selected) Color(0xFF031018) else Color.White, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Eq7GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AppStrings.tr(en, "سطوع الشاشة", "Brightness"), color = Color.White, fontFamily = IbmArabicFont, fontSize = 12.sp)
                        Text("${state.brightnessPercent}%", color = state.accentColor, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Eq7GlowingSlider(state.brightnessPercent.toFloat(), 10f..100f, state.accentColor, { onUpdate(state.copy(brightnessPercent = it.toInt())) })
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AppStrings.tr(en, "مستوى الصوت", "Volume"), color = Color.White, fontFamily = IbmArabicFont, fontSize = 12.sp)
                        Text("${state.volumePercent}%", color = state.accentColor, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Eq7GlowingSlider(state.volumePercent.toFloat(), 0f..100f, state.accentColor, { onUpdate(state.copy(volumePercent = it.toInt())) })
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Eq7IconToggleTile(AppStrings.tr(en, "تثبيت تلقائي", "Auto Hold"), Icons.Default.PauseCircle, state.autoHold, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(autoHold = !state.autoHold)) }
            Eq7IconToggleTile(AppStrings.tr(en, "نظام الثبات", "ESC"), Icons.Default.DirectionsCar, state.escOn, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(escOn = !state.escOn)) }
            Eq7IconToggleTile(AppStrings.tr(en, "كاميرا 360°", "360° Cam"), Icons.Default.CameraAlt, state.camera360On, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(camera360On = !state.camera360On)) }
            Eq7IconToggleTile(AppStrings.tr(en, "إضاءة محيطية", "Ambient"), Icons.Default.LightMode, state.ambientLightOn, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(ambientLightOn = !state.ambientLightOn)) }
            Box(
                modifier = Modifier
                    .weight(1.15f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(state.accentColor, state.accentColor.copy(alpha = 0.78f))))
                    .clickable { onSaveAndApply(); onClose() }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(AppStrings.tr(en, "حفظ وتطبيق", "Save & Apply"), color = Color(0xFF031018), fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun ClimateControlPanel(
    state: LauncherState,
    onUpdate: (LauncherState) -> Unit,
    onClose: () -> Unit
) {
    val en = state.isEnglish
    PanelOverlayShell(title = AppStrings.tr(en, "التكييف والمناخ", "Climate & Comfort"), accent = state.accentColor, onClose = onClose) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            // Driver Zone + Seat Heat/Cool with 3 indicator dots
            Eq7GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                TempDial(
                    label = AppStrings.tr(en, "السائق", "Driver"),
                    temp = state.driverTempC,
                    accent = state.accentColor,
                    onDec = { onUpdate(state.copy(driverTempC = (state.driverTempC - 0.5f).coerceAtLeast(16f))) },
                    onInc = { onUpdate(state.copy(driverTempC = (state.driverTempC + 0.5f).coerceAtMost(30f))) }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeatLevelButton(AppStrings.tr(en, "تسخين", "Heat"), state.driverSeatHeat, AlertRed, Modifier.weight(1f)) {
                        onUpdate(state.copy(driverSeatHeat = (state.driverSeatHeat + 1) % 4, driverSeatCool = 0))
                    }
                    SeatLevelButton(AppStrings.tr(en, "تبريد", "Cool"), state.driverSeatCool, state.accentColor, Modifier.weight(1f)) {
                        onUpdate(state.copy(driverSeatCool = (state.driverSeatCool + 1) % 4, driverSeatHeat = 0))
                    }
                }
            }

            // Center: Airflow Direction Buttons + Glowing Fan Bar
            Eq7GlassCard(modifier = Modifier.weight(1.25f), accentGlow = state.accentColor, contentPadding = PaddingValues(12.dp)) {
                Text(AppStrings.tr(en, "توجيه الهواء", "Airflow Direction"), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eq7IconToggleTile(AppStrings.tr(en, "الوجه", "Face"), Icons.Default.Air, state.airflowFace, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(airflowFace = !state.airflowFace)) }
                    Eq7IconToggleTile(AppStrings.tr(en, "القدمين", "Feet"), Icons.Default.South, state.airflowFeet, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(airflowFeet = !state.airflowFeet)) }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eq7IconToggleTile(AppStrings.tr(en, "أمامي", "Front"), Icons.Default.WbSunny, state.airflowFrontDefrost, AlertAmber, Modifier.weight(1f)) { onUpdate(state.copy(airflowFrontDefrost = !state.airflowFrontDefrost)) }
                    Eq7IconToggleTile(AppStrings.tr(en, "خلفي", "Rear"), Icons.Default.GridOn, state.airflowRearDefrost, AlertAmber, Modifier.weight(1f)) { onUpdate(state.copy(airflowRearDefrost = !state.airflowRearDefrost)) }
                }
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(AppStrings.tr(en, "سرعة المروحة", "Fan Speed"), color = Color.White, fontFamily = IbmArabicFont, fontSize = 12.sp)
                    Text("${state.fanLevel} / 7", color = state.accentColor, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Eq7GlowingSlider(state.fanLevel.toFloat(), 0f..7f, state.accentColor, { onUpdate(state.copy(fanLevel = it.toInt())) })
            }

            // Passenger Zone + Seat Heat/Cool
            Eq7GlassCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                TempDial(
                    label = AppStrings.tr(en, "المرافق", "Passenger"),
                    temp = state.passengerTempC,
                    accent = state.accentColor,
                    onDec = { onUpdate(state.copy(passengerTempC = (state.passengerTempC - 0.5f).coerceAtLeast(16f))) },
                    onInc = { onUpdate(state.copy(passengerTempC = (state.passengerTempC + 0.5f).coerceAtMost(30f))) }
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SeatLevelButton(AppStrings.tr(en, "تسخين", "Heat"), state.passengerSeatHeat, AlertRed, Modifier.weight(1f)) {
                        onUpdate(state.copy(passengerSeatHeat = (state.passengerSeatHeat + 1) % 4, passengerSeatCool = 0))
                    }
                    SeatLevelButton(AppStrings.tr(en, "تبريد", "Cool"), state.passengerSeatCool, state.accentColor, Modifier.weight(1f)) {
                        onUpdate(state.copy(passengerSeatCool = (state.passengerSeatCool + 1) % 4, passengerSeatHeat = 0))
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToggleChip("AUTO", state.acAuto, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(acAuto = !state.acAuto)) }
            ToggleChip("SYNC", state.acSync, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(acSync = !state.acSync)) }
            ToggleChip(AppStrings.tr(en, "إعادة تدوير", "Recirc"), state.acRecirc, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(acRecirc = !state.acRecirc)) }
            ToggleChip("AQS", state.acAqs, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(acAqs = !state.acAqs)) }
            ToggleChip("A/C", state.acCooling, state.accentColor, Modifier.weight(1f)) { onUpdate(state.copy(acCooling = !state.acCooling)) }
            ToggleChip(AppStrings.tr(en, "المقود", "Wheel Heat"), state.steeringHeat, AlertAmber, Modifier.weight(1f)) { onUpdate(state.copy(steeringHeat = !state.steeringHeat)) }
        }

        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(AppStrings.tr(en, "معطر المقصورة:", "Fragrance:"), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 12.sp)
            listOf(0, 1, 2).forEach { lvl ->
                ToggleChip(AppStrings.scentName(en, lvl), state.scentLevel == lvl, state.accentColor, Modifier.weight(1f)) {
                    onUpdate(state.copy(scentLevel = lvl))
                }
            }
            ToggleChip("ION", state.ionizerOn, RegenGreen, Modifier.width(105.dp)) { onUpdate(state.copy(ionizerOn = !state.ionizerOn)) }
        }
    }
}

@Composable
fun VehicleStatusPanel(
    state: LauncherState,
    onUpdate: (LauncherState) -> Unit,
    onClose: () -> Unit
) {
    val en = state.isEnglish
    PanelOverlayShell(title = AppStrings.tr(en, "حالة السيارة والتشخيص", "Vehicle Status & Diagnostics"), accent = state.accentColor, onClose = onClose) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            // Left: Battery, Charge Limit, Range Standard, Quick Vehicle Controls
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Eq7GlassCard(accentGlow = state.accentColor) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("${state.batteryPercent}%", color = state.accentColor, fontFamily = OutfitFont, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${state.displayedRangeKm} km", color = Color.White, fontFamily = OutfitFont, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text(state.rangeStandard.label, color = TextSecondary, fontFamily = OutfitFont, fontSize = 11.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(AppStrings.tr(en, "حد الشحن الأقصى", "Charge Limit"), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 12.sp)
                        Text("${state.chargeLimitPercent}%", color = Color.White, fontFamily = OutfitFont, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Eq7GlowingSlider(state.chargeLimitPercent.toFloat(), 50f..100f, state.accentColor, { onUpdate(state.copy(chargeLimitPercent = it.toInt())) })
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        RangeStandard.entries.forEach { std ->
                            val selected = state.rangeStandard == std
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) state.accentColor else Color.White.copy(alpha = 0.08f))
                                    .clickable { onUpdate(state.copy(rangeStandard = std)) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(std.label, color = if (selected) Color(0xFF031018) else Color.White, fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eq7IconToggleTile(if (state.doorsLocked) AppStrings.tr(en, "الأبواب مقفلة", "Locked") else AppStrings.tr(en, "الأبواب مفتوحة", "Unlocked"), Icons.Default.Lock, state.doorsLocked, state.accentColor, Modifier.weight(1f)) {
                        onUpdate(state.copy(doorsLocked = !state.doorsLocked))
                    }
                    Eq7IconToggleTile(AppStrings.tr(en, "الصندوق الخلفي", "Trunk"), Icons.Default.DirectionsCar, state.trunkOpen, AlertAmber, Modifier.weight(1f)) {
                        onUpdate(state.copy(trunkOpen = !state.trunkOpen))
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Eq7IconToggleTile(AppStrings.tr(en, "منفذ الشحن", "Charge Port"), Icons.Default.EvStation, state.chargePortOpen, RegenGreen, Modifier.weight(1f)) {
                        onUpdate(state.copy(chargePortOpen = !state.chargePortOpen))
                    }
                    Eq7IconToggleTile(AppStrings.tr(en, "طي المرايا", "Fold Mirrors"), Icons.Default.CompareArrows, state.mirrorsFolded, state.accentColor, Modifier.weight(1f)) {
                        onUpdate(state.copy(mirrorsFolded = !state.mirrorsFolded))
                    }
                }
            }

            // Right: Top-Down Car Graphic Centered Between the 4 Tires WITH Connector Lines
            Box(modifier = Modifier.weight(1.15f).height(270.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val lineCol = state.accentColor.copy(alpha = 0.45f)
                    // FL -> front-left wheel
                    drawLine(lineCol, Offset(size.width * 0.28f, size.height * 0.25f), Offset(size.width * 0.41f, size.height * 0.25f), strokeWidth = 2f)
                    // FR -> front-right wheel
                    drawLine(lineCol, Offset(size.width * 0.72f, size.height * 0.25f), Offset(size.width * 0.59f, size.height * 0.25f), strokeWidth = 2f)
                    // RL -> rear-left wheel
                    drawLine(lineCol, Offset(size.width * 0.28f, size.height * 0.75f), Offset(size.width * 0.41f, size.height * 0.75f), strokeWidth = 2f)
                    // RR -> rear-right wheel
                    drawLine(lineCol, Offset(size.width * 0.72f, size.height * 0.75f), Offset(size.width * 0.59f, size.height * 0.75f), strokeWidth = 2f)
                }
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(68.dp), modifier = Modifier.width(108.dp)) {
                        TireChip("FL", state.tireFlBar, state.tireFlTemp, state.accentColor)
                        TireChip("RL", state.tireRlBar, state.tireRlTemp, state.accentColor)
                    }
                    Image(
                        painter = painterResource(R.drawable.car_eq7_top_down),
                        contentDescription = "Top-down Chery eQ7",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(250.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(68.dp), modifier = Modifier.width(108.dp)) {
                        TireChip("FR", state.tireFrBar, state.tireFrTemp, state.accentColor)
                        TireChip("RR", state.tireRrBar, state.tireRrTemp, state.accentColor)
                    }
                }
            }
        }
    }
}

@Composable
private fun SeatLevelButton(label: String, level: Int, activeColor: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val active = level > 0
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) activeColor.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f))
            .border(1.dp, if (active) activeColor else GlassBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 7.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Default.AirlineSeatReclineNormal, contentDescription = label, tint = if (active) activeColor else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
        Text(label, color = Color.White, fontFamily = IbmArabicFont, fontSize = 10.sp)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 1..3) {
                Box(
                    Modifier.size(6.dp).clip(CircleShape)
                        .background(if (i <= level) activeColor else Color.White.copy(alpha = 0.2f))
                )
            }
        }
    }
}

@Composable
fun ScreenCleanOverlay(isEnglish: Boolean, onExit: () -> Unit) {
    var secondsLeft by remember { mutableIntStateOf(15) }
    LaunchedEffect(Unit) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
        onExit()
    }
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black).clickable { if (secondsLeft <= 12) onExit() },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(AppStrings.tr(isEnglish, "وضع تنظيف الشاشة", "Screen Clean Mode"), color = Color.White.copy(alpha = 0.7f), fontFamily = CairoFont, fontSize = 22.sp)
            Spacer(Modifier.height(10.dp))
            Text("${secondsLeft}s", color = Color(0xFF22D3EE), fontFamily = OutfitFont, fontSize = 42.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(AppStrings.tr(isEnglish, "اضغط للخروج بعد 3 ثوانٍ", "Tap anywhere to exit"), color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 13.sp)
        }
    }
}

@Composable
fun ThemeColorPickerPanel(state: LauncherState, onSelectAccent: (Color) -> Unit, onClose: () -> Unit) {
    val en = state.isEnglish
    PanelOverlayShell(title = AppStrings.tr(en, "لون الثيم (لا يغيّر لون السيارة)", "Theme Accent (Car Color Unchanged)"), accent = state.accentColor, onClose = onClose) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            AccentPreset.entries.forEach { preset ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onSelectAccent(preset.color); onClose() }.padding(8.dp)
                ) {
                    Box(Modifier.size(46.dp).clip(CircleShape).background(preset.color).border(2.5.dp, if (state.accentColor == preset.color) Color.White else Color.Transparent, CircleShape))
                    Spacer(Modifier.height(6.dp))
                    Text(if (en) preset.titleEn else preset.titleAr, color = Color.White, fontFamily = IbmArabicFont, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun PanelOverlayShell(title: String, accent: Color, onClose: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.65f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .widthIn(max = 940.dp)
                .fillMaxWidth(0.91f)
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(Color(0xEB101D2A), Color(0xF5081119))))
                .border(1.2.dp, Brush.verticalGradient(listOf(accent.copy(alpha = 0.75f), Color.White.copy(alpha = 0.16f))), RoundedCornerShape(26.dp))
                .clickable(enabled = false) {}
                .padding(20.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontFamily = CairoFont, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f)).clickable { onClose() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun ToggleChip(label: String, active: Boolean, accent: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) accent.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (active) accent else GlassBorder, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 9.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontFamily = IbmArabicFont, fontSize = 11.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun TempDial(label: String, temp: Float, accent: Color, onDec: () -> Unit, onInc: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Text(label, color = TextSecondary, fontFamily = IbmArabicFont, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).border(1.dp, accent.copy(alpha = 0.8f), CircleShape).clickable { onDec() }, contentAlignment = Alignment.Center) {
                Text("−", color = Color.White, fontFamily = OutfitFont, fontSize = 20.sp)
            }
            Text(String.format("%.1f°C", temp), color = Color.White, fontFamily = OutfitFont, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)).border(1.dp, accent.copy(alpha = 0.8f), CircleShape).clickable { onInc() }, contentAlignment = Alignment.Center) {
                Text("+", color = Color.White, fontFamily = OutfitFont, fontSize = 20.sp)
            }
        }
    }
}

@Composable
private fun TireChip(title: String, bar: Float, temp: Int, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xCC11202D))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(vertical = 8.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextSecondary, fontFamily = OutfitFont, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Text(String.format("%.1f bar", bar), color = Color.White, fontFamily = OutfitFont, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text("${temp}°C", color = RegenGreen, fontFamily = OutfitFont, fontSize = 11.sp)
    }
}
