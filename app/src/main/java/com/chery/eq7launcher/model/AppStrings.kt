package com.chery.eq7launcher.model

object AppStrings {
    fun tr(isEn: Boolean, ar: String, en: String): String = if (isEn) en else ar

    fun scentName(isEn: Boolean, level: Int): String = when (level.coerceIn(0, 2)) {
        0 -> tr(isEn, "هادئ", "Mild")
        1 -> tr(isEn, "طبيعي", "Normal")
        else -> tr(isEn, "مكثف", "Intense")
    }

    fun cities(isEn: Boolean): List<String> = if (isEn) {
        listOf("Mosul", "Baghdad", "Erbil", "Basra", "Najaf")
    } else {
        listOf("الموصل", "بغداد", "أربيل", "البصرة", "النجف")
    }
}
