package com.vanta.studio.core

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.R
import kotlinx.coroutines.launch

/* ------------------------------------------------------------------------------------------------
 * VANTA design tokens.
 *
 * Three curated palettes: Void (the house gallery), Dusk (plum night), Gallery (warm paper).
 * Type is a two-script system: DM Serif Display + Amiri for display, IBM Plex Sans /
 * IBM Plex Sans Arabic for interface, IBM Plex Mono for catalogue metadata.
 * ---------------------------------------------------------------------------------------------- */

enum class VantaTheme(val key: String) {
  VOID("void"), DUSK("dusk"), GALLERY("gallery");

  companion object {
    fun of(key: String?): VantaTheme = entries.firstOrNull { it.key == key } ?: VOID
  }
}

@Immutable
data class VantaPalette(
  val isLight: Boolean,
  val background: Color,
  val surface: Color,
  val raised: Color,
  val ink: Color,
  val muted: Color,
  val dim: Color,
  val accent: Color,
  val onAccent: Color,
  val hairline: Color,
  val glass: Color,
  val glassStrong: Color,
  val scrim: Color,
  val danger: Color,
  val success: Color,
)

private val Void = VantaPalette(
  isLight = false,
  background = Color(0xFF08080A),
  surface = Color(0xFF0E0E12),
  raised = Color(0xFF16161C),
  ink = Color(0xFFF4EFE6),
  muted = Color(0xFFA8A29A),
  dim = Color(0xFF6E6A65),
  accent = Color(0xFFE8A44C),
  onAccent = Color(0xFF171008),
  hairline = Color(0x14FFFFFF),
  glass = Color(0x1FFFFFFF),
  glassStrong = Color(0x33FFFFFF),
  scrim = Color(0xFF08080A),
  danger = Color(0xFFE07A5F),
  success = Color(0xFF8FC0A9),
)

private val Dusk = VantaPalette(
  isLight = false,
  background = Color(0xFF0B0710),
  surface = Color(0xFF130D19),
  raised = Color(0xFF1D1426),
  ink = Color(0xFFF7EDE4),
  muted = Color(0xFFB3A3B2),
  dim = Color(0xFF7B6A79),
  accent = Color(0xFFE9BC77),
  onAccent = Color(0xFF1B1206),
  hairline = Color(0x18FFFFFF),
  glass = Color(0x1FFFFFFF),
  glassStrong = Color(0x33FFFFFF),
  scrim = Color(0xFF0B0710),
  danger = Color(0xFFE2867A),
  success = Color(0xFF9BC7A9),
)

private val Gallery = VantaPalette(
  isLight = true,
  background = Color(0xFFF2ECE2),
  surface = Color(0xFFEAE2D5),
  raised = Color(0xFFFCF7EF),
  ink = Color(0xFF1B1713),
  muted = Color(0xFF5D554B),
  dim = Color(0xFF8B8175),
  accent = Color(0xFFA9551C),
  onAccent = Color(0xFFFFF8EE),
  hairline = Color(0x1F000000),
  glass = Color(0x1A000000),
  glassStrong = Color(0x33000000),
  scrim = Color(0xFFF2ECE2),
  danger = Color(0xFFA63B25),
  success = Color(0xFF3F6B52),
)

fun paletteFor(theme: VantaTheme): VantaPalette = when (theme) {
  VantaTheme.VOID -> Void
  VantaTheme.DUSK -> Dusk
  VantaTheme.GALLERY -> Gallery
}

/* ----------------------------------------------------------------- fonts ------------------------ */

private val DisplayLatin = FontFamily(Font(R.font.dm_serif_display, FontWeight.Normal))

private val UiLatin = FontFamily(
  Font(R.font.ibm_plex_sans, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300), FontVariation.width(100f))),
  Font(R.font.ibm_plex_sans, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400), FontVariation.width(100f))),
  Font(R.font.ibm_plex_sans, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500), FontVariation.width(100f))),
  Font(R.font.ibm_plex_sans, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600), FontVariation.width(100f))),
)

private val MonoLatin = FontFamily(
  Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
  Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
)

private val DisplayArabic = FontFamily(
  Font(R.font.amiri_regular, FontWeight.Normal),
  Font(R.font.amiri_bold, FontWeight.Bold),
)

private val UiArabic = FontFamily(
  Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
  Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
)

@Immutable
data class VantaType(
  val displayXl: TextStyle,
  val displayLg: TextStyle,
  val displayMd: TextStyle,
  val titleLg: TextStyle,
  val titleMd: TextStyle,
  val titleSm: TextStyle,
  val body: TextStyle,
  val bodySm: TextStyle,
  val label: TextStyle,
  val meta: TextStyle,
  val numeral: TextStyle,
)

fun typeFor(isArabic: Boolean): VantaType {
  val display = if (isArabic) DisplayArabic else DisplayLatin
  val ui = if (isArabic) UiArabic else UiLatin
  val mono = if (isArabic) UiArabic else MonoLatin
  val track = if (isArabic) 0.sp else 0.16.sp
  val metaTrack = if (isArabic) 0.sp else 0.5.sp
  val leading = if (isArabic) 1.16f else 1f

  return VantaType(
    displayXl = TextStyle(
      fontFamily = display, fontWeight = if (isArabic) FontWeight.Bold else FontWeight.Normal,
      fontSize = if (isArabic) 38.sp else 42.sp,
      lineHeight = (if (isArabic) 56 else 44).sp,
      letterSpacing = if (isArabic) 0.sp else (-0.6).sp,
      color = Color.Unspecified,
    ),
    displayLg = TextStyle(
      fontFamily = display, fontWeight = if (isArabic) FontWeight.Bold else FontWeight.Normal,
      fontSize = if (isArabic) 32.sp else 34.sp,
      lineHeight = (if (isArabic) 48 else 38).sp,
      letterSpacing = if (isArabic) 0.sp else (-0.4).sp,
    ),
    displayMd = TextStyle(
      fontFamily = display, fontWeight = if (isArabic) FontWeight.Bold else FontWeight.Normal,
      fontSize = if (isArabic) 25.sp else 26.sp,
      lineHeight = (if (isArabic) 38 else 30).sp,
      letterSpacing = if (isArabic) 0.sp else (-0.3).sp,
    ),
    titleLg = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 20.sp,
      lineHeight = (26 * leading).sp, letterSpacing = if (isArabic) 0.sp else (-0.1).sp,
    ),
    titleMd = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 17.sp,
      lineHeight = (24 * leading).sp, letterSpacing = 0.sp,
    ),
    titleSm = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = 14.5.sp,
      lineHeight = (21 * leading).sp, letterSpacing = 0.sp,
    ),
    body = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Normal, fontSize = if (isArabic) 15.5.sp else 15.sp,
      lineHeight = (if (isArabic) 27 else 24).sp, letterSpacing = 0.sp,
    ),
    bodySm = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Normal, fontSize = 13.sp,
      lineHeight = (if (isArabic) 22 else 20).sp, letterSpacing = 0.sp,
    ),
    label = TextStyle(
      fontFamily = ui, fontWeight = FontWeight.Medium, fontSize = if (isArabic) 11.sp else 9.5.sp,
      lineHeight = (if (isArabic) 17 else 14).sp, letterSpacing = track,
    ),
    meta = TextStyle(
      fontFamily = mono, fontWeight = FontWeight.Normal, fontSize = if (isArabic) 11.sp else 10.sp,
      lineHeight = (if (isArabic) 17 else 15).sp, letterSpacing = metaTrack,
    ),
    numeral = TextStyle(
      fontFamily = display, fontWeight = FontWeight.Normal,
      fontSize = 38.sp, lineHeight = 38.sp, letterSpacing = 0.sp,
    ),
  )
}

/* --------------------------------------------------------------- composition locals -------------- */

@Immutable
data class SystemBars(val top: Dp, val bottom: Dp)

@Immutable
data class VantaTokens(
  val theme: VantaTheme,
  val palette: VantaPalette,
  val type: VantaType,
  val language: String,
  val isRtl: Boolean,
  val motion: Boolean,
)

val LocalVanta = compositionLocalOf {
  VantaTokens(VantaTheme.VOID, Void, typeFor(false), "en", false, true)
}

val LocalSystemBars = compositionLocalOf { SystemBars(0.dp, 0.dp) }

class VantaSnackbar(
  private val host: androidx.compose.material3.SnackbarHostState,
  private val scope: kotlinx.coroutines.CoroutineScope,
) {
  fun show(message: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    scope.launch {
      val result = host.showSnackbar(
        message = message,
        actionLabel = actionLabel,
        duration = androidx.compose.material3.SnackbarDuration.Short,
      )
      if (result == androidx.compose.material3.SnackbarResult.ActionPerformed) onAction?.invoke()
    }
  }
}

val LocalSnackbar = compositionLocalOf<VantaSnackbar?> { null }

val LocalHaptics = compositionLocalOf<(Boolean) -> Unit> { {} }

/* ----------------------------------------------------------------- motion ------------------------ */

object VantaMotion {
  const val Fast = 180
  const val Base = 280
  const val Slow = 460
  val EaseOut = CubicBezierEasing(0.22f, 0.9f, 0.24f, 1f)
  val EaseInOut = CubicBezierEasing(0.6f, 0.0f, 0.2f, 1f)
  fun <T> tween(duration: Int = Base) = tween<T>(durationMillis = duration, easing = EaseOut)
  fun <T> press() = spring<T>(dampingRatio = 0.55f, stiffness = Spring.StiffnessMediumLow)
}

/** Scale-on-press feedback. Mirrors no layout; safe in RTL. */
fun Modifier.pressScale(
  pressedScale: Float = 0.972f,
  source: MutableInteractionSource? = null,
): Modifier = composed {
  val interaction = source ?: remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  graphicsLayer {
    val s = if (pressed) pressedScale else 1f
    scaleX = s
    scaleY = s
  }
}

/* ----------------------------------------------------------------- shapes ------------------------ */

val VantaShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(16.dp),
  large = RoundedCornerShape(24.dp),
  extraLarge = RoundedCornerShape(32.dp),
)

val CardShape: Shape = RoundedCornerShape(20.dp)
val SheetShape: Shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
val PillShape: Shape = RoundedCornerShape(percent = 50)

/* ----------------------------------------------------------------- theme ------------------------- */

@Composable
fun VantaTheme(
  theme: VantaTheme,
  language: String,
  motion: Boolean = true,
  content: @Composable () -> Unit,
) {
  val palette = paletteFor(theme)
  val isArabic = language == "ar"
  val type = remember(isArabic) { typeFor(isArabic) }
  val tokens = remember(theme, isArabic, motion) {
    VantaTokens(theme, palette, type, language, isArabic, motion)
  }
  val scheme = if (palette.isLight) {
    lightColorScheme(
      primary = palette.accent, onPrimary = palette.onAccent,
      secondary = palette.muted, onSecondary = palette.ink,
      background = palette.background, onBackground = palette.ink,
      surface = palette.surface, onSurface = palette.ink,
      surfaceVariant = palette.raised, onSurfaceVariant = palette.muted,
      surfaceContainer = palette.surface, surfaceContainerHigh = palette.raised,
      surfaceContainerHighest = palette.raised, surfaceContainerLow = palette.background,
      outline = palette.dim, outlineVariant = palette.hairline,
      error = palette.danger, onError = palette.onAccent,
      scrim = Color.Black,
    )
  } else {
    darkColorScheme(
      primary = palette.accent, onPrimary = palette.onAccent,
      secondary = palette.muted, onSecondary = palette.ink,
      background = palette.background, onBackground = palette.ink,
      surface = palette.surface, onSurface = palette.ink,
      surfaceVariant = palette.raised, onSurfaceVariant = palette.muted,
      surfaceContainer = palette.surface, surfaceContainerHigh = palette.raised,
      surfaceContainerHighest = palette.raised, surfaceContainerLow = palette.background,
      outline = palette.dim, outlineVariant = palette.hairline,
      error = palette.danger, onError = palette.onAccent,
      scrim = Color.Black,
    )
  }
  val typography = remember(type) {
    Typography(
      displayLarge = type.displayXl,
      displayMedium = type.displayLg,
      displaySmall = type.displayMd,
      headlineLarge = type.displayMd,
      headlineMedium = type.titleLg,
      titleLarge = type.titleLg,
      titleMedium = type.titleMd,
      titleSmall = type.titleSm,
      bodyLarge = type.body,
      bodyMedium = type.bodySm,
      labelLarge = type.label,
      labelMedium = type.label,
      labelSmall = type.meta,
    )
  }
  androidx.compose.runtime.CompositionLocalProvider(
    LocalVanta provides tokens,
  ) {
    MaterialTheme(colorScheme = scheme, typography = typography, shapes = VantaShapes, content = content)
  }
}

fun leadingFor(isArabic: Boolean): Float = if (isArabic) 1.16f else 1f

fun hairline(alpha: Float = 1f): Dp = 1.dp
