package com.vanta.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.AuroraBackdrop
import com.vanta.studio.core.Body
import com.vanta.studio.core.ChapterCard
import com.vanta.studio.core.Display
import com.vanta.studio.core.GhostButton
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.IndexRow
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PlateArt
import com.vanta.studio.core.PlateStamp
import com.vanta.studio.core.PosterCard
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Reveal
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SectionHead
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.ArtScrim
import com.vanta.studio.core.plateSpec
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Discovery
import com.vanta.studio.data.VantaState
import com.vanta.studio.data.ltrIsolated
import com.vanta.studio.data.terrainLabel

@Composable
fun HomeScreen(
  state: VantaState,
  bars: SystemBars,
  onOpen: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  onExplore: () -> Unit,
  onChapter: (String) -> Unit,
  onCollection: () -> Unit,
  onProfile: () -> Unit,
  onSearch: () -> Unit,
  onShare: (Discovery) -> Unit,
) {
  val t = LocalVanta.current
  val listState = rememberLazyListState()
  val hero = Atlas.featured
  val savedItems = state.saved.mapNotNull { Atlas.byId[it] }
  val heroHeight = 560.dp

  val scrollOffset = remember {
    derivedStateOf {
      if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset else 900
    }
  }

  BoxWithConstraints(Modifier.fillMaxSize()) {
    val compact = maxHeight < 720.dp
    val heroHeightActual = if (compact) 500.dp else heroHeight

    Box(Modifier.fillMaxSize()) {
      AuroraBackdrop()

      LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = bars.bottom + 96.dp),
      ) {
        item(key = "hero") {
          HomeHero(
            hero = hero,
            saved = state.saved.contains(hero.id),
            parallax = { scrollOffset.value.toFloat() },
            height = heroHeightActual,
            onOpen = { onOpen(hero.id) },
            onToggleSave = { onToggleSave(hero.id) },
            onShare = { onShare(hero) },
            onProfile = onProfile,
            savedCount = state.savedCount,
          )
        }
        item(key = "curator") {
          CuratorNote()
        }
        item(key = "continue") {
          Column(Modifier.padding(top = 26.dp)) {
            SectionHead(
              title = if (t.isRtl) "تابع مجموعتك" else "Continue your collection",
              kicker = if (t.isRtl) "محفوظاتك" else "Your saved plates",
              trailing = if (savedItems.isEmpty()) null else if (t.isRtl) "عرض الكل" else "See all",
              onTrailing = if (savedItems.isEmpty()) null else onCollection,
              modifier = Modifier.padding(horizontal = 20.dp),
            )
            if (savedItems.isEmpty()) {
              EmptyCollectionPrompt(onExplore = onExplore)
            } else {
              LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                items(savedItems, key = { it.id }) { d ->
                  PosterCard(
                    discovery = d,
                    saved = true,
                    onOpen = { onOpen(d.id) },
                    onToggleSave = { onToggleSave(d.id) },
                    width = 158.dp,
                    height = 208.dp,
                  )
                }
              }
            }
          }
        }
        item(key = "chapters") {
          Column(Modifier.padding(top = 30.dp)) {
            SectionHead(
              title = if (t.isRtl) "فصول" else "Chapters",
              kicker = if (t.isRtl) "مسارات منتقاة" else "Edited routes",
              modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyRow(
              contentPadding = PaddingValues(horizontal = 20.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              items(Atlas.chapters, key = { it.id }) { chapter ->
                ChapterCard(
                  chapter = chapter,
                  count = Atlas.byChapter(chapter).size,
                  onClick = { onChapter(chapter.id) },
                )
              }
            }
          }
        }
        item(key = "index") {
          Column(Modifier.padding(horizontal = 20.dp, vertical = 30.dp)) {
            SectionHead(
              title = if (t.isRtl) "الفهرس" else "The Index",
              kicker = if (t.isRtl) "أماكن تستحقّ الرحلة" else "Places worth the journey",
            )
            Atlas.all.take(5).forEachIndexed { i, d ->
              Reveal(index = i) {
                IndexRow(d, onClick = { onOpen(d.id) })
              }
            }
            Spacer(Modifier.height(18.dp))
            GhostButton(
              text = if (t.isRtl) "كل اللوحات · ${Atlas.all.size}" else "All ${Atlas.all.size} plates",
              onClick = onExplore,
              icon = VantaIcons.ArrowRight,
            )
          }
        }
        item(key = "notes") {
          FieldNotes(onOpen = onOpen)
        }
        item(key = "search") {
          Box(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
            SearchBarButton(
              hint = if (t.isRtl) "ابحث في الأطلس" else "Search the atlas",
              onClick = onSearch,
            )
          }
        }
        item(key = "footer") { HomeFooter() }
      }

      HomeTopBar(
        alpha = { (scrollOffset.value / 420f).coerceIn(0f, 1f) },
        savedCount = state.savedCount,
        onProfile = onProfile,
      )
    }
  }
}

@Composable
private fun HomeHero(
  hero: Discovery,
  saved: Boolean,
  parallax: () -> Float,
  height: androidx.compose.ui.unit.Dp,
  onOpen: () -> Unit,
  onToggleSave: () -> Unit,
  onShare: () -> Unit,
  onProfile: () -> Unit,
  savedCount: Int,
) {
  val t = LocalVanta.current
  Box(Modifier.fillMaxWidth().height(height).clipToBounds()) {
    Box(
      Modifier
        .matchParentSize()
        .graphicsLayer {
          translationY = parallax() * 0.30f
          scaleX = 1.14f
          scaleY = 1.14f
        },
    ) {
      PlateArt(
        spec = plateSpec(hero.palette, hero.terrain, hero.seed, animateLight = true),
        modifier = Modifier.fillMaxSize(),
        contentDescription = hero.title.of(t.language),
      )
    }
    ArtScrim(bottom = 0.96f, top = 0.5f)
    Box(
      Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(420.dp)
        .background(
          Brush.verticalGradient(
            0f to Color.Transparent,
            0.28f to t.palette.scrim.copy(alpha = 0.32f),
            0.60f to t.palette.scrim.copy(alpha = 0.76f),
            0.88f to t.palette.scrim,
            1f to t.palette.scrim,
          )
        ),
    )
    Box(
      Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(210.dp)
        .background(
          Brush.verticalGradient(
            0f to Color.Transparent,
            0.42f to t.palette.background.copy(alpha = 0.72f),
            0.78f to t.palette.background,
            1f to t.palette.background,
          )
        ),
    )

    Box(
      Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .height(2.dp)
        .background(t.palette.background),
    )
    Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp).padding(bottom = 12.dp)) {
      PlateStamp(hero.plate)
      Spacer(Modifier.height(14.dp))
      Meta(
        (if (t.isRtl) "مختارات الأسبوع" else "FEATURED THIS WEEK") + " · " + terrainLabel(hero.terrain, t.language),
        color = Color.White.copy(alpha = 0.72f),
      )
      Spacer(Modifier.height(10.dp))
      Text(
        hero.title.of(t.language),
        style = t.type.displayXl,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        hero.place.of(t.language) + " · " + hero.country.of(t.language),
        style = t.type.bodySm,
        color = Color.White.copy(alpha = 0.7f),
      )
      Spacer(Modifier.height(20.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        PrimaryButton(
          text = if (t.isRtl) "ادخل الحكاية" else "Enter the story",
          onClick = onOpen,
          icon = VantaIcons.ArrowUpRight,
        )
        Spacer(Modifier.width(10.dp))
        GlassButton(
          icon = if (saved) VantaIcons.Heart else VantaIcons.HeartOutline,
          contentDescription = if (t.isRtl) "احفظ" else "Save",
          onClick = onToggleSave,
          size = 48.dp,
          iconSize = 19.dp,
          tint = if (saved) t.palette.accent else Color.White,
          strong = true,
        )
        Spacer(Modifier.width(10.dp))
        GlassButton(
          icon = VantaIcons.Share,
          contentDescription = if (t.isRtl) "شارك" else "Share",
          onClick = onShare,
          size = 48.dp,
          iconSize = 18.dp,
          tint = Color.White,
        )
      }
      Spacer(Modifier.height(10.dp))
      Mono(
        "${hero.durationDays} " + (if (t.isRtl) "أيام" else "days") + "  ·  " +
          (if (t.isRtl) "${hero.elevationM} م" else "${hero.elevationM} m") + "  ·  " + hero.coordinateLabel().ltrIsolated(),
        color = Color.White.copy(alpha = 0.55f),
      )
    }
  }
}

@Composable
private fun HomeTopBar(alpha: () -> Float, savedCount: Int, onProfile: () -> Unit) {
  val t = LocalVanta.current
  val bars = com.vanta.studio.core.LocalSystemBars.current
  Box(
    Modifier
      .fillMaxWidth()
      .background(t.palette.background.copy(alpha = 0.94f * alpha()))
      .padding(top = bars.top)
      .padding(horizontal = 20.dp, vertical = 12.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Column {
        Text(
          "VANTA",
          style = t.type.label.copy(letterSpacing = if (t.isRtl) 0.sp else 3.sp),
          color = t.palette.ink,
        )
        Spacer(Modifier.height(3.dp))
        Meta(
          if (t.isRtl) "العدد ٠٧ · كانون الأول" else "EDITION 07 · DECEMBER",
          color = t.palette.muted,
        )
      }
      Spacer(Modifier.weight(1f))
      if (savedCount > 0) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(VantaIcons.Heart, null, tint = t.palette.accent, modifier = Modifier.size(12.dp))
          Spacer(Modifier.width(5.dp))
          Mono("$savedCount", color = t.palette.muted)
          Spacer(Modifier.width(14.dp))
        }
      }
      GlassButton(VantaIcons.Profile, null, onProfile, size = 38.dp, iconSize = 17.dp, tint = t.palette.ink)
    }
  }
}

@Composable
private fun CuratorNote() {
  val t = LocalVanta.current
  Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 14.dp)) {
    Rule()
    Spacer(Modifier.height(20.dp))
    Meta(if (t.isRtl) "كلمة القيّم" else "CURATOR’S NOTE", color = t.palette.accent)
    Spacer(Modifier.height(12.dp))
    Text(
      if (t.isRtl) "لا نجمع الأماكن، بل نجمع الطريقة التي سقط عليها الضوء."
      else "We do not collect places. We collect the way light fell on them.",
      style = t.type.displayMd,
      color = t.palette.ink,
    )
    Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Box(Modifier.width(24.dp).height(1.dp).background(t.palette.dim))
      Spacer(Modifier.width(10.dp))
      Mono(if (t.isRtl) "فانتا · العدد ٠٧" else "VANTA · EDITION 07")
    }
    Spacer(Modifier.height(20.dp))
    Rule()
  }
}

@Composable
private fun EmptyCollectionPrompt(onExplore: () -> Unit) {
  val t = LocalVanta.current
  Row(
    Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp)
      .clip(androidx.compose.foundation.shape.RoundedCornerShape(18.dp))
      .background(t.palette.surface)
      .clickable(onClick = onExplore)
      .padding(16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      Modifier.size(38.dp).clip(androidx.compose.foundation.shape.CircleShape)
        .background(t.palette.accent.copy(alpha = 0.12f)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(VantaIcons.HeartOutline, null, tint = t.palette.accent, modifier = Modifier.size(16.dp))
    }
    Spacer(Modifier.width(14.dp))
    Column(Modifier.weight(1f)) {
      Text(
        if (t.isRtl) "لم تجمع شيئًا بعد" else "Nothing collected yet",
        style = t.type.titleSm,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(3.dp))
      Text(
        if (t.isRtl) "ابدأ بلوحة واحدة." else "Start with one plate.",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
    }
    Icon(VantaIcons.ArrowRight, null, tint = t.palette.dim, modifier = Modifier.size(15.dp))
  }
}

@Composable
private fun FieldNotes(onOpen: (String) -> Unit) {
  val t = LocalVanta.current
  Column(Modifier.padding(horizontal = 20.dp, vertical = 20.dp)) {
    SectionHead(
      title = if (t.isRtl) "ملاحظات ميدانية" else "Field notes",
      kicker = if (t.isRtl) "من الدفاتر" else "From the notebooks",
    )
    Atlas.fieldNotes().forEach { (discovery, note) ->
      Column(
        Modifier
          .fillMaxWidth()
          .clickable { onOpen(discovery.id) }
          .padding(vertical = 14.dp),
      ) {
        Text(
          "“" + note.body.of(t.language) + "”",
          style = t.type.titleMd,
          color = t.palette.ink,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Meta(note.title.of(t.language), color = t.palette.accent)
          Spacer(Modifier.width(8.dp))
          Box(Modifier.size(3.dp).clip(androidx.compose.foundation.shape.CircleShape).background(t.palette.dim))
          Spacer(Modifier.width(8.dp))
          Meta(discovery.title.of(t.language) + " · " + discovery.plate, color = t.palette.dim)
        }
        Spacer(Modifier.height(14.dp))
        Rule()
      }
    }
  }
}

@Composable
private fun HomeFooter() {
  val t = LocalVanta.current
  Column(
    Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 30.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Rule()
    Spacer(Modifier.height(28.dp))
    Text("VANTA", style = t.type.label.copy(letterSpacing = if (t.isRtl) 0.sp else 6.sp), color = t.palette.muted)
    Spacer(Modifier.height(10.dp))
    Meta(if (t.isRtl) "فنّ الاكتشاف · دون اتصال بالتصميم" else "THE ART OF DISCOVERY · OFFLINE BY DESIGN", color = t.palette.dim)
    Spacer(Modifier.height(6.dp))
    Body(
      if (t.isRtl) "لا شبكة. لا حسابات. الأطلس فقط." else "No network. No accounts. Just the atlas.",
      color = t.palette.dim,
      style = t.type.bodySm,
      align = androidx.compose.ui.text.style.TextAlign.Center,
    )
  }
}
