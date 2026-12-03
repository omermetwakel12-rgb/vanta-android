package com.vanta.studio.core

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vanta.studio.data.Chapter
import com.vanta.studio.data.Discovery
import com.vanta.studio.data.Localized
import com.vanta.studio.data.SortKey
import com.vanta.studio.data.effortLabel
import com.vanta.studio.data.terrainLabel

/* ------------------------------------------------------------------ text ------------------------- */

@Composable
fun Meta(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = LocalVanta.current.palette.dim,
  uppercase: Boolean = true,
  maxLines: Int = 1,
) {
  val t = LocalVanta.current
  Text(
    text = if (uppercase && !t.isRtl) text.uppercase() else text,
    style = t.type.label,
    color = color,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@Composable
fun Mono(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = LocalVanta.current.palette.dim,
  maxLines: Int = 1,
) {
  val t = LocalVanta.current
  Text(
    text = text,
    style = t.type.meta,
    color = color,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@Composable
fun Display(
  text: String,
  modifier: Modifier = Modifier,
  style: androidx.compose.ui.text.TextStyle = LocalVanta.current.type.displayMd,
  color: Color = LocalVanta.current.palette.ink,
  align: TextAlign = TextAlign.Start,
  maxLines: Int = Int.MAX_VALUE,
) {
  Text(
    text = text,
    style = style,
    color = color,
    textAlign = align,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

@Composable
fun Body(
  text: String,
  modifier: Modifier = Modifier,
  color: Color = LocalVanta.current.palette.muted,
  style: androidx.compose.ui.text.TextStyle = LocalVanta.current.type.body,
  align: TextAlign = TextAlign.Start,
  maxLines: Int = Int.MAX_VALUE,
) {
  Text(
    text = text,
    style = style,
    color = color,
    textAlign = align,
    maxLines = maxLines,
    overflow = TextOverflow.Ellipsis,
    modifier = modifier,
  )
}

fun Localized.text(language: String): String = of(language)

/* ------------------------------------------------------------------ rules ------------------------ */

@Composable
fun Rule(modifier: Modifier = Modifier, color: Color = LocalVanta.current.palette.hairline) {
  Spacer(modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
fun SectionHead(
  title: String,
  modifier: Modifier = Modifier,
  kicker: String? = null,
  trailing: String? = null,
  onTrailing: (() -> Unit)? = null,
) {
  val t = LocalVanta.current
  Column(modifier.fillMaxWidth()) {
    Rule()
    Spacer(Modifier.height(14.dp))
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
      Column(Modifier.weight(1f)) {
        if (kicker != null) {
          Meta(kicker, color = t.palette.accent)
          Spacer(Modifier.height(4.dp))
        }
        Text(title, style = t.type.displayMd, color = t.palette.ink)
      }
      if (trailing != null && onTrailing != null) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier
            .clip(PillShape)
            .clickable(onClick = onTrailing)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
          Meta(trailing, color = t.palette.muted)
          Spacer(Modifier.width(6.dp))
          Icon(VantaIcons.ArrowRight, null, tint = t.palette.muted, modifier = Modifier.size(13.dp))
        }
      }
    }
    Spacer(Modifier.height(14.dp))
  }
}

/* ------------------------------------------------------------------ buttons ---------------------- */

@Composable
fun GlassButton(
  icon: ImageVector,
  contentDescription: String?,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 42.dp,
  iconSize: Dp = 18.dp,
  tint: Color = LocalVanta.current.palette.ink,
  strong: Boolean = false,
) {
  val t = LocalVanta.current
  val interaction = remember { MutableInteractionSource() }
  Box(
    modifier = modifier
      .size(size)
      .pressScale(0.9f, interaction)
      .clip(CircleShape)
      .background(if (strong) t.palette.glassStrong else t.palette.glass)
      .border(1.dp, t.palette.hairline, CircleShape)
      .clickable(interactionSource = interaction, indication = null, onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, contentDescription, tint = tint, modifier = Modifier.size(iconSize))
  }
}

@Composable
fun PrimaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  enabled: Boolean = true,
) {
  val t = LocalVanta.current
  val interaction = remember { MutableInteractionSource() }
  val bg by animateColorAsState(
    if (enabled) t.palette.accent else t.palette.raised,
    animationSpec = VantaMotion.tween(), label = "btn-bg",
  )
  val fg = if (enabled) t.palette.onAccent else t.palette.dim
  Row(
    modifier = modifier
      .height(54.dp)
      .pressScale(0.975f, interaction)
      .clip(PillShape)
      .background(bg)
      .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
      .padding(horizontal = 26.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Text(
      text,
      style = t.type.titleSm.copy(fontWeight = FontWeight.SemiBold),
      color = fg,
      maxLines = 1,
    )
    if (icon != null) {
      Spacer(Modifier.width(10.dp))
      Icon(icon, null, tint = fg, modifier = Modifier.size(16.dp))
    }
  }
}

@Composable
fun GhostButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
) {
  val t = LocalVanta.current
  val interaction = remember { MutableInteractionSource() }
  Row(
    modifier = modifier
      .height(50.dp)
      .pressScale(0.975f, interaction)
      .clip(PillShape)
      .border(1.dp, t.palette.hairline, PillShape)
      .clickable(interactionSource = interaction, indication = null, onClick = onClick)
      .padding(horizontal = 22.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != null) {
      Icon(icon, null, tint = t.palette.muted, modifier = Modifier.size(15.dp))
      Spacer(Modifier.width(9.dp))
    }
    Text(text, style = t.type.titleSm, color = t.palette.ink, maxLines = 1)
  }
}

@Composable
fun TextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = LocalVanta.current.palette.accent) {
  val t = LocalVanta.current
  Text(
    text = text,
    style = t.type.titleSm,
    color = color,
    maxLines = 1,
    modifier = modifier
      .clip(PillShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 6.dp, vertical = 8.dp),
  )
}

/* ------------------------------------------------------------------ chips ------------------------ */

@Composable
fun Chip(
  text: String,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  leading: ImageVector? = null,
) {
  val t = LocalVanta.current
  val bg by animateColorAsState(
    if (selected) t.palette.accent else Color.Transparent,
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "chip-bg",
  )
  val border by animateColorAsState(
    if (selected) Color.Transparent else t.palette.hairline,
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "chip-border",
  )
  val fg by animateColorAsState(
    if (selected) t.palette.onAccent else t.palette.muted,
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "chip-fg",
  )
  Row(
    modifier = modifier
      .clip(PillShape)
      .background(bg)
      .border(1.dp, border, PillShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 15.dp, vertical = 9.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (leading != null) {
      Icon(leading, null, tint = fg, modifier = Modifier.size(13.dp))
      Spacer(Modifier.width(7.dp))
    }
    Text(text, style = t.type.label.copy(fontWeight = FontWeight.Medium), color = fg, maxLines = 1)
  }
}

@Composable
fun Toggle(
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
) {
  val t = LocalVanta.current
  val track by animateColorAsState(
    if (checked) t.palette.accent else t.palette.raised,
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "track",
  )
  val pad by animateDpAsState(if (checked) 23.dp else 3.dp, VantaMotion.press(), label = "thumb")
  val interaction = remember { MutableInteractionSource() }
  Box(
    modifier = modifier
      .size(width = 46.dp, height = 26.dp)
      .clip(PillShape)
      .background(track)
      .border(1.dp, if (checked) Color.Transparent else t.palette.hairline, PillShape)
      .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onCheckedChange(!checked) },
  ) {
    Box(
      Modifier
        .padding(start = pad, top = 3.dp)
        .size(20.dp)
        .clip(CircleShape)
        .background(if (checked) t.palette.onAccent else t.palette.dim),
    )
  }
}

@Composable
fun Segmented(
  options: List<Pair<String, String>>,
  selectedKey: String,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = LocalVanta.current
  Row(
    modifier = modifier
      .clip(PillShape)
      .background(t.palette.raised)
      .border(1.dp, t.palette.hairline, PillShape)
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    options.forEach { (key, label) ->
      val active = key == selectedKey
      val bg by animateColorAsState(
        if (active) t.palette.ink else Color.Transparent,
        animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "seg-bg",
      )
      val fg by animateColorAsState(
        if (active) t.palette.background else t.palette.muted,
        animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "seg-fg",
      )
      Box(
        Modifier
          .weight(1f)
          .clip(PillShape)
          .background(bg)
          .clickable { onSelect(key) }
          .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(label, style = t.type.label.copy(fontWeight = FontWeight.SemiBold), color = fg, maxLines = 1)
      }
    }
  }
}

/* ------------------------------------------------------------------ art + cards ------------------ */

@Composable
fun ArtScrim(
  modifier: Modifier = Modifier,
  bottom: Float = 0.92f,
  top: Float = 0.30f,
  color: Color = LocalVanta.current.palette.scrim,
) {
  Box(
    modifier.fillMaxSize().background(
      Brush.verticalGradient(
        0f to color.copy(alpha = top),
        0.42f to Color.Transparent,
        1f to color.copy(alpha = bottom),
      )
    )
  )
}

@Composable
fun PlateStamp(plate: String, modifier: Modifier = Modifier, color: Color = Color.White.copy(alpha = 0.72f)) {
  val t = LocalVanta.current
  Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = if (t.isRtl) "لوحة $plate" else "PLATE $plate",
      style = t.type.meta,
      color = color,
    )
    Spacer(Modifier.width(8.dp))
    Spacer(Modifier.width(18.dp).height(1.dp).background(color.copy(alpha = 0.5f)))
  }
}

@Composable
fun SaveButton(
  saved: Boolean,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier,
  size: Dp = 34.dp,
  onDark: Boolean = true,
) {
  val t = LocalVanta.current
  val haptics = LocalHaptics.current
  val scale by animateFloatAsState(if (saved) 1f else 0.92f, VantaMotion.press(), label = "save-scale")
  val tint by animateColorAsState(
    if (saved) t.palette.accent else if (onDark) Color.White.copy(alpha = 0.9f) else t.palette.ink,
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "save-tint",
  )
  Box(
    modifier = modifier
      .size(size)
      .graphicsLayer { scaleX = scale; scaleY = scale }
      .clip(CircleShape)
      .background(if (onDark) Color.Black.copy(alpha = 0.32f) else t.palette.glass)
      .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
      .clickable {
        haptics(false)
        onToggle()
      },
    contentAlignment = Alignment.Center,
  ) {
    Icon(
      imageVector = if (saved) VantaIcons.Heart else VantaIcons.HeartOutline,
      contentDescription = if (saved) {
        if (t.isRtl) "أزل من المحفوظات" else "Remove from saved"
      } else {
        if (t.isRtl) "احفظ اللوحة" else "Save plate"
      },
      tint = tint,
      modifier = Modifier.size(size * 0.45f),
    )
  }
}

@Composable
fun PosterCard(
  discovery: Discovery,
  saved: Boolean,
  onOpen: () -> Unit,
  onToggleSave: () -> Unit,
  modifier: Modifier = Modifier,
  height: Dp = 300.dp,
  width: Dp? = null,
  animateLight: Boolean = false,
) {
  val t = LocalVanta.current
  Box(
    modifier = modifier
      .then(if (width != null) Modifier.width(width) else Modifier.fillMaxWidth())
      .height(height)
      .clip(CardShape)
      .border(1.dp, Color.White.copy(alpha = 0.10f), CardShape)
      .clickable(onClick = onOpen),
  ) {
    PlateArt(
      spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed, animateLight = animateLight),
      modifier = Modifier.matchParentSize(),
      contentDescription = discovery.title.of(t.language),
    )
    ArtScrim(bottom = 0.95f, top = 0.28f)
    Row(
      Modifier.fillMaxWidth().padding(14.dp),
      verticalAlignment = Alignment.Top,
    ) {
      PlateStamp(discovery.plate)
      Spacer(Modifier.weight(1f))
      SaveButton(saved, onToggleSave, size = 32.dp)
    }
    Column(
      Modifier
        .align(Alignment.BottomStart)
        .padding(16.dp),
    ) {
      Meta(terrainLabel(discovery.terrain, t.language) + " · " + discovery.country.of(t.language), color = Color.White.copy(alpha = 0.72f))
      Spacer(Modifier.height(6.dp))
      Text(
        discovery.title.of(t.language),
        style = t.type.displayMd,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun WidePlateCard(
  discovery: Discovery,
  saved: Boolean,
  onOpen: () -> Unit,
  onToggleSave: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = LocalVanta.current
  Column(
    modifier
      .fillMaxWidth()
      .clip(CardShape)
      .background(t.palette.surface)
      .border(1.dp, t.palette.hairline, CardShape)
      .clickable(onClick = onOpen),
  ) {
    Box(Modifier.fillMaxWidth().height(190.dp)) {
      PlateArt(
        spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed),
        modifier = Modifier.matchParentSize(),
        contentDescription = discovery.title.of(t.language),
      )
      ArtScrim(bottom = 0.75f, top = 0.2f)
      Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
        PlateStamp(discovery.plate)
        Spacer(Modifier.weight(1f))
        SaveButton(saved, onToggleSave, size = 32.dp)
      }
    }
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 16.dp)) {
      Meta(terrainLabel(discovery.terrain, t.language) + " · " + discovery.place.of(t.language))
      Spacer(Modifier.height(7.dp))
      Text(discovery.title.of(t.language), style = t.type.displayMd, color = t.palette.ink, maxLines = 2)
      Spacer(Modifier.height(7.dp))
      Text(
        discovery.summary.of(t.language),
        style = t.type.bodySm,
        color = t.palette.muted,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(12.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Mono("${discovery.durationDays} " + if (t.isRtl) "أيام" else "days", color = t.palette.dim)
        Spacer(Modifier.width(14.dp))
        Mono(if (t.isRtl) "${discovery.elevationM} م" else "${discovery.elevationM} m", color = t.palette.dim)
        Spacer(Modifier.weight(1f))
        Icon(VantaIcons.ArrowRight, null, tint = t.palette.dim, modifier = Modifier.size(14.dp))
      }
    }
  }
}

@Composable
fun CompactPlateRow(
  discovery: Discovery,
  saved: Boolean,
  onOpen: () -> Unit,
  onToggleSave: () -> Unit,
  modifier: Modifier = Modifier,
  showRule: Boolean = true,
) {
  val t = LocalVanta.current
  Column(modifier.fillMaxWidth()) {
    Row(
      Modifier
        .fillMaxWidth()
        .clickable(onClick = onOpen)
        .padding(vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        Modifier
          .size(width = 58.dp, height = 68.dp)
          .clip(RoundedCornerShape(10.dp))
          .border(1.dp, t.palette.hairline, RoundedCornerShape(10.dp)),
      ) {
        PlateArt(
          spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed),
          modifier = Modifier.matchParentSize(),
        )
      }
      Spacer(Modifier.width(14.dp))
      Column(Modifier.weight(1f)) {
        Meta(terrainLabel(discovery.terrain, t.language) + " · " + discovery.plate)
        Spacer(Modifier.height(4.dp))
        Text(
          discovery.title.of(t.language),
          style = t.type.titleMd,
          color = t.palette.ink,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(3.dp))
        Text(
          discovery.place.of(t.language) + ", " + discovery.country.of(t.language),
          style = t.type.bodySm,
          color = t.palette.muted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(Modifier.width(8.dp))
      SaveButton(saved, onToggleSave, size = 32.dp, onDark = false)
    }
    if (showRule) Rule()
  }
}

@Composable
fun IndexRow(discovery: Discovery, onClick: () -> Unit, modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  Column(modifier.fillMaxWidth().clickable(onClick = onClick)) {
    Row(
      Modifier.fillMaxWidth().padding(vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        discovery.plate,
        style = t.type.displayMd,
        color = t.palette.dim,
        modifier = Modifier.width(46.dp),
      )
      Column(Modifier.weight(1f)) {
        Text(discovery.title.of(t.language), style = t.type.titleLg, color = t.palette.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(3.dp))
        Meta(discovery.place.of(t.language) + " · " + discovery.country.of(t.language))
      }
      Icon(VantaIcons.ArrowRight, null, tint = t.palette.dim, modifier = Modifier.size(15.dp))
    }
    Rule()
  }
}

@Composable
fun ChapterCard(
  chapter: Chapter,
  count: Int,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = LocalVanta.current
  Box(
    modifier
      .width(176.dp)
      .height(228.dp)
      .clip(CardShape)
      .border(1.dp, Color.White.copy(alpha = 0.10f), CardShape)
      .clickable(onClick = onClick),
  ) {
    PlateArt(
      spec = plateSpec(chapter.palette, chapter.terrains.first(), chapter.seed),
      modifier = Modifier.matchParentSize(),
    )
    ArtScrim(bottom = 0.92f, top = 0.18f)
    Column(Modifier.align(Alignment.BottomStart).padding(15.dp)) {
      Meta(if (t.isRtl) "$count لوحة" else "$count plates", color = Color.White.copy(alpha = 0.62f))
      Spacer(Modifier.height(6.dp))
      Text(chapter.title.of(t.language), style = t.type.displayMd, color = Color.White, maxLines = 2)
      Spacer(Modifier.height(5.dp))
      Text(
        chapter.subtitle.of(t.language),
        style = t.type.bodySm,
        color = Color.White.copy(alpha = 0.68f),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

/* ------------------------------------------------------------------ states ----------------------- */

@Composable
fun EmptyState(
  icon: ImageVector,
  title: String,
  body: String,
  primaryLabel: String,
  onPrimary: () -> Unit,
  modifier: Modifier = Modifier,
  secondaryLabel: String? = null,
  onSecondary: (() -> Unit)? = null,
) {
  val t = LocalVanta.current
  Column(
    modifier.fillMaxWidth().padding(horizontal = 32.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Box(
      Modifier
        .size(96.dp)
        .clip(CircleShape)
        .border(1.dp, t.palette.hairline, CircleShape),
      contentAlignment = Alignment.Center,
    ) {
      Box(
        Modifier.size(64.dp).clip(CircleShape).background(t.palette.accent.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, null, tint = t.palette.accent, modifier = Modifier.size(26.dp))
      }
    }
    Spacer(Modifier.height(26.dp))
    Display(title, style = t.type.displayMd, align = TextAlign.Center)
    Spacer(Modifier.height(10.dp))
    Body(body, color = t.palette.muted, align = TextAlign.Center, style = t.type.bodySm)
    Spacer(Modifier.height(26.dp))
    PrimaryButton(primaryLabel, onPrimary)
    if (secondaryLabel != null && onSecondary != null) {
      Spacer(Modifier.height(6.dp))
      TextAction(secondaryLabel, onSecondary)
    }
  }
}

@Composable
fun StatBlock(value: String, label: String, modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  Column(modifier) {
    Text(value, style = t.type.displayMd, color = t.palette.ink)
    Spacer(Modifier.height(3.dp))
    Meta(label)
  }
}

@Composable
fun SheetGrabber() {
  val t = LocalVanta.current
  Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
    Box(Modifier.width(38.dp).height(4.dp).clip(PillShape).background(t.palette.dim.copy(alpha = 0.5f)))
  }
}

/* ------------------------------------------------------------------ form ------------------------- */

@Composable
fun VantaField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  placeholder: String,
  modifier: Modifier = Modifier,
  error: String? = null,
  supporting: String? = null,
  singleLine: Boolean = true,
  maxChars: Int? = null,
  minHeight: Dp = 0.dp,
  imeAction: ImeAction = ImeAction.Next,
  enabled: Boolean = true,
  testTag: String? = null,
) {
  val t = LocalVanta.current
  val interaction = remember { MutableInteractionSource() }
  val focused by interaction.collectIsFocusedAsState()
  val lineColor by animateColorAsState(
    when {
      error != null -> t.palette.danger
      focused -> t.palette.accent
      else -> t.palette.hairline
    },
    animationSpec = VantaMotion.tween(VantaMotion.Fast), label = "field-line",
  )
  Column(modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
      Meta(label, color = if (error != null) t.palette.danger else t.palette.muted)
      Spacer(Modifier.weight(1f))
      if (maxChars != null) {
        Mono("${value.length}/$maxChars", color = if (value.length >= maxChars) t.palette.accent else t.palette.dim)
      }
    }
    Spacer(Modifier.height(8.dp))
    BasicTextField(
      value = value,
      onValueChange = { next -> if (maxChars == null || next.length <= maxChars) onValueChange(next) },
      enabled = enabled,
      textStyle = t.type.titleMd.copy(color = t.palette.ink),
      cursorBrush = SolidColor(t.palette.accent),
      singleLine = singleLine,
      keyboardOptions = KeyboardOptions(imeAction = imeAction),
      interactionSource = interaction,
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = if (minHeight > 0.dp) minHeight else 0.dp)
        .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
      decorationBox = { inner ->
        Box(
          Modifier
            .fillMaxWidth()
            .heightIn(min = if (singleLine) 0.dp else minHeight)
            .padding(bottom = 10.dp),
        ) {
          if (value.isEmpty()) {
            Text(placeholder, style = t.type.titleMd, color = t.palette.dim, maxLines = if (singleLine) 1 else 3)
          }
          inner()
        }
      },
    )
    Spacer(
      Modifier
        .fillMaxWidth()
        .height(if (focused || error != null) 1.5.dp else 1.dp)
        .background(lineColor),
    )
    AnimatedVisibility(
      visible = error != null || supporting != null,
      enter = fadeIn() + expandVertically(),
      exit = fadeOut() + shrinkVertically(),
    ) {
      Row(Modifier.padding(top = 8.dp)) {
        Text(
          text = error ?: supporting.orEmpty(),
          style = t.type.bodySm,
          color = if (error != null) t.palette.danger else t.palette.dim,
        )
      }
    }
  }
}

/* ------------------------------------------------------------------ dialog ----------------------- */

@Composable
fun VantaDialog(
  onDismiss: () -> Unit,
  content: @Composable ColumnScope.() -> Unit,
) {
  val t = LocalVanta.current
  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    Column(
      Modifier
        .widthIn(max = 360.dp)
        .width(320.dp)
        .clip(RoundedCornerShape(28.dp))
        .background(t.palette.raised)
        .border(1.dp, t.palette.hairline, RoundedCornerShape(28.dp))
        .padding(24.dp),
      content = content,
    )
  }
}

/* ------------------------------------------------------------------ motion helpers --------------- */

/** A quiet entrance: content rises 12dp and fades in, once. */
@Composable
fun Reveal(
  index: Int = 0,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val t = LocalVanta.current
  val anim = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    if (t.motion) anim.animateTo(1f, VantaMotion.tween(VantaMotion.Slow))
    else anim.snapTo(1f)
  }
  val progress = anim.value
  Box(
    modifier.graphicsLayer {
      alpha = progress
      translationY = (1f - progress) * 26f
    }
  ) {
    content()
  }
}

/** Thin film grain, drawn over the app background for a printed, photographic surface. */
fun Modifier.filmGrain(alpha: Float = 0.35f): Modifier = this.drawWithCache {
  val brush = grainBrush()
  onDrawBehind {
    drawRect(brush, alpha = alpha)
  }
}

private var cachedGrain: Brush? = null
private fun grainBrush(): Brush {
  cachedGrain?.let { return it }
  val grainSize = 96
  val rnd = kotlin.random.Random(11)
  val pixels = IntArray(grainSize * grainSize) {
    val a = rnd.nextInt(0, 22)
    (a shl 24) or 0x00FFFFFF
  }
  val bmp = android.graphics.Bitmap.createBitmap(pixels, grainSize, grainSize, android.graphics.Bitmap.Config.ARGB_8888)
  val image = bmp.asImageBitmap()
  val brush = object : ShaderBrush() {
    override fun createShader(size: androidx.compose.ui.geometry.Size) =
      ImageShader(image, TileMode.Repeated, TileMode.Repeated)
  }
  cachedGrain = brush
  return brush
}

@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  if (!t.motion) return
  val transition = rememberInfiniteTransition(label = "aurora")
  val p by transition.animateFloat(
    0f, 1f,
    infiniteRepeatable(tween(26_000, easing = LinearEasing), RepeatMode.Reverse),
    label = "aurora-p",
  )
  Box(
    modifier.fillMaxSize().drawWithCache {
      val accent = t.palette.accent
      onDrawBehind {
        val w = size.width
        val h = size.height
        drawCircle(
          brush = Brush.radialGradient(
            0f to accent.copy(alpha = 0.10f),
            1f to Color.Transparent,
            center = Offset(w * (0.18f + 0.08f * p), h * 0.16f),
            radius = w * 0.62f,
          ),
          radius = w * 0.62f,
          center = Offset(w * (0.18f + 0.08f * p), h * 0.16f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            0f to accent.copy(alpha = 0.05f),
            1f to Color.Transparent,
            center = Offset(w * (0.9f - 0.06f * p), h * 0.42f),
            radius = w * 0.55f,
          ),
          radius = w * 0.55f,
          center = Offset(w * (0.9f - 0.06f * p), h * 0.42f),
        )
      }
    }
  )
}

@Composable
fun SortMenuLabel(sort: SortKey, language: String): String = when (sort) {
  SortKey.CURATED -> if (language == "ar") "منتقى" else "Curated"
  SortKey.AZ -> if (language == "ar") "أبجديًا" else "A–Z"
  SortKey.ELEVATION -> if (language == "ar") "الارتفاع" else "Elevation"
  SortKey.NEWEST -> if (language == "ar") "الأحدث" else "Newest"
}

@Composable
fun EffortLabel(effort: com.vanta.studio.data.Effort): String =
  effortLabel(effort, LocalVanta.current.language)

@Composable
fun FilterCountBadge(count: Int) {
  val t = LocalVanta.current
  if (count <= 0) return
  Box(
    Modifier.size(16.dp).clip(CircleShape).background(t.palette.accent),
    contentAlignment = Alignment.Center,
  ) {
    Text("$count", style = t.type.meta.copy(fontSize = 9.sp), color = t.palette.onAccent)
  }
}
