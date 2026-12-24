package com.chery.eq7launcher.model

import androidx.compose.ui.graphics.Color
import com.chery.eq7launcher.R

enum class LauncherTheme(val titleAr: String, val titleEn: String) {
    SPATIAL("الفضائي", "Spatial"),
    DIAGONAL("القطري", "Diagonal"),
    HORIZON("الأفق", "Horizon"),
    CLASSIC("الكلاسيكي", "Classic")
}

enum class CarColor(val titleAr: String, val titleEn: String, val swatchHex: Color, val drawableRes: Int) {
    GRAY("رصاصي", "Gray", Color(0xFF7D858E), R.drawable.car_eq7_gray),
    SKY("سمائي", "Sky", Color(0xFF7DB0CE), R.drawable.car_eq7_sky),
    WHITE("أبيض", "White", Color(0xFFEDF1F5), R.drawable.car_eq7_white),
    BLACK("أسود", "Black", Color(0xFF1A1E24), R.drawable.car_eq7_black)
}

enum class DriveMode(val label: String) {
    ECO("ECO"),
    COMFORT("COMFORT"),
    SPORT("SPORT")
}

enum class RangeStandard(val label: String, val factor: Float) {
    CLTC("CLTC", 1.0f),
    NEDC("NEDC", 0.91f),
    WLTP("WLTP", 0.80f)
}

enum class SubPage(val titleAr: String, val titleEn: String) {
    HOME("الرئيسية", "Home"),
    APPS("تطبيقاتي", "My Apps"),
    FILES("مدير الملفات", "File Manager"),
    STORE("المتجر", "Store"),
    UPDATES("التحديثات", "Updates")
}

enum class ActivePanel {
    NONE,
    SETTINGS,
    CLIMATE,
    VEHICLE_STATUS,
    COLOR_PICKER,
    SCREEN_CLEAN
}

enum class AccentPreset(val titleAr: String, val titleEn: String, val color: Color) {
    CYAN("سيان", "Cyan", Color(0xFF22D3EE)),
    GOLD("ذهبي", "Gold", Color(0xFFE8B45B)),
    EMERALD("زمردي", "Emerald", Color(0xFF34D399)),
    COBALT("أزرق ملكي", "Cobalt", Color(0xFF3B82F6)),
    AMBER("كهرماني", "Amber", Color(0xFFF59E0B)),
    RUBY("ياقوتي", "Ruby", Color(0xFFEF4444))
}

data class LauncherState(
    val theme: LauncherTheme = LauncherTheme.HORIZON,
    val carColor: CarColor = CarColor.GRAY,
    val accentColor: Color = AccentPreset.CYAN.color,
    val customWallpaperUri: String? = null,
    val subPage: SubPage = SubPage.HOME,
    val activePanel: ActivePanel = ActivePanel.NONE,
    val speedKmh: Float = 40f,
    val powerKw: Float = 18f,
    val speedLimitKmh: Int = 120,
    val speedAlertToneEnabled: Boolean = true,
    val batteryPercent: Int = 84,
    val baseRangeCltcKm: Int = 430,
    val chargeLimitPercent: Int = 90,
    val rangeStandard: RangeStandard = RangeStandard.CLTC,
    val outsideTempC: Int = 24,
    val driveMode: DriveMode = DriveMode.COMFORT,
    val selectedCity: String = "الموصل",
    val brightnessPercent: Int = 82,
    val volumePercent: Int = 65,
    val autoHold: Boolean = true,
    val escOn: Boolean = true,
    val ambientLightOn: Boolean = true,
    val camera360On: Boolean = false,
    val mediaPlaying: Boolean = false,
    val doorsLocked: Boolean = true,
    val trunkOpen: Boolean = false,
    val chargePortOpen: Boolean = false,
    val mirrorsFolded: Boolean = false,
    val driverTempC: Float = 21.5f,
    val passengerTempC: Float = 22.0f,
    val fanLevel: Int = 3,
    val acAuto: Boolean = true,
    val acSync: Boolean = true,
    val acRecirc: Boolean = false,
    val acAqs: Boolean = true,
    val acCooling: Boolean = true,
    val steeringHeat: Boolean = false,
    val ionizerOn: Boolean = true,
    val scentLevel: Int = 1,
    val airflowFace: Boolean = true,
    val airflowFeet: Boolean = false,
    val airflowFrontDefrost: Boolean = false,
    val airflowRearDefrost: Boolean = false,
    val driverSeatHeat: Int = 0,
    val driverSeatCool: Int = 0,
    val passengerSeatHeat: Int = 0,
    val passengerSeatCool: Int = 0,
    val tireFlBar: Float = 2.4f,
    val tireFrBar: Float = 2.4f,
    val tireRlBar: Float = 2.5f,
    val tireRrBar: Float = 2.5f,
    val tireFlTemp: Int = 31,
    val tireFrTemp: Int = 32,
    val tireRlTemp: Int = 30,
    val tireRrTemp: Int = 31,
    val isEnglish: Boolean = false
) {
    val isOverSpeed: Boolean get() = speedKmh > speedLimitKmh
    val displayedRangeKm: Int get() = (baseRangeCltcKm * rangeStandard.factor).toInt()
}
