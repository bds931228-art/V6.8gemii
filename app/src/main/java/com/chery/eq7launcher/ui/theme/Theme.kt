package com.chery.eq7launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.chery.eq7launcher.R

val GlassDark = Color(0xE00B1520)
val GlassSurface = Color(0xCC12202D)
val GlassLight = Color(0xE6F1F5F9)
val GlassBorder = Color(0x38FFFFFF)
val GlassBorderDark = Color(0x280E1B26)
val AlertRed = Color(0xFFFF453A)
val AlertAmber = Color(0xFFFF9F0A)
val RegenGreen = Color(0xFF34D399)
val TextPrimary = Color(0xFFF3F8FC)
val TextSecondary = Color(0xFF9CB0C1)

val OutfitFont = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_bold, FontWeight.Bold)
)

val CairoFont = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

val IbmArabicFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

val Eq7Typography = Typography(
    displayLarge = TextStyle(fontFamily = OutfitFont, fontWeight = FontWeight.Bold, fontSize = 54.sp),
    headlineMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    titleMedium = TextStyle(fontFamily = CairoFont, fontWeight = FontWeight.Bold, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = IbmArabicFont, fontWeight = FontWeight.Normal, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = IbmArabicFont, fontWeight = FontWeight.Bold, fontSize = 12.sp),
    labelSmall = TextStyle(fontFamily = IbmArabicFont, fontWeight = FontWeight.Normal, fontSize = 11.sp)
)

@Composable
fun CheryEQ7Theme(accent: Color = Color(0xFF22D3EE), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent,
            background = Color(0xFF060B10),
            surface = GlassDark,
            onPrimary = Color(0xFF031018),
            onBackground = TextPrimary,
            onSurface = TextPrimary
        ),
        typography = Eq7Typography,
        content = content
    )
}
