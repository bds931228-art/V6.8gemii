package com.chery.eq7launcher.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.chery.eq7launcher.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "chery_eq7_prefs")

class LauncherPreferences(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val CAR_COLOR = stringPreferencesKey("car_color")
        val ACCENT_ARGB = intPreferencesKey("accent_argb")
        val WALLPAPER_URI = stringPreferencesKey("wallpaper_uri")
        val SPEED_LIMIT = intPreferencesKey("speed_limit")
        val SPEED_ALERT = booleanPreferencesKey("speed_alert")
        val CHARGE_LIMIT = intPreferencesKey("charge_limit")
        val RANGE_STD = stringPreferencesKey("range_std")
        val DRIVE_MODE = stringPreferencesKey("drive_mode")
        val CITY = stringPreferencesKey("city")
        val BRIGHTNESS = intPreferencesKey("brightness")
        val VOLUME = intPreferencesKey("volume")
        val AUTO_HOLD = booleanPreferencesKey("auto_hold")
        val ESC_ON = booleanPreferencesKey("esc_on")
        val AMBIENT_LIGHT = booleanPreferencesKey("ambient_light")
        val DRIVER_TEMP = floatPreferencesKey("driver_temp")
        val PASS_TEMP = floatPreferencesKey("pass_temp")
        val FAN_LEVEL = intPreferencesKey("fan_level")
        val AC_AUTO = booleanPreferencesKey("ac_auto")
        val AC_SYNC = booleanPreferencesKey("ac_sync")
        val AC_RECIRC = booleanPreferencesKey("ac_recirc")
        val AC_AQS = booleanPreferencesKey("ac_aqs")
        val AC_COOLING = booleanPreferencesKey("ac_cooling")
        val STEERING_HEAT = booleanPreferencesKey("steering_heat")
        val IONIZER = booleanPreferencesKey("ionizer")
        val SCENT_LEVEL = intPreferencesKey("scent_level")
        val AIR_FACE = booleanPreferencesKey("air_face")
        val AIR_FEET = booleanPreferencesKey("air_feet")
        val AIR_F_DEFROST = booleanPreferencesKey("air_f_defrost")
        val AIR_R_DEFROST = booleanPreferencesKey("air_r_defrost")
        val IS_ENGLISH = booleanPreferencesKey("is_english")
    }

    val stateFlow: Flow<LauncherState> = context.dataStore.data.map { p ->
        LauncherState(
            theme = p[Keys.THEME]?.let { runCatching { LauncherTheme.valueOf(it) }.getOrNull() } ?: LauncherTheme.HORIZON,
            carColor = p[Keys.CAR_COLOR]?.let { runCatching { CarColor.valueOf(it) }.getOrNull() } ?: CarColor.GRAY,
            accentColor = p[Keys.ACCENT_ARGB]?.let { Color(it) } ?: AccentPreset.CYAN.color,
            customWallpaperUri = p[Keys.WALLPAPER_URI],
            speedLimitKmh = p[Keys.SPEED_LIMIT] ?: 120,
            speedAlertToneEnabled = p[Keys.SPEED_ALERT] ?: true,
            chargeLimitPercent = p[Keys.CHARGE_LIMIT] ?: 90,
            rangeStandard = p[Keys.RANGE_STD]?.let { runCatching { RangeStandard.valueOf(it) }.getOrNull() } ?: RangeStandard.CLTC,
            driveMode = p[Keys.DRIVE_MODE]?.let { runCatching { DriveMode.valueOf(it) }.getOrNull() } ?: DriveMode.COMFORT,
            selectedCity = p[Keys.CITY] ?: "الموصل",
            brightnessPercent = p[Keys.BRIGHTNESS] ?: 82,
            volumePercent = p[Keys.VOLUME] ?: 65,
            autoHold = p[Keys.AUTO_HOLD] ?: true,
            escOn = p[Keys.ESC_ON] ?: true,
            ambientLightOn = p[Keys.AMBIENT_LIGHT] ?: true,
            driverTempC = p[Keys.DRIVER_TEMP] ?: 21.5f,
            passengerTempC = p[Keys.PASS_TEMP] ?: 22.0f,
            fanLevel = p[Keys.FAN_LEVEL] ?: 3,
            acAuto = p[Keys.AC_AUTO] ?: true,
            acSync = p[Keys.AC_SYNC] ?: true,
            acRecirc = p[Keys.AC_RECIRC] ?: false,
            acAqs = p[Keys.AC_AQS] ?: true,
            acCooling = p[Keys.AC_COOLING] ?: true,
            steeringHeat = p[Keys.STEERING_HEAT] ?: false,
            ionizerOn = p[Keys.IONIZER] ?: true,
            scentLevel = p[Keys.SCENT_LEVEL] ?: 1,
            airflowFace = p[Keys.AIR_FACE] ?: true,
            airflowFeet = p[Keys.AIR_FEET] ?: false,
            airflowFrontDefrost = p[Keys.AIR_F_DEFROST] ?: false,
            airflowRearDefrost = p[Keys.AIR_R_DEFROST] ?: false,
            isEnglish = p[Keys.IS_ENGLISH] ?: false
        )
    }

    suspend fun saveState(s: LauncherState) {
        context.dataStore.edit { p ->
            p[Keys.THEME] = s.theme.name
            p[Keys.CAR_COLOR] = s.carColor.name
            p[Keys.ACCENT_ARGB] = s.accentColor.toArgb()
            if (s.customWallpaperUri != null) p[Keys.WALLPAPER_URI] = s.customWallpaperUri else p.remove(Keys.WALLPAPER_URI)
            p[Keys.SPEED_LIMIT] = s.speedLimitKmh
            p[Keys.SPEED_ALERT] = s.speedAlertToneEnabled
            p[Keys.CHARGE_LIMIT] = s.chargeLimitPercent
            p[Keys.RANGE_STD] = s.rangeStandard.name
            p[Keys.DRIVE_MODE] = s.driveMode.name
            p[Keys.CITY] = s.selectedCity
            p[Keys.BRIGHTNESS] = s.brightnessPercent
            p[Keys.VOLUME] = s.volumePercent
            p[Keys.AUTO_HOLD] = s.autoHold
            p[Keys.ESC_ON] = s.escOn
            p[Keys.AMBIENT_LIGHT] = s.ambientLightOn
            p[Keys.DRIVER_TEMP] = s.driverTempC
            p[Keys.PASS_TEMP] = s.passengerTempC
            p[Keys.FAN_LEVEL] = s.fanLevel
            p[Keys.AC_AUTO] = s.acAuto
            p[Keys.AC_SYNC] = s.acSync
            p[Keys.AC_RECIRC] = s.acRecirc
            p[Keys.AC_AQS] = s.acAqs
            p[Keys.AC_COOLING] = s.acCooling
            p[Keys.STEERING_HEAT] = s.steeringHeat
            p[Keys.IONIZER] = s.ionizerOn
            p[Keys.SCENT_LEVEL] = s.scentLevel
            p[Keys.AIR_FACE] = s.airflowFace
            p[Keys.AIR_FEET] = s.airflowFeet
            p[Keys.AIR_F_DEFROST] = s.airflowFrontDefrost
            p[Keys.AIR_R_DEFROST] = s.airflowRearDefrost
            p[Keys.IS_ENGLISH] = s.isEnglish
        }
    }
}
