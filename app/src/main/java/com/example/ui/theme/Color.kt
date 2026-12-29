package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Material Design 3 Dark Surface Hierarchy (OLED pitch-black canvas + warm espresso tonal elevation)
val M3DarkBackground = Color(0xFF000000)
val M3DarkSurface = Color(0xFF000000)
val M3DarkSurfaceDim = Color(0xFF000000)
val M3DarkSurfaceBright = Color(0xFF312822)
val M3DarkSurfaceContainerLowest = Color(0xFF000000)
val M3DarkSurfaceContainerLow = Color(0xFF15110E)
val M3DarkSurfaceContainer = Color(0xFF1D1714)
val M3DarkSurfaceContainerHigh = Color(0xFF261F1B)
val M3DarkSurfaceContainerHighest = Color(0xFF312822)
val M3DarkOnSurface = Color(0xFFF5EDE7)
val M3DarkOnSurfaceVariant = Color(0xFFC4B5A9)
val M3DarkMuted = Color(0xFFAFA094)
val M3DarkOutline = Color(0xFF5E4E43)
val M3DarkOutlineVariant = Color(0xFF3A3029)

val M3DarkPrimary = Color(0xFFE2BA9A)
val M3DarkOnPrimary = Color(0xFF3C2010)
val M3DarkPrimaryContainer = Color(0xFF573624)
val M3DarkOnPrimaryContainer = Color(0xFFFFE7D5)
val M3DarkSecondary = Color(0xFFD7C2B4)
val M3DarkOnSecondary = Color(0xFF36261C)
val M3DarkSecondaryContainer = Color(0xFF47362B)
val M3DarkOnSecondaryContainer = Color(0xFFF4E2D5)
val M3DarkTertiary = Color(0xFFA9CEB6)
val M3DarkOnTertiary = Color(0xFF1A3525)
val M3DarkTertiaryContainer = Color(0xFF2B4636)
val M3DarkOnTertiaryContainer = Color(0xFFCBEBD6)
val M3DarkError = Color(0xFFFFB4AB)
val M3DarkOnError = Color(0xFF690005)
val M3DarkErrorContainer = Color(0xFF93000A)
val M3DarkOnErrorContainer = Color(0xFFFFDAD6)

// Material Design 3 Light Surface Hierarchy (Warm Linen & Espresso Earthy System)
val M3LightBackground = Color(0xFFFBF8F5)
val M3LightSurface = Color(0xFFFBF8F5)
val M3LightSurfaceDim = Color(0xFFE6DDD3)
val M3LightSurfaceBright = Color(0xFFFFFFFF)
val M3LightSurfaceContainerLowest = Color(0xFFFFFFFF)
val M3LightSurfaceContainerLow = Color(0xFFF6F0EA)
val M3LightSurfaceContainer = Color(0xFFEFE6DD)
val M3LightSurfaceContainerHigh = Color(0xFFE7DCD1)
val M3LightSurfaceContainerHighest = Color(0xFFDFD2C5)
val M3LightOnSurface = Color(0xFF211813)
val M3LightOnSurfaceVariant = Color(0xFF57483F)
val M3LightMuted = Color(0xFF615147)
val M3LightOutline = Color(0xFF7A6A5F)
val M3LightOutlineVariant = Color(0xFFD9CBBB)

val M3LightPrimary = Color(0xFF6B422B)
val M3LightOnPrimary = Color(0xFFFFFFFF)
val M3LightPrimaryContainer = Color(0xFFF2DFD1)
val M3LightOnPrimaryContainer = Color(0xFF2E170B)
val M3LightSecondary = Color(0xFF70584B)
val M3LightOnSecondary = Color(0xFFFFFFFF)
val M3LightSecondaryContainer = Color(0xFFF0E1D5)
val M3LightOnSecondaryContainer = Color(0xFF2C1B12)
val M3LightTertiary = Color(0xFF466552)
val M3LightOnTertiary = Color(0xFFFFFFFF)
val M3LightTertiaryContainer = Color(0xFFD5E9DA)
val M3LightOnTertiaryContainer = Color(0xFF142A1C)
val M3LightError = Color(0xFFBA1A1A)
val M3LightOnError = Color(0xFFFFFFFF)
val M3LightErrorContainer = Color(0xFFFFDAD6)
val M3LightOnErrorContainer = Color(0xFF410002)

// Floating Espresso-Brown Navigation Bar tokens
val EspressoNavContainerLight = Color(0xFF4A3226)
val EspressoNavBorderLight = Color(0xFF664738)
val EspressoNavPillLight = Color(0xFFF3E2D4)
val EspressoNavActiveContentLight = Color(0xFF331D12)
val EspressoNavInactiveContentLight = Color(0xFFE7D6C8)

val EspressoNavContainerDark = Color(0xFF2D1E16)
val EspressoNavBorderDark = Color(0xFF553B2D)
val EspressoNavPillDark = Color(0xFF614232)
val EspressoNavActiveContentDark = Color(0xFFFFF5EC)
val EspressoNavInactiveContentDark = Color(0xFFD1BDB0)

// Canonical legacy aliases mapped to solid opaque M3 tokens
val CanonicalCanvasDark = M3DarkBackground
val CanonicalCanvasSecondaryDark = M3DarkSurfaceContainerLow
val CanonicalGlassFillBaseDark = M3DarkSurfaceContainer
val CanonicalGlassFillElevatedDark = M3DarkSurfaceContainerHigh
val CanonicalGlassFillSubtleDark = M3DarkSurfaceContainerLow
val CanonicalGlassBorderTopDark = M3DarkOutlineVariant
val CanonicalGlassBorderBottomDark = M3DarkOutlineVariant
val CanonicalGlassSheenTopDark = Color.Transparent
val CanonicalTextPrimaryDark = M3DarkOnSurface
val CanonicalTextSecondaryDark = M3DarkOnSurfaceVariant
val CanonicalTextMutedDark = M3DarkMuted
val CanonicalDividerDark = M3DarkOutlineVariant
val CanonicalAccentActionDark = M3DarkPrimary
val CanonicalDestructiveDark = Color(0xFFDC2626)
val CanonicalDestructiveLight = Color(0xFFDC2626)

val CanonicalCanvasLight = M3LightBackground
val CanonicalCanvasSecondaryLight = M3LightSurfaceContainerLow
val CanonicalGlassFillBaseLight = M3LightSurfaceContainerLowest
val CanonicalGlassFillElevatedLight = M3LightSurfaceContainer
val CanonicalGlassFillSubtleLight = M3LightSurfaceContainerLow
val CanonicalGlassBorderTopLight = M3LightOutlineVariant
val CanonicalGlassBorderBottomLight = M3LightOutlineVariant
val CanonicalGlassSheenTopLight = Color.Transparent
val CanonicalTextPrimaryLight = M3LightOnSurface
val CanonicalTextSecondaryLight = M3LightOnSurfaceVariant
val CanonicalTextMutedDarkLight = M3LightMuted
val CanonicalTextMutedLight = M3LightMuted
val CanonicalDividerLight = M3LightOutlineVariant
val CanonicalAccentActionLight = M3LightPrimary

val BrandCharcoalDark = M3DarkBackground
val BrandCharcoalElevated = M3DarkSurfaceContainerLow
val BrandGlassSurface = M3DarkSurfaceContainer
val BrandTextPrimary = M3DarkOnSurface
val BrandTextSecondary = M3DarkOnSurfaceVariant
val BrandTextMuted = M3DarkMuted
val BrandGlassBorder = M3DarkOutlineVariant
val BrandGlassHighlight = Color.Transparent

val BrandDarkGrey = BrandCharcoalDark
val BrandWhite = BrandTextPrimary
val BrandCyprus = BrandCharcoalDark
val BrandSand = BrandTextPrimary

val PaletteLilacAsh = BrandTextPrimary
val PaletteAntiqueWhite = BrandTextPrimary
val PaletteVintageGrape = BrandCharcoalDark
val PaletteBerryCrush = BrandCharcoalDark
val PaletteMintLeaf = BrandTextPrimary

val InkWashCharcoal = M3DarkBackground
val InkWashMist = M3DarkOnSurfaceVariant
val InkWashIvory = M3DarkOnSurface
val InkWashSlate = M3DarkMuted

val InkWashCharcoalDeep = M3DarkBackground
val InkWashCharcoalSurface = M3DarkSurfaceContainerLow
val InkWashCharcoalElevated = M3DarkSurfaceContainerHigh
val InkWashCharcoalBorder = M3DarkOutlineVariant
val InkWashIvoryPaper = M3LightBackground
val InkWashIvoryCard = M3LightSurfaceContainerLowest
val InkWashIvoryElevated = M3LightSurfaceContainer
val InkWashRustMuted = M3DarkOnSurfaceVariant

val OklchIndigoSoft = Color(0x1F6B422B)

val GrapeCanvasDark = M3DarkBackground
val GrapeSurfaceSoft = M3DarkSurfaceContainerLow
val GrapeSurfaceCard = M3DarkSurfaceContainerLow
val GrapeSurfaceElevated = M3DarkSurfaceContainerHigh
val GrapeHairline = M3DarkOutlineVariant
val GrapeHairlineStrong = M3DarkOutline

val PrimaryDarkCanvas = M3DarkBackground
val PrimaryAccentLime = M3DarkPrimary

val BugattiCanvas = M3DarkBackground
val BugattiSurfaceSoft = M3DarkSurfaceContainerLow
val BugattiSurfaceCard = M3DarkSurfaceContainerLow
val BugattiSurfaceElevated = M3DarkSurfaceContainerHigh
val BugattiHairline = M3DarkOutlineVariant
val BugattiHairlineStrong = M3DarkOutline

val BugattiInk = M3DarkOnSurface
val BugattiBody = M3DarkOnSurfaceVariant
val BugattiBodyStrong = M3DarkOnSurface
val BugattiMuted = M3DarkMuted
val BugattiMutedSoft = M3DarkMuted

val BugattiLink = M3DarkPrimary
val BugattiWarning = Color(0xFFF59E0B)
val BugattiSuccess = Color(0xFF34D399)
val BugattiDanger = M3DarkError

val LightCanvas = M3LightBackground
val LightCanvasSoft = M3LightSurfaceContainerLow
val LightSurfaceCard = M3LightSurfaceContainerLowest
val LightSurfaceElevated = M3LightSurfaceContainer
val LightHairline = M3LightOutlineVariant
val LightHairlineStrong = M3LightOutline
val LightGlassSpecular = Color.Transparent

val LightInkPrimary = M3LightOnSurface
val LightInkSecondary = M3LightOnSurfaceVariant
val LightInkMuted = M3LightMuted

val MobbinCanvas = M3LightBackground
val MobbinCanvasSoft = M3LightSurfaceContainerLow
val MobbinField = M3LightSurfaceContainerHighest
val MobbinHairline = M3LightOutlineVariant
val MobbinHairlineSoft = M3LightOutlineVariant

val MobbinInk = M3LightOnSurface
val MobbinInkSoft = M3LightOnSurfaceVariant
val MobbinTextMuted = M3LightMuted
val MobbinTextFaint = M3LightOutline
val MobbinAccent = M3LightPrimary

val MobbinSuccess = Color(0xFF15803D)
val MobbinWarning = Color(0xFFD97706)
val MobbinDanger = Color(0xFFDC2626)

// Brand accents
val BlueHorizon = M3LightPrimary
val DesertCream = M3LightBackground
val CocaNoir = EspressoNavContainerLight
val LightTextCocoa = M3LightOnSurface
val LightTextMuted = M3LightOnSurfaceVariant

val CocaNoirNavGlassDark = EspressoNavContainerDark
val CocaNoirNavGlassLight = EspressoNavContainerLight
val CocaNoirShadowDark = Color(0x70000000)
val CocaNoirShadowLight = Color(0x28331D12)

data class TriColorPalette(
  val id: String,
  val name: String,
  val solid: Color,
  val gradientStart: Color,
  val gradientEnd: Color
) {
  val gradientBrush: androidx.compose.ui.graphics.Brush
    get() = androidx.compose.ui.graphics.Brush.linearGradient(listOf(gradientStart, gradientEnd))
}

val CanonicalTriColorPalette = TriColorPalette(
  id = "TDLXHT_CANONICAL",
  name = "Material 3 Espresso",
  solid = BlueHorizon,
  gradientStart = M3LightPrimary,
  gradientEnd = M3DarkPrimary
)

data class AppColors(
  val paperBackground: Color,
  val paperDotColor: Color,
  val inkPrimary: Color,
  val inkSecondary: Color,
  val inkMuted: Color,
  val cardBackground: Color,
  val cardBorder: Color,
  val pillBackgroundDark: Color,
  val pillTextDark: Color,
  val progressBarTrack: Color,
  val progressBarFilled: Color,
  val accentTerracotta: Color,
  val accentOrange: Color,
  val accentYellowHighlight: Color,
  val accentRed: Color,
  val chipBorder: Color,
  val chipUnselected: Color,
  val isDark: Boolean,
  val oklchPrimary: Color,
  val oklchSuccess: Color,
  val oklchWarning: Color,
  val oklchDanger: Color,
  val oklchFocus: Color,
  val oklchPurple: Color,
  val surfaceCard: Color,
  val surfaceElevated: Color,
  val cocaNoirNavGlass: Color,
  val cocaNoirShadow: Color,
  val blueHorizonAccent: Color,
  val focusRing: Color,
  val focusHalo: Color
)

val LightColors = AppColors(
  paperBackground = M3LightBackground,
  paperDotColor = Color.Transparent,
  inkPrimary = M3LightOnSurface,
  inkSecondary = M3LightOnSurfaceVariant,
  inkMuted = M3LightMuted,
  cardBackground = M3LightSurfaceContainerLowest,
  cardBorder = M3LightOutlineVariant,
  pillBackgroundDark = M3LightPrimary,
  pillTextDark = M3LightOnPrimary,
  progressBarTrack = M3LightSurfaceContainerHighest,
  progressBarFilled = M3LightPrimary,
  accentTerracotta = M3LightPrimary,
  accentOrange = M3LightTertiary,
  accentYellowHighlight = M3LightPrimaryContainer,
  accentRed = Color(0xFFDC2626),
  chipBorder = M3LightOutlineVariant,
  chipUnselected = M3LightSurfaceContainerLow,
  isDark = false,
  oklchPrimary = M3LightPrimary,
  oklchSuccess = Color(0xFF15803D),
  oklchWarning = Color(0xFFD97706),
  oklchDanger = Color(0xFFDC2626),
  oklchFocus = M3LightPrimary,
  oklchPurple = M3LightTertiary,
  surfaceCard = M3LightSurfaceContainerLow,
  surfaceElevated = M3LightSurfaceContainerHigh,
  cocaNoirNavGlass = EspressoNavContainerLight,
  cocaNoirShadow = CocaNoirShadowLight,
  blueHorizonAccent = M3LightPrimary,
  focusRing = M3LightPrimary,
  focusHalo = M3LightSurfaceContainerLowest
)

val DarkColors = AppColors(
  paperBackground = M3DarkBackground,
  paperDotColor = Color.Transparent,
  inkPrimary = M3DarkOnSurface,
  inkSecondary = M3DarkOnSurfaceVariant,
  inkMuted = M3DarkMuted,
  cardBackground = M3DarkSurfaceContainerLow,
  cardBorder = M3DarkOutlineVariant,
  pillBackgroundDark = M3DarkPrimary,
  pillTextDark = M3DarkOnPrimary,
  progressBarTrack = M3DarkSurfaceContainerHighest,
  progressBarFilled = M3DarkPrimary,
  accentTerracotta = M3DarkTertiary,
  accentOrange = Color(0xFFFBBF24),
  accentYellowHighlight = M3DarkPrimaryContainer,
  accentRed = Color(0xFFDC2626),
  chipBorder = M3DarkOutlineVariant,
  chipUnselected = M3DarkSurfaceContainer,
  isDark = true,
  oklchPrimary = M3DarkPrimary,
  oklchSuccess = Color(0xFF34D399),
  oklchWarning = Color(0xFFFBBF24),
  oklchDanger = M3DarkError,
  oklchFocus = M3DarkPrimary,
  oklchPurple = M3DarkTertiary,
  surfaceCard = M3DarkSurfaceContainerLow,
  surfaceElevated = M3DarkSurfaceContainerHigh,
  cocaNoirNavGlass = EspressoNavContainerDark,
  cocaNoirShadow = CocaNoirShadowDark,
  blueHorizonAccent = M3DarkPrimary,
  focusRing = M3DarkPrimary,
  focusHalo = M3DarkBackground
)

val LocalAppColors = staticCompositionLocalOf { DarkColors }

val OklchIndigo: Color
  @Composable get() = LocalAppColors.current.oklchPrimary
val OklchEmerald: Color
  @Composable get() = LocalAppColors.current.oklchSuccess
val OklchEmeraldSoft: Color
  @Composable get() = LocalAppColors.current.oklchSuccess.copy(alpha = 0.16f)
val OklchAmber: Color
  @Composable get() = LocalAppColors.current.oklchWarning
val OklchAmberSoft: Color
  @Composable get() = LocalAppColors.current.oklchWarning.copy(alpha = 0.16f)
val OklchCoral: Color
  @Composable get() = LocalAppColors.current.oklchDanger
val OklchCoralSoft: Color
  @Composable get() = LocalAppColors.current.oklchDanger.copy(alpha = 0.16f)
val OklchCyan: Color
  @Composable get() = LocalAppColors.current.oklchFocus
val OklchCyanSoft: Color
  @Composable get() = LocalAppColors.current.oklchFocus.copy(alpha = 0.16f)
val OklchPurple: Color
  @Composable get() = LocalAppColors.current.oklchPurple
val OklchPurpleSoft: Color
  @Composable get() = LocalAppColors.current.oklchPurple.copy(alpha = 0.16f)

val PaperBackground: Color
  @Composable get() = LocalAppColors.current.paperBackground
val PaperDotColor: Color
  @Composable get() = LocalAppColors.current.paperDotColor
val InkPrimary: Color
  @Composable get() = LocalAppColors.current.inkPrimary
val InkSecondary: Color
  @Composable get() = LocalAppColors.current.inkSecondary
val InkMuted: Color
  @Composable get() = LocalAppColors.current.inkMuted
val CardBackground: Color
  @Composable get() = LocalAppColors.current.cardBackground
val CardBorder: Color
  @Composable get() = LocalAppColors.current.cardBorder
val PillBackgroundDark: Color
  @Composable get() = LocalAppColors.current.pillBackgroundDark
val PillTextDark: Color
  @Composable get() = LocalAppColors.current.pillTextDark
val ProgressBarTrack: Color
  @Composable get() = LocalAppColors.current.progressBarTrack
val ProgressBarFilled: Color
  @Composable get() = LocalAppColors.current.progressBarFilled
val AccentTerracotta: Color
  @Composable get() = LocalAppColors.current.accentTerracotta
val AccentOrange: Color
  @Composable get() = LocalAppColors.current.accentOrange
val AccentYellowHighlight: Color
  @Composable get() = LocalAppColors.current.accentYellowHighlight
val AccentRed: Color
  @Composable get() = LocalAppColors.current.accentRed
val ChipBorder: Color
  @Composable get() = LocalAppColors.current.chipBorder
val ChipUnselected: Color
  @Composable get() = LocalAppColors.current.chipUnselected
val AppleBlue: Color
  @Composable get() = LocalAppColors.current.oklchPrimary
val AppleGreen: Color
  @Composable get() = LocalAppColors.current.oklchSuccess
val AppleOrange: Color
  @Composable get() = LocalAppColors.current.oklchWarning
val PrimaryAccent: Color
  @Composable get() = LocalAppColors.current.oklchPrimary
val OklchPrimaryToken: Color
  @Composable get() = LocalAppColors.current.oklchPrimary
val OklchSuccessToken: Color
  @Composable get() = LocalAppColors.current.oklchSuccess
val OklchWarningToken: Color
  @Composable get() = LocalAppColors.current.oklchWarning
val OklchDangerToken: Color
  @Composable get() = LocalAppColors.current.oklchDanger
val OklchFocusToken: Color
  @Composable get() = LocalAppColors.current.oklchFocus
val OklchPurpleToken: Color
  @Composable get() = LocalAppColors.current.oklchPurple
val SurfaceCardToken: Color
  @Composable get() = LocalAppColors.current.surfaceCard
val SurfaceElevatedToken: Color
  @Composable get() = LocalAppColors.current.surfaceElevated
