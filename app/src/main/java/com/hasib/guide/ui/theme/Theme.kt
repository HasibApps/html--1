package com.hasib.guide.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.hasib.guide.R

// ---------- ব্র্যান্ড রং ----------
val EmeraldBrand = Color(0xFF10B981)
val EmeraldDark = Color(0xFF059669)
val TealAccent = Color(0xFF14B8A6)
val BlueBrand = Color(0xFF2563EB)
val BlueDeep = Color(0xFF0B3B8C)
val SkyBlue = Color(0xFF0284C7)
val RoseFav = Color(0xFFE11D48)
val AmberPending = Color(0xFFF59E0B)
val VioletTag = Color(0xFF8B5CF6)
val DangerRed = Color(0xFFEF4444)

val LightBg = Color(0xFFF4F8FE)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFF5FF)
val LightBorder = Color(0xFFD8E4F5)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF5B6B84)

val DarkBg = Color(0xFF060B16)
val DarkSurface = Color(0xFF0E1626)
val DarkSurfaceVariant = Color(0xFF131D31)
val DarkBorder = Color(0xFF1C293E)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)

/** পুরো অ্যাপের ফন্ট: Kalpurush (বাংলা) */
val Kalpurush = FontFamily(
    Font(R.font.kalpurush, FontWeight.Normal),
    Font(R.font.kalpurush, FontWeight.Medium),
    Font(R.font.kalpurush, FontWeight.Bold)
)

private fun typography(): Typography {
    val base = Typography()
    fun s(t: TextStyle) = t.copy(fontFamily = Kalpurush)
    return Typography(
        displayLarge = s(base.displayLarge),
        displayMedium = s(base.displayMedium),
        displaySmall = s(base.displaySmall),
        headlineLarge = s(base.headlineLarge),
        headlineMedium = s(base.headlineMedium),
        headlineSmall = s(base.headlineSmall),
        titleLarge = s(base.titleLarge),
        titleMedium = s(base.titleMedium),
        titleSmall = s(base.titleSmall),
        bodyLarge = s(base.bodyLarge),
        bodyMedium = s(base.bodyMedium),
        bodySmall = s(base.bodySmall),
        labelLarge = s(base.labelLarge),
        labelMedium = s(base.labelMedium),
        labelSmall = s(base.labelSmall)
    )
}

private val LightScheme = lightColorScheme(
    primary = BlueBrand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF0B3B8C),
    secondary = EmeraldDark,
    onSecondary = Color.White,
    tertiary = VioletTag,
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    error = DangerRed
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF60A5FA),
    onPrimary = Color(0xFF06121F),
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = EmeraldBrand,
    onSecondary = Color(0xFF04120C),
    tertiary = VioletTag,
    background = DarkBg,
    onBackground = TextPrimaryDark,
    surface = DarkSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = TextSecondaryDark,
    outline = DarkBorder,
    error = DangerRed
)

@Composable
fun HscGuideTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = typography(),
        content = content
    )
}

/** সংখ্যা বাংলায়: 12 → ১২ */
fun bn(n: Int): String = com.hasib.guide.model.StudyUtils.toBengaliDigits(n)
fun bn(s: String): String = com.hasib.guide.model.StudyUtils.toBengaliDigits(s)

val SmallCaps = TextStyle(fontSize = 11.sp, letterSpacing = 0.4.sp)
