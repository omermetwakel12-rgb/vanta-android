package com.vanta.studio.core

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Hand-drawn line iconography. 24×24, 1.5 stroke, round joins — the same weight as the
 * hairline rules used across the catalogue, so icons read as part of the page, not as chrome.
 */
object VantaIcons {

  private fun line(
    name: String,
    mirror: Boolean = false,
    stroke: Float = 1.5f,
    block: PathBuilder.() -> Unit,
  ): ImageVector = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror,
  ).apply {
    path(
      stroke = SolidColor(Color.White),
      strokeLineWidth = stroke,
      strokeLineCap = StrokeCap.Round,
      strokeLineJoin = StrokeJoin.Round,
      pathFillType = PathFillType.NonZero,
      pathBuilder = block,
    )
  }.build()

  private fun solid(name: String, block: PathBuilder.() -> Unit): ImageVector = ImageVector.Builder(
    name = name, defaultWidth = 24.dp, defaultHeight = 24.dp,
    viewportWidth = 24f, viewportHeight = 24f,
  ).apply {
    path(fill = SolidColor(Color.White), pathBuilder = block)
  }.build()

  val Compass: ImageVector by lazy {
    line("compass") {
      moveTo(12f, 3f); curveTo(16.97f, 3f, 21f, 7.03f, 21f, 12f)
      curveTo(21f, 16.97f, 16.97f, 21f, 12f, 21f); curveTo(7.03f, 21f, 3f, 16.97f, 3f, 12f)
      curveTo(3f, 7.03f, 7.03f, 3f, 12f, 3f); close()
      moveTo(15.2f, 8.8f); lineTo(13.4f, 13.4f); lineTo(8.8f, 15.2f)
      lineTo(10.6f, 10.6f); close()
    }
  }

  val Explore: ImageVector by lazy {
    line("explore") {
      moveTo(2.8f, 18f); lineTo(8.4f, 9.4f); lineTo(12.2f, 14.2f); lineTo(15.6f, 8.6f); lineTo(21.2f, 18f)
      moveTo(17.4f, 5.6f); curveTo(18.1f, 5.6f, 18.6f, 6.1f, 18.6f, 6.8f)
      curveTo(18.6f, 7.5f, 18.1f, 8f, 17.4f, 8f); curveTo(16.7f, 8f, 16.2f, 7.5f, 16.2f, 6.8f)
      curveTo(16.2f, 6.1f, 16.7f, 5.6f, 17.4f, 5.6f); close()
    }
  }

  val Layers: ImageVector by lazy {
    line("layers") {
      moveTo(12f, 3.2f); lineTo(20.6f, 7.6f); lineTo(12f, 12f); lineTo(3.4f, 7.6f); close()
      moveTo(3.4f, 12f); lineTo(12f, 16.4f); lineTo(20.6f, 12f)
      moveTo(3.4f, 16.4f); lineTo(12f, 20.8f); lineTo(20.6f, 16.4f)
    }
  }

  val Profile: ImageVector by lazy {
    line("profile") {
      moveTo(12f, 3.6f); curveTo(14.1f, 3.6f, 15.8f, 5.3f, 15.8f, 7.4f)
      curveTo(15.8f, 9.5f, 14.1f, 11.2f, 12f, 11.2f); curveTo(9.9f, 11.2f, 8.2f, 9.5f, 8.2f, 7.4f)
      curveTo(8.2f, 5.3f, 9.9f, 3.6f, 12f, 3.6f); close()
      moveTo(4.6f, 20.4f); curveTo(4.6f, 16.3f, 7.9f, 13.6f, 12f, 13.6f)
      curveTo(16.1f, 13.6f, 19.4f, 16.3f, 19.4f, 20.4f)
    }
  }

  val ArrowLeft: ImageVector by lazy {
    line("arrow_left", mirror = true) {
      moveTo(19.4f, 12f); lineTo(4.8f, 12f)
      moveTo(11f, 5.4f); lineTo(4.4f, 12f); lineTo(11f, 18.6f)
    }
  }

  val ArrowRight: ImageVector by lazy {
    line("arrow_right", mirror = true) {
      moveTo(4.6f, 12f); lineTo(19.2f, 12f)
      moveTo(12.6f, 5.4f); lineTo(19.2f, 12f); lineTo(12.6f, 18.6f)
    }
  }

  val ArrowUpRight: ImageVector by lazy {
    line("arrow_up_right", mirror = true) {
      moveTo(7f, 17f); lineTo(17f, 7f)
      moveTo(8.6f, 7f); lineTo(17f, 7f); lineTo(17f, 15.4f)
    }
  }

  val ChevronDown: ImageVector by lazy {
    line("chevron_down") { moveTo(5.6f, 9f); lineTo(12f, 15.4f); lineTo(18.4f, 9f) }
  }

  val ChevronRight: ImageVector by lazy {
    line("chevron_right", mirror = true) { moveTo(9f, 5.6f); lineTo(15.4f, 12f); lineTo(9f, 18.4f) }
  }

  val Heart: ImageVector by lazy {
    solid("heart") {
      moveTo(12f, 20.4f); lineTo(4.4f, 13f)
      curveTo(1.9f, 10.5f, 2.6f, 6.4f, 5.8f, 5.1f)
      curveTo(8.1f, 4.2f, 10.6f, 5.1f, 12f, 7.2f)
      curveTo(13.4f, 5.1f, 15.9f, 4.2f, 18.2f, 5.1f)
      curveTo(21.4f, 6.4f, 22.1f, 10.5f, 19.6f, 13f)
      close()
    }
  }

  val HeartOutline: ImageVector by lazy {
    line("heart_outline") {
      moveTo(12f, 20f); lineTo(4.9f, 13.1f)
      curveTo(2.6f, 10.8f, 3.2f, 7f, 6.2f, 5.8f)
      curveTo(8.4f, 4.9f, 10.8f, 5.8f, 12f, 7.8f)
      curveTo(13.2f, 5.8f, 15.6f, 4.9f, 17.8f, 5.8f)
      curveTo(20.8f, 7f, 21.4f, 10.8f, 19.1f, 13.1f)
      close()
    }
  }

  val Search: ImageVector by lazy {
    line("search") {
      moveTo(10.8f, 3.6f); curveTo(14.8f, 3.6f, 18f, 6.8f, 18f, 10.8f)
      curveTo(18f, 14.8f, 14.8f, 18f, 10.8f, 18f); curveTo(6.8f, 18f, 3.6f, 14.8f, 3.6f, 10.8f)
      curveTo(3.6f, 6.8f, 6.8f, 3.6f, 10.8f, 3.6f); close()
      moveTo(15.8f, 15.8f); lineTo(20.4f, 20.4f)
    }
  }

  val Close: ImageVector by lazy {
    line("close") { moveTo(6f, 6f); lineTo(18f, 18f); moveTo(18f, 6f); lineTo(6f, 18f) }
  }

  val Sliders: ImageVector by lazy {
    line("sliders") {
      moveTo(3.6f, 7.4f); lineTo(20.4f, 7.4f); moveTo(3.6f, 16.6f); lineTo(20.4f, 16.6f)
      moveTo(9.4f, 7.4f); curveTo(10.2f, 7.4f, 10.8f, 8f, 10.8f, 8.8f)
      curveTo(10.8f, 9.6f, 10.2f, 10.2f, 9.4f, 10.2f); curveTo(8.6f, 10.2f, 8f, 9.6f, 8f, 8.8f)
      curveTo(8f, 8f, 8.6f, 7.4f, 9.4f, 7.4f); close()
      moveTo(15.2f, 13.8f); curveTo(16f, 13.8f, 16.6f, 14.4f, 16.6f, 15.2f)
      curveTo(16.6f, 16f, 16f, 16.6f, 15.2f, 16.6f); curveTo(14.4f, 16.6f, 13.8f, 16f, 13.8f, 15.2f)
      curveTo(13.8f, 14.4f, 14.4f, 13.8f, 15.2f, 13.8f); close()
    }
  }

  val Grid: ImageVector by lazy {
    line("grid") {
      moveTo(4f, 4f); lineTo(10f, 4f); lineTo(10f, 10f); lineTo(4f, 10f); close()
      moveTo(14f, 4f); lineTo(20f, 4f); lineTo(20f, 10f); lineTo(14f, 10f); close()
      moveTo(4f, 14f); lineTo(10f, 14f); lineTo(10f, 20f); lineTo(4f, 20f); close()
      moveTo(14f, 14f); lineTo(20f, 14f); lineTo(20f, 20f); lineTo(14f, 20f); close()
    }
  }

  val List: ImageVector by lazy {
    line("list") {
      moveTo(4f, 6.4f); lineTo(4.01f, 6.4f); moveTo(8f, 6.4f); lineTo(20f, 6.4f)
      moveTo(4f, 12f); lineTo(4.01f, 12f); moveTo(8f, 12f); lineTo(20f, 12f)
      moveTo(4f, 17.6f); lineTo(4.01f, 17.6f); moveTo(8f, 17.6f); lineTo(20f, 17.6f)
    }
  }

  val Check: ImageVector by lazy {
    line("check", stroke = 1.8f) { moveTo(4.8f, 12.4f); lineTo(9.8f, 17.4f); lineTo(19.2f, 6.6f) }
  }

  val Plus: ImageVector by lazy {
    line("plus") { moveTo(12f, 4.8f); lineTo(12f, 19.2f); moveTo(4.8f, 12f); lineTo(19.2f, 12f) }
  }

  val Minus: ImageVector by lazy {
    line("minus") { moveTo(4.8f, 12f); lineTo(19.2f, 12f) }
  }

  val Share: ImageVector by lazy {
    line("share") {
      moveTo(12f, 3.4f); lineTo(12f, 14.6f)
      moveTo(8f, 7.2f); lineTo(12f, 3.2f); lineTo(16f, 7.2f)
      moveTo(6f, 11.4f); lineTo(5f, 11.4f); lineTo(5f, 20.4f); lineTo(19f, 20.4f); lineTo(19f, 11.4f); lineTo(18f, 11.4f)
    }
  }

  val Trash: ImageVector by lazy {
    line("trash") {
      moveTo(4.4f, 6.6f); lineTo(19.6f, 6.6f)
      moveTo(9.2f, 6.6f); lineTo(9.2f, 4.4f); lineTo(14.8f, 4.4f); lineTo(14.8f, 6.6f)
      moveTo(6.4f, 6.6f); lineTo(7.3f, 20f); lineTo(16.7f, 20f); lineTo(17.6f, 6.6f)
      moveTo(10.4f, 10.2f); lineTo(10.7f, 16.4f); moveTo(13.6f, 10.2f); lineTo(13.3f, 16.4f)
    }
  }

  val Globe: ImageVector by lazy {
    line("globe") {
      moveTo(12f, 3.4f); curveTo(16.75f, 3.4f, 20.6f, 7.25f, 20.6f, 12f)
      curveTo(20.6f, 16.75f, 16.75f, 20.6f, 12f, 20.6f); curveTo(7.25f, 20.6f, 3.4f, 16.75f, 3.4f, 12f)
      curveTo(3.4f, 7.25f, 7.25f, 3.4f, 12f, 3.4f); close()
      moveTo(3.6f, 12f); lineTo(20.4f, 12f)
      moveTo(12f, 3.4f); curveTo(14.3f, 5.6f, 15.4f, 8.7f, 15.4f, 12f)
      curveTo(15.4f, 15.3f, 14.3f, 18.4f, 12f, 20.6f)
      curveTo(9.7f, 18.4f, 8.6f, 15.3f, 8.6f, 12f)
      curveTo(8.6f, 8.7f, 9.7f, 5.6f, 12f, 3.4f); close()
    }
  }

  val Moon: ImageVector by lazy {
    line("moon") {
      moveTo(20f, 14.4f); curveTo(18.9f, 14.9f, 17.7f, 15.2f, 16.4f, 15.2f)
      curveTo(12.1f, 15.2f, 8.6f, 11.7f, 8.6f, 7.4f)
      curveTo(8.6f, 6.1f, 8.9f, 4.9f, 9.4f, 3.8f)
      curveTo(5.7f, 5.1f, 3f, 8.6f, 3f, 12.8f); curveTo(3f, 17.9f, 7.1f, 22f, 12.2f, 22f)
      curveTo(16.4f, 22f, 19.9f, 19.3f, 21.2f, 15.6f); curveTo(20.8f, 15.3f, 20.4f, 14.9f, 20f, 14.4f); close()
    }
  }

  val Sun: ImageVector by lazy {
    line("sun") {
      moveTo(12f, 7.6f); curveTo(14.4f, 7.6f, 16.4f, 9.6f, 16.4f, 12f)
      curveTo(16.4f, 14.4f, 14.4f, 16.4f, 12f, 16.4f); curveTo(9.6f, 16.4f, 7.6f, 14.4f, 7.6f, 12f)
      curveTo(7.6f, 9.6f, 9.6f, 7.6f, 12f, 7.6f); close()
      moveTo(12f, 2.4f); lineTo(12f, 4.6f); moveTo(12f, 19.4f); lineTo(12f, 21.6f)
      moveTo(2.4f, 12f); lineTo(4.6f, 12f); moveTo(19.4f, 12f); lineTo(21.6f, 12f)
      moveTo(5.2f, 5.2f); lineTo(6.8f, 6.8f); moveTo(17.2f, 17.2f); lineTo(18.8f, 18.8f)
      moveTo(18.8f, 5.2f); lineTo(17.2f, 6.8f); moveTo(6.8f, 17.2f); lineTo(5.2f, 18.8f)
    }
  }

  val Bell: ImageVector by lazy {
    line("bell") {
      moveTo(12f, 3.2f); curveTo(15.4f, 3.2f, 18f, 5.9f, 18f, 9.2f)
      lineTo(18f, 13.4f); lineTo(19.8f, 16.6f); lineTo(4.2f, 16.6f); lineTo(6f, 13.4f)
      lineTo(6f, 9.2f); curveTo(6f, 5.9f, 8.6f, 3.2f, 12f, 3.2f); close()
      moveTo(9.6f, 19.2f); curveTo(10f, 20.3f, 10.9f, 20.8f, 12f, 20.8f)
      curveTo(13.1f, 20.8f, 14f, 20.3f, 14.4f, 19.2f)
    }
  }

  val Sparkle: ImageVector by lazy {
    line("sparkle") {
      moveTo(12f, 3f); lineTo(13.6f, 9.2f); lineTo(19.8f, 10.8f); lineTo(13.6f, 12.4f)
      lineTo(12f, 18.6f); lineTo(10.4f, 12.4f); lineTo(4.2f, 10.8f); lineTo(10.4f, 9.2f); close()
      moveTo(18.4f, 15.4f); lineTo(19f, 17.4f); lineTo(21f, 18f); lineTo(19f, 18.6f)
      lineTo(18.4f, 20.6f); lineTo(17.8f, 18.6f); lineTo(15.8f, 18f); lineTo(17.8f, 17.4f); close()
    }
  }

  val Info: ImageVector by lazy {
    line("info") {
      moveTo(12f, 3.4f); curveTo(16.75f, 3.4f, 20.6f, 7.25f, 20.6f, 12f)
      curveTo(20.6f, 16.75f, 16.75f, 20.6f, 12f, 20.6f); curveTo(7.25f, 20.6f, 3.4f, 16.75f, 3.4f, 12f)
      curveTo(3.4f, 7.25f, 7.25f, 3.4f, 12f, 3.4f); close()
      moveTo(12f, 10.8f); lineTo(12f, 16.6f)
      moveTo(12f, 7.6f); lineTo(12.01f, 7.6f)
    }
  }

  val Pencil: ImageVector by lazy {
    line("pencil") {
      moveTo(4.4f, 19.6f); lineTo(5.4f, 15.2f); lineTo(15.8f, 4.8f); lineTo(19.2f, 8.2f); lineTo(8.8f, 18.6f); close()
      moveTo(14f, 6.6f); lineTo(17.4f, 10f)
    }
  }

  val Diamond: ImageVector by lazy {
    line("diamond") { moveTo(12f, 2.8f); lineTo(21.2f, 12f); lineTo(12f, 21.2f); lineTo(2.8f, 12f); close() }
  }

  val Pin: ImageVector by lazy {
    line("pin") {
      moveTo(12f, 21f); curveTo(12f, 21f, 18.4f, 14.9f, 18.4f, 9.6f)
      curveTo(18.4f, 6.06f, 15.54f, 3.2f, 12f, 3.2f); curveTo(8.46f, 3.2f, 5.6f, 6.06f, 5.6f, 9.6f)
      curveTo(5.6f, 14.9f, 12f, 21f, 12f, 21f); close()
      moveTo(12f, 7.4f); curveTo(13.2f, 7.4f, 14.2f, 8.4f, 14.2f, 9.6f)
      curveTo(14.2f, 10.8f, 13.2f, 11.8f, 12f, 11.8f); curveTo(10.8f, 11.8f, 9.8f, 10.8f, 9.8f, 9.6f)
      curveTo(9.8f, 8.4f, 10.8f, 7.4f, 12f, 7.4f); close()
    }
  }
}
