package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.R
import com.example.core.DiagnosticLevel
import com.example.core.ResonanceChannel
import com.example.core.ThreatTier

// Cosmic Observatory Dark Palette
val ObsidianVoid = Color(0xFF090B12)
val DeepSlate = Color(0xFF111522)
val ObservatoryCard = Color(0xFF171C2D)
val ObservatoryElevated = Color(0xFF1F263B)
val SubtleOutline = Color(0xFF2E3854)

val CelestialBrass = Color(0xFFD8B454)
val BrassMuted = Color(0xFF473B1A)
val AstralTeal = Color(0xFF38D9C0)
val TealContainer = Color(0xFF103B38)
val RiftViolet = Color(0xFFA27BFF)
val VioletContainer = Color(0xFF2A1D4D)
val AbyssalCrimson = Color(0xFFE85675)
val CrimsonContainer = Color(0xFF4A1826)
val AmberWarning = Color(0xFFF2A93B)

val IvoryText = Color(0xFFF0ECE3)
val SilverText = Color(0xFFB3BACB)
val MutedText = Color(0xFF7B859D)

val DisplayFontFamily = FontFamily(
    Font(R.font.cinzel, FontWeight.Normal),
    Font(R.font.cinzel, FontWeight.SemiBold),
    Font(R.font.cinzel, FontWeight.Bold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium)
)

private val OldGodsColorScheme = darkColorScheme(
    primary = CelestialBrass,
    onPrimary = Color(0xFF1C1606),
    primaryContainer = BrassMuted,
    onPrimaryContainer = Color(0xFFF6E3A6),
    secondary = AstralTeal,
    onSecondary = Color(0xFF04221E),
    secondaryContainer = TealContainer,
    onSecondaryContainer = Color(0xFFA2F4E6),
    tertiary = RiftViolet,
    onTertiary = Color(0xFF190B3A),
    tertiaryContainer = VioletContainer,
    onTertiaryContainer = Color(0xFFDFCEFF),
    background = ObsidianVoid,
    onBackground = IvoryText,
    surface = DeepSlate,
    onSurface = IvoryText,
    surfaceVariant = ObservatoryCard,
    onSurfaceVariant = SilverText,
    surfaceContainerLow = DeepSlate,
    surfaceContainer = ObservatoryCard,
    surfaceContainerHigh = ObservatoryElevated,
    outline = SubtleOutline,
    outlineVariant = Color(0xFF232B42),
    error = AbyssalCrimson,
    onError = Color(0xFF2E0712),
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFFD6DF)
)

val OldGodsTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = 1.2.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.8.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.6.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

val OldGodsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp)
)

fun threatColor(tier: ThreatTier): Color = when (tier) {
    ThreatTier.Dormant -> AstralTeal
    ThreatTier.Uneasy -> CelestialBrass
    ThreatTier.Unstable -> AmberWarning
    ThreatTier.Critical -> RiftViolet
    ThreatTier.Apocalyptic -> AbyssalCrimson
}

fun channelColor(channel: ResonanceChannel): Color = when (channel) {
    ResonanceChannel.Knowledge -> AstralTeal
    ResonanceChannel.Time -> CelestialBrass
    ResonanceChannel.Dream -> Color(0xFF7FA6FF)
    ResonanceChannel.Void -> RiftViolet
    ResonanceChannel.Corruption -> AbyssalCrimson
    ResonanceChannel.Madness -> Color(0xFFE06FD5)
    ResonanceChannel.Gate -> Color(0xFF56C2F6)
    ResonanceChannel.Fate -> Color(0xFFF2C97D)
    ResonanceChannel.Spawn -> Color(0xFFFF885B)
    ResonanceChannel.Ocean -> Color(0xFF2EA9DF)
}

fun diagnosticColor(level: DiagnosticLevel): Color = when (level) {
    DiagnosticLevel.Info -> AstralTeal
    DiagnosticLevel.Warning -> AmberWarning
    DiagnosticLevel.Error -> AbyssalCrimson
}

@Composable
fun OldGodsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OldGodsColorScheme,
        typography = OldGodsTypography,
        shapes = OldGodsShapes,
        content = content
    )
}
