package ch.bzz.mentalhealth

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

// Farben der App (gleich wie im Web-Prototyp)
val Violet = Color(0xFF5B4FD6)
val Teal = Color(0xFF1FA89A)
val Amber = Color(0xFFE3A52B)
val Coral = Color(0xFFE8604F)
val DarkText = Color(0xFF10142E)

private val LightColors = lightColorScheme(
    primary = Violet, onPrimary = Color.White,
    background = Color(0xFFECEFF8), onBackground = Color(0xFF171B3A),
    surface = Color.White, onSurface = Color(0xFF171B3A),
    surfaceVariant = Color(0xFFF2F4FC), onSurfaceVariant = Color(0xFF656B91),
    outline = Color(0xFFD3D9EC), error = Coral
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8E84FF), onPrimary = DarkText,
    background = Color(0xFF0D1030), onBackground = Color(0xFFEBEEFF),
    surface = Color(0xFF171B42), onSurface = Color(0xFFEBEEFF),
    surfaceVariant = Color(0xFF20255A), onSurfaceVariant = Color(0xFFA0A7D6),
    outline = Color(0xFF2E3470), error = Color(0xFFFF8A7A)
)

/** Die Schrift Figtree, gleich wie im Web-Prototyp (Dateien liegen in res/font). */
val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal),
    Font(R.font.figtree_semibold, FontWeight.SemiBold),
    Font(R.font.figtree_extrabold, FontWeight.Bold),
    Font(R.font.figtree_extrabold, FontWeight.ExtraBold)
)

/** Die Standard-Schriftgrössen von Material, aber mit Figtree. */
private fun appTypography(): Typography {
    val t = Typography()
    return Typography(
        displayLarge = t.displayLarge.copy(fontFamily = Figtree),
        displayMedium = t.displayMedium.copy(fontFamily = Figtree),
        displaySmall = t.displaySmall.copy(fontFamily = Figtree),
        headlineLarge = t.headlineLarge.copy(fontFamily = Figtree),
        headlineMedium = t.headlineMedium.copy(fontFamily = Figtree),
        headlineSmall = t.headlineSmall.copy(fontFamily = Figtree),
        titleLarge = t.titleLarge.copy(fontFamily = Figtree),
        titleMedium = t.titleMedium.copy(fontFamily = Figtree),
        titleSmall = t.titleSmall.copy(fontFamily = Figtree),
        bodyLarge = t.bodyLarge.copy(fontFamily = Figtree),
        bodyMedium = t.bodyMedium.copy(fontFamily = Figtree),
        bodySmall = t.bodySmall.copy(fontFamily = Figtree),
        labelLarge = t.labelLarge.copy(fontFamily = Figtree),
        labelMedium = t.labelMedium.copy(fontFamily = Figtree),
        labelSmall = t.labelSmall.copy(fontFamily = Figtree)
    )
}

/** Hell oder dunkel, je nach Handy-Einstellung. */
@Composable
fun MentalHealthTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, typography = appTypography(), content = content)
}
