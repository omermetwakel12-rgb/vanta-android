package com.vanta.studio.core

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * The VANTA plate system.
 *
 * Every discovery is visualised as an original, procedurally generated "plate": a duotone sky,
 * a sun with atmospheric bloom, layered ridge silhouettes with rim light, a terrain motif and
 * film grain. Plates are deterministic (seed), vector-drawn, offline and weightless — no
 * bitmaps, no remote imagery, and no two plates repeat.
 */

enum class Terrain { PEAKS, DUNES, COAST, FOREST, ICE, SALT, RUINS }

@Immutable
data class PlatePalette(
  val skyTop: Color,
  val skyMid: Color,
  val skyBottom: Color,
  val sun: Color,
  val ridgeFar: Color,
  val ridgeMid: Color,
  val ridgeNear: Color,
  val haze: Color,
  val accent: Color,
  val night: Boolean = false,
)

object PlatePalettes {
  val Glacier = PlatePalette(
    skyTop = Color(0xFF06121C), skyMid = Color(0xFF12303E), skyBottom = Color(0xFF35697A),
    sun = Color(0xFFEAF8FA), ridgeFar = Color(0xFF0D2431), ridgeMid = Color(0xFF081A24),
    ridgeNear = Color(0xFF041018), haze = Color(0xFF8FC8D6), accent = Color(0xFFB7E2E8), night = true,
  )
  val Ember = PlatePalette(
    skyTop = Color(0xFF1A0A05), skyMid = Color(0xFF5C2610), skyBottom = Color(0xFFB85C22),
    sun = Color(0xFFFFD79A), ridgeFar = Color(0xFF3A1A0C), ridgeMid = Color(0xFF241007),
    ridgeNear = Color(0xFF120703), haze = Color(0xFFE8A44C), accent = Color(0xFFF2C078),
  )
  val DuskRose = PlatePalette(
    skyTop = Color(0xFF140A14), skyMid = Color(0xFF3E1B2C), skyBottom = Color(0xFF7A3A44),
    sun = Color(0xFFF5CDB6), ridgeFar = Color(0xFF2A1220), ridgeMid = Color(0xFF1B0B14),
    ridgeNear = Color(0xFF0F060B), haze = Color(0xFFDCA0A6), accent = Color(0xFFF0C9C4), night = true,
  )
  val MoonCoast = PlatePalette(
    skyTop = Color(0xFF050A16), skyMid = Color(0xFF16233D), skyBottom = Color(0xFF2F4568),
    sun = Color(0xFFE4ECF9), ridgeFar = Color(0xFF0B1526), ridgeMid = Color(0xFF08101C),
    ridgeNear = Color(0xFF040A12), haze = Color(0xFF9FB6D8), accent = Color(0xFFC8D8F0), night = true,
  )
  val Pine = PlatePalette(
    skyTop = Color(0xFF04100C), skyMid = Color(0xFF0F2A22), skyBottom = Color(0xFF24503E),
    sun = Color(0xFFD8EED8), ridgeFar = Color(0xFF0A1F19), ridgeMid = Color(0xFF071610),
    ridgeNear = Color(0xFF030D0A), haze = Color(0xFF8FC0A9), accent = Color(0xFFB6DCC4), night = true,
  )
  val Sand = PlatePalette(
    skyTop = Color(0xFF2A1A10), skyMid = Color(0xFF6E4A2A), skyBottom = Color(0xFFC08A4E),
    sun = Color(0xFFFFE6BE), ridgeFar = Color(0xFF3E2A1A), ridgeMid = Color(0xFF291A0F),
    ridgeNear = Color(0xFF160E08), haze = Color(0xFFE2B884), accent = Color(0xFFF7D9A8),
  )
  val Salt = PlatePalette(
    skyTop = Color(0xFF0E161D), skyMid = Color(0xFF3A4A52), skyBottom = Color(0xFF97ADB3),
    sun = Color(0xFFFFF4E4), ridgeFar = Color(0xFF1C2A31), ridgeMid = Color(0xFF141F25),
    ridgeNear = Color(0xFF0B1216), haze = Color(0xFFC6D4D6), accent = Color(0xFFE8EFF0),
  )
  val Obsidian = PlatePalette(
    skyTop = Color(0xFF070709), skyMid = Color(0xFF1A1A20), skyBottom = Color(0xFF35353D),
    sun = Color(0xFFE8A44C), ridgeFar = Color(0xFF121216), ridgeMid = Color(0xFF0C0C10),
    ridgeNear = Color(0xFF060608), haze = Color(0xFF8A8A94), accent = Color(0xFFE8A44C), night = true,
  )
  val IceBlue = PlatePalette(
    skyTop = Color(0xFF03101A), skyMid = Color(0xFF0C2C3C), skyBottom = Color(0xFF1E6074),
    sun = Color(0xFFD6F6FF), ridgeFar = Color(0xFF0A202B), ridgeMid = Color(0xFF071720),
    ridgeNear = Color(0xFF030C12), haze = Color(0xFF9FD4E4), accent = Color(0xFFCDEEF6), night = true,
  )
  val Violet = PlatePalette(
    skyTop = Color(0xFF0B0617), skyMid = Color(0xFF241040), skyBottom = Color(0xFF4C2463),
    sun = Color(0xFFEBD0FF), ridgeFar = Color(0xFF170C28), ridgeMid = Color(0xFF10081C),
    ridgeNear = Color(0xFF07040D), haze = Color(0xFFC3A0DC), accent = Color(0xFFE0C4F2), night = true,
  )
  val Terra = PlatePalette(
    skyTop = Color(0xFF180C08), skyMid = Color(0xFF4A2018), skyBottom = Color(0xFF93422F),
    sun = Color(0xFFFFC99C), ridgeFar = Color(0xFF2C150F), ridgeMid = Color(0xFF1D0D09),
    ridgeNear = Color(0xFF100605), haze = Color(0xFFD99578), accent = Color(0xFFF0B694),
  )
  val Steel = PlatePalette(
    skyTop = Color(0xFF0A0D10), skyMid = Color(0xFF23303A), skyBottom = Color(0xFF4E6572),
    sun = Color(0xFFE6EEF2), ridgeFar = Color(0xFF141E25), ridgeMid = Color(0xFF0D151A),
    ridgeNear = Color(0xFF060A0D), haze = Color(0xFF9FB2BC), accent = Color(0xFFD2DEE4), night = true,
  )
}

@Immutable
data class PlateSpec(
  val palette: PlatePalette,
  val terrain: Terrain,
  val seed: Int,
  val horizon: Float = 0.63f,
  val sunX: Float = 0.72f,
  val sunY: Float = 0.30f,
  val sunSize: Float = 0.055f,
  val animateLight: Boolean = false,
)

@Composable
fun PlateArt(
  spec: PlateSpec,
  modifier: Modifier = Modifier,
  contentDescription: String? = null,
) {
  val motion = LocalVanta.current.motion
  val animated = spec.animateLight && motion
  val phase: Float = if (animated) {
    val transition = rememberInfiniteTransition(label = "plate-light")
    val p by transition.animateFloat(
      initialValue = 0f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(
        animation = tween(durationMillis = 18_000, easing = LinearEasing),
        repeatMode = RepeatMode.Reverse,
      ),
      label = "light",
    )
    p
  } else {
    0f
  }

  Canvas(
    modifier = if (contentDescription != null) {
      modifier.semantics { this.contentDescription = contentDescription }
    } else {
      modifier
    }
  ) {
    drawPlate(spec, phase)
  }
}

/* ------------------------------------------------------------------------------------------------ */

private class Ridge(
  val fill: Path,
  val crest: Path,
  val body: Brush,
  val veil: Color,
  val rimBrush: Brush,
  val hazeTop: Float,
)

private fun darken(color: Color, amount: Float): Color = Color(
  red = color.red * (1f - amount),
  green = color.green * (1f - amount),
  blue = color.blue * (1f - amount),
  alpha = color.alpha,
)

fun DrawScope.drawPlate(spec: PlateSpec, phase: Float) {
  val w = size.width
  val h = size.height
  if (w < 2f || h < 2f) return

  val pal = spec.palette
  val horizonY = h * spec.horizon
  val sun = Offset(w * spec.sunX, h * spec.sunY)
  val sunR = h * spec.sunSize
  val unit = (h / 800f).coerceIn(0.55f, 3.4f)

  /* sky */
  drawRect(
    brush = Brush.verticalGradient(
      0f to pal.skyTop,
      0.52f to pal.skyMid,
      1f to pal.skyBottom,
      startY = 0f,
      endY = horizonY * 1.16f,
    ),
    size = Size(w, horizonY * 1.16f),
  )

  /* atmospheric glow at the horizon */
  val glowR = w * 0.95f
  drawCircle(
    brush = Brush.radialGradient(
      0f to pal.accent.copy(alpha = 0.17f),
      0.45f to pal.accent.copy(alpha = 0.06f),
      1f to pal.accent.copy(alpha = 0f),
      center = Offset(sun.x, horizonY * 1.02f),
      radius = glowR,
    ),
    radius = glowR,
    center = Offset(sun.x, horizonY * 1.02f),
  )

  /* stars */
  if (pal.night) {
    val starRand = Random(spec.seed * 31 + 7)
    repeat(46) {
      val x = starRand.nextFloat() * w
      val y = starRand.nextFloat() * horizonY * 0.78f
      val r = (0.35f + starRand.nextFloat() * 0.75f) * unit * 0.85f
      val a = 0.04f + starRand.nextFloat() * 0.20f
      drawCircle(Color.White.copy(alpha = a), radius = r, center = Offset(x, y))
    }
    repeat(3) {
      val x = starRand.nextFloat() * w
      val y = starRand.nextFloat() * horizonY * 0.55f
      drawCircle(pal.sun.copy(alpha = 0.05f), radius = 4.5f * unit, center = Offset(x, y))
      drawCircle(pal.sun.copy(alpha = 0.42f), radius = 1.1f * unit, center = Offset(x, y))
    }
  }

  /* soft clouds: radial fades, no hard edges */
  val cloudRand = Random(spec.seed * 13 + 3)
  repeat(2) { i ->
    val cy = horizonY * (0.18f + 0.22f * i)
    val ch = h * (0.012f + cloudRand.nextFloat() * 0.012f)
    val cw = w * (0.55f + cloudRand.nextFloat() * 0.3f)
    val cx = cloudRand.nextFloat() * w
    drawOval(
      brush = Brush.radialGradient(
        0f to pal.haze.copy(alpha = 0.055f),
        0.5f to pal.haze.copy(alpha = 0.03f),
        1f to pal.haze.copy(alpha = 0f),
        center = Offset(cx, cy),
        radius = cw * 0.5f,
      ),
      topLeft = Offset(cx - cw * 0.4f, cy - ch),
      size = Size(cw * 0.8f, ch * 2f),
    )
  }

  /* sun: soft-edged disc, wide bloom */
  val pulse = 1f + 0.03f * sin(phase * PI.toFloat())
  val bloomR = sunR * 4.2f * pulse
  drawCircle(
    brush = Brush.radialGradient(
      0f to pal.sun.copy(alpha = 0.22f),
      0.32f to pal.sun.copy(alpha = 0.09f),
      1f to pal.sun.copy(alpha = 0f),
      center = sun,
      radius = bloomR,
    ),
    radius = bloomR,
    center = sun,
  )
  drawCircle(
    brush = Brush.radialGradient(
      0f to Color.White.copy(alpha = 0.90f),
      0.45f to pal.sun.copy(alpha = 1f),
      0.86f to pal.sun.copy(alpha = 0.92f),
      1f to pal.sun.copy(alpha = 0f),
      center = sun,
      radius = sunR,
    ),
    radius = sunR,
    center = sun,
  )
  /* ridges, far to near */
  val ridges = ArrayList<Ridge>(3)
  for (i in 0 until 3) {
    val rr = Random(spec.seed + i * 977)
    val baseline = horizonY + h * (0.05f * i) - h * 0.005f
    val amp = h * (0.03f + 0.05f * i) * when (spec.terrain) {
      Terrain.PEAKS -> 1.25f
      Terrain.RUINS -> 0.65f
      Terrain.SALT -> 0.35f
      Terrain.COAST -> 0.8f
      else -> 0.9f
    }
    val color = when (i) {
      0 -> pal.ridgeFar
      1 -> pal.ridgeMid
      else -> pal.ridgeNear
    }
    val jagged = spec.terrain == Terrain.PEAKS
    val crest = buildCrest(w, baseline, amp, rr, jagged)
    val fill = Path().apply {
      addPath(crest)
      lineTo(w, h + 4f)
      lineTo(0f, h + 4f)
      close()
    }
    val body = Brush.verticalGradient(
      listOf(color, color.copy(alpha = 0.98f), darken(color, 0.38f)),
      startY = baseline - amp,
      endY = h,
    )
    val rim = Brush.horizontalGradient(
      0f to pal.accent.copy(alpha = 0.03f),
      (spec.sunX - 0.22f).coerceIn(0f, 1f) to pal.accent.copy(alpha = 0.12f + 0.06f * (2 - i)),
      spec.sunX.coerceIn(0f, 1f) to pal.accent.copy(alpha = 0.32f - 0.07f * i),
      1f to pal.accent.copy(alpha = 0.02f),
      startX = 0f, endX = w,
    )
    ridges.add(
      Ridge(
        fill = fill,
        crest = crest,
        body = body,
        veil = pal.haze.copy(alpha = 0.17f - 0.055f * i),
        rimBrush = rim,
        hazeTop = baseline - h * 0.19f,
      )
    )
  }

  ridges.forEachIndexed { i, ridge ->
    drawRect(
      brush = Brush.verticalGradient(
        0f to pal.haze.copy(alpha = 0f),
        1f to pal.haze.copy(alpha = 0.11f - 0.025f * i),
        startY = ridge.hazeTop,
        endY = horizonY + h * 0.07f,
      ),
      topLeft = Offset(0f, ridge.hazeTop),
      size = Size(w, (horizonY + h * 0.07f) - ridge.hazeTop),
    )
    drawPath(ridge.fill, brush = ridge.body)
    if (i < 2) drawPath(ridge.fill, color = ridge.veil)
    drawPath(
      ridge.crest,
      color = pal.accent.copy(alpha = 0.07f - 0.015f * i),
      style = Stroke(width = 4f * unit, cap = StrokeCap.Round),
    )
    drawPath(
      ridge.crest,
      brush = ridge.rimBrush,
      style = Stroke(width = 1.4f * unit, cap = StrokeCap.Round),
    )
  }

  /* terrain motif */
  when (spec.terrain) {
    Terrain.COAST -> drawCoast(pal, w, h, horizonY, sun, phase, spec.seed)
    Terrain.DUNES -> drawDunes(pal, w, h, horizonY, sun, spec.seed)
    Terrain.SALT -> drawSalt(pal, w, h, horizonY, sun, sunR, phase, spec.seed)
    Terrain.FOREST -> drawForest(pal, w, h, horizonY, spec.seed)
    Terrain.ICE -> drawIce(pal, w, h, horizonY, spec.seed)
    Terrain.RUINS -> drawRuins(pal, w, h, horizonY, spec.seed)
    Terrain.PEAKS -> drawPeakFaces(pal, w, h, horizonY, spec.seed)
  }

  /* vignette */
  drawRect(
    brush = Brush.radialGradient(
      0.42f to Color.Transparent,
      1f to Color.Black.copy(alpha = 0.40f),
      center = Offset(w * 0.5f, h * 0.44f),
      radius = maxOf(w, h) * 0.74f,
    )
  )

  /* grain */
  drawRect(brush = GrainBrush, alpha = 0.5f)
}

private fun buildCrest(
  w: Float,
  baseline: Float,
  amp: Float,
  rand: Random,
  jagged: Boolean,
): Path {
  val path = Path()
  if (jagged) {
    val points = 16 + rand.nextInt(6)
    val phase = rand.nextFloat() * 6.283f
    val dominant = 2 + rand.nextInt(points - 4)
    path.moveTo(0f, baseline - 0.1f * amp)
    for (i in 1 until points) {
      val x = w * i / (points - 1).toFloat()
      val ridgeShape = kotlin.math.abs(sin(i * 0.9f + phase))
      val dominantBoost = if (i == dominant) 1.35f else 1f
      val hgt = (0.18f + 0.72f * ridgeShape) * dominantBoost
      path.lineTo(x, baseline - hgt.coerceAtMost(1.05f) * amp)
    }
    path.lineTo(w, baseline)
  } else {
    val f1 = 0.7f + rand.nextFloat() * 1.1f
    val f2 = 1.7f + rand.nextFloat() * 1.6f
    val f3 = 3.4f + rand.nextFloat() * 2.4f
    val f4 = 6.1f + rand.nextFloat() * 2.8f
    val p1 = rand.nextFloat() * 6.283f
    val p2 = rand.nextFloat() * 6.283f
    val p3 = rand.nextFloat() * 6.283f
    val p4 = rand.nextFloat() * 6.283f
    val samples = 56
    for (i in 0..samples) {
      val t = i / samples.toFloat()
      val x = w * t
      val n = (sin(t * f1 * 6.283f + p1) * 0.42f +
        sin(t * f2 * 6.283f + p2) * 0.28f +
        sin(t * f3 * 6.283f + p3) * 0.19f +
        sin(t * f4 * 6.283f + p4) * 0.11f)
      val y = baseline - (n * 0.5f + 0.5f) * amp
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
  }
  return path
}

private fun DrawScope.drawCoast(
  pal: PlatePalette, w: Float, h: Float, horizonY: Float, sun: Offset, phase: Float, seed: Int,
) {
  val waterTop = horizonY + h * 0.02f
  drawRect(
    brush = Brush.verticalGradient(
      0f to pal.ridgeNear.copy(alpha = 0f),
      1f to pal.ridgeNear.copy(alpha = 0.6f),
      startY = waterTop - h * 0.03f, endY = waterTop + h * 0.01f,
    ),
    topLeft = Offset(0f, waterTop - h * 0.03f),
    size = Size(w, h * 0.04f),
  )
  drawRect(
    brush = Brush.verticalGradient(
      0f to pal.ridgeNear.copy(alpha = 0.55f),
      0.35f to pal.ridgeNear,
      1f to Color(0xFF03070A),
      startY = waterTop, endY = h,
    ),
    topLeft = Offset(0f, waterTop),
    size = Size(w, h - waterTop),
  )
  val colW = w * (0.16f + 0.02f * sin(phase * PI.toFloat()))
  drawRect(
    brush = Brush.horizontalGradient(
      0f to pal.sun.copy(alpha = 0f),
      0.5f to pal.sun.copy(alpha = 0.20f),
      1f to pal.sun.copy(alpha = 0f),
      startX = sun.x - colW, endX = sun.x + colW,
    ),
    topLeft = Offset(sun.x - colW, waterTop),
    size = Size(colW * 2f, h - waterTop),
  )
  val rand = Random(seed + 41)
  repeat(7) { i ->
    val y = waterTop + (h - waterTop) * (0.08f + i * 0.12f)
    val rw = w * (0.03f + rand.nextFloat() * 0.11f)
    drawOval(
      color = pal.sun.copy(alpha = 0.16f - i * 0.018f),
      topLeft = Offset(sun.x - rw, y - 1.2f),
      size = Size(rw * 2f, 2.4f + rand.nextFloat() * 1.6f),
    )
  }
  val headland = Path().apply {
    moveTo(0f, waterTop + h * 0.02f)
    lineTo(0f, waterTop - h * 0.09f)
    lineTo(w * 0.10f, waterTop - h * 0.11f)
    lineTo(w * 0.20f, waterTop - h * 0.045f)
    lineTo(w * 0.30f, waterTop + h * 0.01f)
    close()
  }
  drawPath(headland, color = pal.ridgeNear.copy(alpha = 0.9f))
}

private fun DrawScope.drawDunes(pal: PlatePalette, w: Float, h: Float, horizonY: Float, sun: Offset, seed: Int) {
  val rand = Random(seed + 19)
  repeat(3) { i ->
    val base = horizonY + h * (0.10f + i * 0.10f)
    val amp = h * (0.05f + i * 0.012f)
    val ph = rand.nextFloat() * 6f
    val freq = 1.2f + rand.nextFloat() * 1.4f
    val path = Path()
    val samples = 40
    path.moveTo(0f, h)
    for (s in 0..samples) {
      val t = s / samples.toFloat()
      val y = base - (sin(t * freq * 6.283f + ph) * 0.5f + 0.5f) * amp
      path.lineTo(w * t, y)
    }
    path.lineTo(w, h)
    path.close()
    val top = if (i == 0) pal.ridgeMid else if (i == 1) pal.ridgeNear else Color(0xFF0A0604)
    drawPath(path, brush = Brush.verticalGradient(
      listOf(top.copy(alpha = 0.98f), Color(0xFF070404)),
      startY = base - amp, endY = h,
    ))
    val crest = Path()
    for (s in 0..samples) {
      val t = s / samples.toFloat()
      val y = base - (sin(t * freq * 6.283f + ph) * 0.5f + 0.5f) * amp
      if (s == 0) crest.moveTo(w * t, y) else crest.lineTo(w * t, y)
    }
    drawPath(
      crest,
      brush = Brush.horizontalGradient(
        0f to pal.accent.copy(alpha = 0.04f),
        sun.x / w to pal.accent.copy(alpha = 0.22f),
        1f to pal.accent.copy(alpha = 0.02f),
        startX = 0f, endX = w,
      ),
      style = Stroke(width = 1.4f),
    )
  }
}

private fun DrawScope.drawSalt(
  pal: PlatePalette, w: Float, h: Float, horizonY: Float, sun: Offset, sunR: Float, phase: Float, seed: Int,
) {
  val plane = horizonY + h * 0.03f
  drawRect(
    brush = Brush.verticalGradient(
      0f to pal.skyBottom.copy(alpha = 0.75f),
      0.25f to pal.ridgeNear.copy(alpha = 0.9f),
      1f to Color(0xFF05090B),
      startY = plane, endY = h,
    ),
    topLeft = Offset(0f, plane),
    size = Size(w, h - plane),
  )
  drawCircle(
    brush = Brush.radialGradient(
      0f to pal.sun.copy(alpha = 0.35f),
      1f to pal.sun.copy(alpha = 0f),
      center = Offset(sun.x, plane + (plane - sun.y) * 0.25f),
      radius = sunR * 2.6f,
    ),
    radius = sunR * 2.6f,
    center = Offset(sun.x, plane + (plane - sun.y) * 0.25f),
  )
  val rand = Random(seed + 71)
  val crack = Color.White.copy(alpha = 0.10f)
  repeat(11) {
    val y = plane + (h - plane) * (0.06f + rand.nextFloat() * 0.9f)
    val depth = (y - plane) / (h - plane)
    val x = rand.nextFloat() * w
    val len = w * (0.05f + depth * 0.22f) * (0.5f + rand.nextFloat())
    val path = Path().apply {
      moveTo(x, y)
      lineTo(x + len * 0.4f, y - h * 0.008f * depth)
      lineTo(x + len, y + h * 0.004f * depth)
    }
    drawPath(path, color = crack, style = Stroke(width = 0.8f + depth))
  }
  val shimmer = 0.5f + 0.5f * sin(phase * PI.toFloat())
  drawOval(
    color = pal.sun.copy(alpha = 0.10f + 0.06f * shimmer),
    topLeft = Offset(sun.x - w * 0.06f, plane + (h - plane) * 0.30f),
    size = Size(w * 0.12f, h * 0.012f),
  )
}

private fun DrawScope.drawForest(pal: PlatePalette, w: Float, h: Float, horizonY: Float, seed: Int) {
  val rand = Random(seed + 23)
  repeat(18) { i ->
    val depth = if (i % 3 == 0) 0.55f else 1f
    val x = rand.nextFloat() * w
    val base = horizonY + h * (0.08f + rand.nextFloat() * 0.16f)
    val height = h * (0.10f + rand.nextFloat() * 0.22f) * depth
    val width = w * (0.004f + rand.nextFloat() * 0.006f) * depth
    val trunk = Path().apply {
      moveTo(x - width, base)
      lineTo(x - width * 0.35f, base - height)
      lineTo(x + width * 0.35f, base - height)
      lineTo(x + width, base)
      close()
    }
    val ink = if (depth < 1f) pal.ridgeMid else Color(0xFF030B09)
    drawPath(trunk, color = ink)
    if (depth >= 1f) {
      val canopy = Path().apply {
        moveTo(x, base - height - h * 0.085f)
        lineTo(x - width * 5.2f, base - height * 0.55f)
        lineTo(x + width * 5.2f, base - height * 0.55f)
        close()
      }
      drawPath(canopy, color = ink)
    }
  }
  drawRect(
    brush = Brush.verticalGradient(
      listOf(pal.haze.copy(alpha = 0.12f), pal.haze.copy(alpha = 0f)),
      startY = horizonY, endY = horizonY + h * 0.14f,
    ),
    topLeft = Offset(0f, horizonY),
    size = Size(w, h * 0.14f),
  )
}

private fun DrawScope.drawIce(pal: PlatePalette, w: Float, h: Float, horizonY: Float, seed: Int) {
  val rand = Random(seed + 53)
  val shelfTop = horizonY + h * 0.13f
  val samples = 34
  fun shelfY(t: Float): Float =
    shelfTop - sin(t * 5.1f + 1.2f) * h * 0.018f - sin(t * 10.7f + 2.4f) * h * 0.007f

  val shelf = Path().apply {
    moveTo(0f, h + 4f)
    lineTo(0f, shelfY(0f))
    for (i in 1..samples) lineTo(w * i / samples.toFloat(), shelfY(i / samples.toFloat()))
    lineTo(w, h + 4f)
    close()
  }
  drawPath(
    shelf,
    brush = Brush.verticalGradient(
      listOf(pal.ridgeNear.copy(alpha = 0.96f), Color(0xFF03090C)),
      startY = shelfTop - h * 0.03f, endY = h,
    ),
  )
  val edge = Path().apply {
    moveTo(0f, shelfY(0f))
    for (i in 1..samples) lineTo(w * i / samples.toFloat(), shelfY(i / samples.toFloat()))
  }
  drawPath(edge, color = pal.accent.copy(alpha = 0.20f), style = Stroke(width = 1.3f))

  repeat(5) {
    val t = 0.08f + rand.nextFloat() * 0.84f
    val y = shelfY(t) + h * (0.015f + rand.nextFloat() * 0.06f)
    val len = w * (0.05f + rand.nextFloat() * 0.16f)
    val x0 = (w * t - len * 0.4f).coerceIn(0f, w - len)
    drawLine(
      color = pal.accent.copy(alpha = 0.10f),
      start = Offset(x0, y),
      end = Offset(x0 + len, y + h * 0.01f),
      strokeWidth = 1.1f,
    )
  }

}

private fun DrawScope.drawRuins(pal: PlatePalette, w: Float, h: Float, horizonY: Float, seed: Int) {
  val rand = Random(seed + 89)
  val base = horizonY + h * 0.16f
  val color = Color(0xFF090605).copy(alpha = 0.95f)
  repeat(4) { i ->
    val x = w * (0.12f + i * 0.19f + rand.nextFloat() * 0.03f)
    val cw = w * (0.035f + rand.nextFloat() * 0.02f)
    val ch = h * (0.14f + rand.nextFloat() * 0.13f)
    val top = base - ch
    val column = Path().apply {
      moveTo(x, base)
      lineTo(x, top)
      lineTo(x + cw, top)
      lineTo(x + cw, base)
      close()
    }
    drawPath(column, color = color)
    drawRect(
      color = color,
      topLeft = Offset(x - cw * 0.16f, top - h * 0.012f),
      size = Size(cw * 1.32f, h * 0.012f),
    )
    drawLine(
      color = pal.accent.copy(alpha = 0.16f),
      start = Offset(x + cw, top),
      end = Offset(x + cw, base),
      strokeWidth = 1.2f,
    )
  }
  val ax = w * 0.66f
  val aw = w * 0.17f
  val ah = h * 0.20f
  val arch = Path().apply {
    moveTo(ax, base)
    lineTo(ax, base - ah * 0.55f)
    cubicTo(ax, base - ah * 1.05f, ax + aw, base - ah * 1.05f, ax + aw, base - ah * 0.55f)
    lineTo(ax + aw, base)
    lineTo(ax + aw * 0.82f, base)
    lineTo(ax + aw * 0.82f, base - ah * 0.55f)
    cubicTo(ax + aw * 0.82f, base - ah * 0.78f, ax + aw * 0.18f, base - ah * 0.78f, ax + aw * 0.18f, base - ah * 0.55f)
    lineTo(ax + aw * 0.18f, base)
    close()
  }
  drawPath(arch, color = color)
}

private fun DrawScope.drawPeakFaces(pal: PlatePalette, w: Float, h: Float, horizonY: Float, seed: Int) {
  val rand = Random(seed + 101)
  repeat(4) {
    val cx = w * (0.1f + rand.nextFloat() * 0.8f)
    val base = horizonY + h * (0.06f + rand.nextFloat() * 0.16f)
    val height = h * (0.10f + rand.nextFloat() * 0.16f)
    val half = w * (0.05f + rand.nextFloat() * 0.09f)
    val face = Path().apply {
      moveTo(cx, base - height)
      lineTo(cx + half, base)
      lineTo(cx + half * 0.2f, base)
      close()
    }
    drawPath(face, color = Color.Black.copy(alpha = 0.20f))
    drawLine(
      color = pal.accent.copy(alpha = 0.18f),
      start = Offset(cx, base - height),
      end = Offset(cx - half * 0.1f, base),
      strokeWidth = 1f,
    )
  }
}

/* ----------------------------------------------------------------- grain ------------------------ */

private val GrainBrush: Brush by lazy {
  val grainSize = 128
  val rnd = Random(7)
  val pixels = IntArray(grainSize * grainSize) {
    val a = rnd.nextInt(0, 30)
    (a shl 24) or 0x00FFFFFF
  }
  val bitmap = android.graphics.Bitmap.createBitmap(pixels, grainSize, grainSize, android.graphics.Bitmap.Config.ARGB_8888)
  val image = bitmap.asImageBitmap()
  object : ShaderBrush() {
    override fun createShader(size: Size): Shader =
      ImageShader(image, TileMode.Repeated, TileMode.Repeated)
  }
}

/* ----------------------------------------------------------------- presets ---------------------- */

fun plateSpec(
  palette: PlatePalette,
  terrain: Terrain,
  seed: Int,
  variant: Int = 0,
  animateLight: Boolean = false,
): PlateSpec {
  val r = Random(seed + variant * 613)
  val horizon = when (terrain) {
    Terrain.COAST, Terrain.SALT -> 0.55f + r.nextFloat() * 0.06f
    Terrain.DUNES -> 0.60f + r.nextFloat() * 0.08f
    else -> 0.62f + r.nextFloat() * 0.08f
  }
  return PlateSpec(
    palette = palette,
    terrain = terrain,
    seed = seed + variant * 97,
    horizon = horizon,
    sunX = 0.24f + r.nextFloat() * 0.52f,
    sunY = 0.20f + r.nextFloat() * 0.18f,
    sunSize = 0.026f + r.nextFloat() * 0.016f,
    animateLight = animateLight,
  )
}
