package com.vanta.studio.ui

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.ArtScrim
import com.vanta.studio.core.Body
import com.vanta.studio.core.Display
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalSnackbar
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PillShape
import com.vanta.studio.core.PlateArt
import com.vanta.studio.core.PlateStamp
import com.vanta.studio.core.PosterCard
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Reveal
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SheetGrabber
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.plateSpec
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Discovery
import com.vanta.studio.data.VantaState
import com.vanta.studio.data.effortLabel
import com.vanta.studio.data.ltrIsolated
import com.vanta.studio.data.seasonLabel
import com.vanta.studio.data.terrainLabel

@Composable
fun DetailScreen(
  discovery: Discovery,
  state: VantaState,
  bars: SystemBars,
  onBack: () -> Unit,
  onToggleSaveId: (String) -> Unit,
  onToggleInCollection: (String, String) -> Unit,
  onCreateCollection: () -> Unit,
  onOpen: (String) -> Unit,
  onViewPlate: (Int) -> Unit,
) {
  val t = LocalVanta.current
  val context = LocalContext.current
  val snackbar = LocalSnackbar.current
  val listState = rememberLazyListState()
  val heroHeight = 470.dp
  val density = LocalDensity.current
  val heroPx = with(density) { heroHeight.toPx() }
  val parallax = remember {
    derivedStateOf {
      if (listState.firstVisibleItemIndex == 0) listState.firstVisibleItemScrollOffset.toFloat() else heroPx
    }
  }
  var sheetOpen by remember { mutableStateOf(false) }
  val saved = state.saved.contains(discovery.id)
  val onToggleSave = { onToggleSaveId(discovery.id) }
  val inCollections = state.collections.count { it.itemIds.contains(discovery.id) }

  val share = {
    val send = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(
        Intent.EXTRA_TEXT,
        t.language.let { lang ->
          if (lang == "ar") "${discovery.title.ar} — ${discovery.place.ar}. اكتُشفت في فانتا."
          else "${discovery.title.en} — ${discovery.place.en}. Discovered in VANTA."
        },
      )
    }
    context.startActivity(Intent.createChooser(send, discovery.title.of(t.language)))
  }

  Box(Modifier.fillMaxSize()) {
    LazyColumn(
      state = listState,
      modifier = Modifier.fillMaxSize(),
      contentPadding = PaddingValues(bottom = bars.bottom + 118.dp),
    ) {
      item(key = "hero") {
        Box(Modifier.fillMaxWidth().height(heroHeight).clipToBounds()) {
          Box(
            Modifier
              .matchParentSize()
              .graphicsLayer {
                translationY = parallax.value * 0.32f
                scaleX = 1.14f
                scaleY = 1.14f
              },
          ) {
            PlateArt(
              spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed, animateLight = true),
              modifier = Modifier.fillMaxSize(),
              contentDescription = discovery.title.of(t.language),
            )
          }
          ArtScrim(bottom = 0.95f, top = 0.55f)
          Box(
            Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .height(120.dp)
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, t.palette.background.copy(alpha = 0.8f), t.palette.background),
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
          Row(
            Modifier
              .fillMaxWidth()
              .padding(top = bars.top)
              .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassButton(VantaIcons.ArrowLeft, if (t.isRtl) "رجوع" else "Back", onBack, strong = true)
            Spacer(Modifier.weight(1f))
            GlassButton(VantaIcons.Share, if (t.isRtl) "شارك" else "Share", share, strong = true)
            Spacer(Modifier.width(8.dp))
            GlassButton(
              icon = if (saved) VantaIcons.Heart else VantaIcons.HeartOutline,
              contentDescription = if (saved) {
                if (t.isRtl) "أزل من المحفوظات" else "Remove from saved"
              } else {
                if (t.isRtl) "احفظ اللوحة" else "Save plate"
              },
              onClick = onToggleSave,
              strong = true,
              tint = if (saved) t.palette.accent else Color.White,
            )
          }
          Column(Modifier.align(Alignment.BottomStart).padding(horizontal = 20.dp).padding(bottom = 16.dp)) {
            PlateStamp(discovery.plate)
            Spacer(Modifier.height(12.dp))
            Meta(
              terrainLabel(discovery.terrain, t.language) + " · " + discovery.country.of(t.language),
              color = Color.White.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(8.dp))
            Text(
              discovery.title.of(t.language),
              style = t.type.displayXl,
              color = Color.White,
              maxLines = 3,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(VantaIcons.Pin, null, tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(12.dp))
              Spacer(Modifier.width(6.dp))
              Text(
                discovery.place.of(t.language) + " · " + discovery.coordinateLabel().ltrIsolated(),
                style = t.type.meta,
                color = Color.White.copy(alpha = 0.6f),
              )
            }
          }
        }
      }

      item(key = "standfirst") {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 22.dp)) {
          Text(
            discovery.summary.of(t.language),
            style = t.type.titleLg,
            color = t.palette.ink,
          )
          Spacer(Modifier.height(18.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Meta(if (t.isRtl) "اختيار" else "CURATED BY", color = t.palette.dim)
            Spacer(Modifier.width(8.dp))
            Text(discovery.curator, style = t.type.meta, color = t.palette.muted)
            Spacer(Modifier.weight(1f))
            Meta("${discovery.year}", color = t.palette.dim)
          }
          Spacer(Modifier.height(22.dp))
          Rule()
        }
      }

      item(key = "glance") {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 20.dp)) {
          Meta(if (t.isRtl) "لمحة سريعة" else "AT A GLANCE", color = t.palette.accent)
          Spacer(Modifier.height(14.dp))
          Row(Modifier.fillMaxWidth()) {
            GlanceCell(
              label = if (t.isRtl) "الارتفاع" else "ELEVATION",
              value = if (t.isRtl) "${discovery.elevationM} م" else "${discovery.elevationM} m",
              modifier = Modifier.weight(1f),
            )
            GlanceCell(
              label = if (t.isRtl) "المدة" else "TIME",
              value = if (t.isRtl) "${discovery.durationDays} أيام" else "${discovery.durationDays} days",
              modifier = Modifier.weight(1f),
            )
          }
          Spacer(Modifier.height(16.dp))
          Row(Modifier.fillMaxWidth()) {
            GlanceCell(
              label = if (t.isRtl) "الموسم" else "SEASON",
              value = seasonLabel(discovery.season, t.language),
              modifier = Modifier.weight(1f),
            )
            GlanceCell(
              label = if (t.isRtl) "الجهد" else "EFFORT",
              value = effortLabel(discovery.effort, t.language),
              modifier = Modifier.weight(1f),
            )
          }
          Spacer(Modifier.height(22.dp))
          Rule()
        }
      }

      item(key = "story") {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 22.dp)) {
          Meta(if (t.isRtl) "الحكاية" else "THE STORY", color = t.palette.accent)
          Spacer(Modifier.height(14.dp))
          discovery.story.forEachIndexed { i, paragraph ->
            Reveal(index = i) {
              Text(
                paragraph.of(t.language),
                style = t.type.body.copy(fontSize = if (t.isRtl) 16.sp else 15.5.sp),
                color = t.palette.muted,
              )
              Spacer(Modifier.height(16.dp))
            }
          }
        }
      }

      item(key = "notes") {
        Column(Modifier.padding(horizontal = 20.dp).padding(top = 10.dp)) {
          Meta(if (t.isRtl) "ملاحظات ميدانية" else "FIELD NOTES", color = t.palette.accent)
          Spacer(Modifier.height(10.dp))
          discovery.notes.forEach { note ->
            key(note.title.en) {
            var open by remember { mutableStateOf(false) }
            val rotation by animateFloatAsState(if (open) 180f else 0f, label = "chev")
            Column(Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 14.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                  note.title.of(t.language),
                  style = t.type.titleMd,
                  color = t.palette.ink,
                  modifier = Modifier.weight(1f),
                )
                Icon(
                  VantaIcons.ChevronDown,
                  null,
                  tint = t.palette.dim,
                  modifier = Modifier.size(16.dp).graphicsLayer { this.rotationZ = rotation },
                )
              }
              AnimatedVisibility(
                visible = open,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
              ) {
                Column {
                  Spacer(Modifier.height(8.dp))
                  Text(note.body.of(t.language), style = t.type.bodySm, color = t.palette.muted)
                }
              }
              Spacer(Modifier.height(14.dp))
              Rule()
            }
            }
          }
        }
      }

      item(key = "gallery") {
        val pager = rememberPagerState(pageCount = { 3 })
        Column(Modifier.padding(top = 22.dp)) {
          Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
              if (t.isRtl) "لوحات من هذا المكان" else "Plates from this place",
              style = t.type.displayMd,
              color = t.palette.ink,
              modifier = Modifier.weight(1f),
            )
            Mono("0${pager.currentPage + 1} / 03", color = t.palette.dim)
          }
          Spacer(Modifier.height(14.dp))
          HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
          ) { page ->
            Box(
              Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(18.dp))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
                .clickable { onViewPlate(page) },
            ) {
              PlateArt(
                spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed, variant = page + 1),
                modifier = Modifier.fillMaxSize(),
              )
              ArtScrim(bottom = 0.8f, top = 0.1f)
              Row(
                Modifier.align(Alignment.BottomStart).padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Mono(
                  if (t.isRtl) "لوحة ${discovery.plate} · ${page + 1}" else "PLATE ${discovery.plate} · ${page + 1}",
                  color = Color.White.copy(alpha = 0.7f),
                )
                Spacer(Modifier.width(10.dp))
                Icon(VantaIcons.ArrowUpRight, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(13.dp))
              }
            }
          }
          Spacer(Modifier.height(12.dp))
          Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(3) { i ->
              Box(
                Modifier
                  .padding(horizontal = 3.dp)
                  .size(if (i == pager.currentPage) 16.dp else 5.dp, 5.dp)
                  .clip(PillShape)
                  .background(if (i == pager.currentPage) t.palette.accent else t.palette.dim.copy(alpha = 0.4f)),
              )
            }
          }
        }
      }

      item(key = "related") {
        Column(Modifier.padding(top = 28.dp)) {
          Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
              if (t.isRtl) "لوحات ذات صلة" else "Related plates",
              style = t.type.displayMd,
              color = t.palette.ink,
              modifier = Modifier.weight(1f),
            )
          }
          Spacer(Modifier.height(14.dp))
          LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            items(Atlas.related(discovery).take(6), key = { it.id }) { d ->
              PosterCard(
                discovery = d,
                saved = state.saved.contains(d.id),
                onOpen = { onOpen(d.id) },
                onToggleSave = { onToggleSaveId(d.id) },
                width = 168.dp,
                height = 220.dp,
              )
            }
          }
          Spacer(Modifier.height(10.dp))
        }
      }
    }

    DetailActionBar(
      modifier = Modifier.align(Alignment.BottomCenter),
      bars = bars,
      saved = saved,
      inCollections = inCollections,
      language = t.language,
      onPrimary = { sheetOpen = true },
      onToggleSave = onToggleSave,
    )
  }

  if (sheetOpen) {
    ModalBottomSheet(
      onDismissRequest = { sheetOpen = false },
      sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
      containerColor = t.palette.surface,
      contentColor = t.palette.ink,
      dragHandle = { SheetGrabber() },
      shape = com.vanta.studio.core.SheetShape,
    ) {
      Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 30.dp)) {
        Text(
          if (t.isRtl) "احفظ في مجموعة" else "Save to collection",
          style = t.type.displayMd,
          color = t.palette.ink,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          if (t.isRtl) "يمكن أن تعيش اللوحة في أكثر من مجموعة." else "A plate can live in more than one collection.",
          style = t.type.bodySm,
          color = t.palette.muted,
        )
        Spacer(Modifier.height(18.dp))
        state.collections.forEach { collection ->
          val contains = collection.itemIds.contains(discovery.id)
          Row(
            Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable {
                onToggleInCollection(collection.id, discovery.id)
                snackbar?.show(
                  if (contains) {
                    if (t.isRtl) "أُزيلت من ${collection.name}" else "Removed from ${collection.name}"
                  } else {
                    if (t.isRtl) "أُضيفت إلى ${collection.name}" else "Added to ${collection.name}"
                  }
                )
              }
              .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
                .background(Color(collection.accent).copy(alpha = 0.18f)),
              contentAlignment = Alignment.Center,
            ) {
              Box(Modifier.size(14.dp).clip(CircleShape).background(Color(collection.accent)))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
              Text(collection.name, style = t.type.titleSm, color = t.palette.ink)
              Spacer(Modifier.height(2.dp))
              Mono(
                if (t.isRtl) "${collection.itemIds.size} لوحة" else "${collection.itemIds.size} plates",
                color = t.palette.dim,
              )
            }
            Box(
              Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (contains) t.palette.accent else Color.Transparent)
                .border(1.dp, if (contains) Color.Transparent else t.palette.hairline, CircleShape),
              contentAlignment = Alignment.Center,
            ) {
              if (contains) Icon(VantaIcons.Check, null, tint = t.palette.onAccent, modifier = Modifier.size(13.dp))
            }
          }
          Rule()
        }
        Spacer(Modifier.height(16.dp))
        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, t.palette.hairline, RoundedCornerShape(16.dp))
            .clickable { sheetOpen = false; onCreateCollection() }
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(VantaIcons.Plus, null, tint = t.palette.accent, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(12.dp))
          Text(
            if (t.isRtl) "مجموعة جديدة" else "New collection",
            style = t.type.titleSm,
            color = t.palette.ink,
            modifier = Modifier.weight(1f),
          )
          Icon(VantaIcons.ArrowRight, null, tint = t.palette.dim, modifier = Modifier.size(14.dp))
        }
      }
    }
  }
}

@Composable
private fun GlanceCell(label: String, value: String, modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  Column(modifier) {
    Meta(label, color = t.palette.dim)
    Spacer(Modifier.height(5.dp))
    Text(value, style = t.type.titleMd, color = t.palette.ink)
  }
}

@Composable
private fun DetailActionBar(
  modifier: Modifier = Modifier,
  bars: SystemBars,
  saved: Boolean,
  inCollections: Int,
  language: String,
  onPrimary: () -> Unit,
  onToggleSave: () -> Unit,
) {
  val t = LocalVanta.current
  val isRtl = language == "ar"
  Column(modifier.fillMaxWidth()) {
    Box(
      Modifier
        .fillMaxWidth()
        .height(52.dp)
        .background(
          Brush.verticalGradient(
            0f to t.palette.background.copy(alpha = 0f),
            1f to t.palette.background,
          )
        ),
    )
    Column(
      Modifier
        .fillMaxWidth()
        .background(t.palette.background)
        .padding(horizontal = 18.dp)
        .padding(top = 4.dp)
        .padding(bottom = bars.bottom + 12.dp),
    ) {
    if (inCollections > 0) {
      Text(
        if (isRtl) "في $inCollections مجموعة" else if (inCollections == 1) "In 1 collection" else "In $inCollections collections",
        style = t.type.meta,
        color = t.palette.dim,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(8.dp))
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
      PrimaryButton(
        text = if (saved) {
          if (isRtl) "في مجموعتك" else "In your collection"
        } else {
          if (isRtl) "احفظ في مجموعة" else "Save to collection"
        },
        onClick = onPrimary,
        icon = if (saved) VantaIcons.Check else VantaIcons.Plus,
        modifier = Modifier.weight(1f),
      )
      Spacer(Modifier.width(10.dp))
      GlassButton(
        icon = if (saved) VantaIcons.Heart else VantaIcons.HeartOutline,
        contentDescription = if (isRtl) "تبديل الحفظ" else "Toggle saved",
        onClick = onToggleSave,
        size = 54.dp,
        iconSize = 20.dp,
        tint = if (saved) t.palette.accent else t.palette.ink,
      )
    }
    }
  }
}
