package com.vanta.studio.ui

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.ArtScrim
import com.vanta.studio.core.Body
import com.vanta.studio.core.Chip
import com.vanta.studio.core.CompactPlateRow
import com.vanta.studio.core.Display
import com.vanta.studio.core.EmptyState
import com.vanta.studio.core.GhostButton
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalSnackbar
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PillShape
import com.vanta.studio.core.PlateArt
import com.vanta.studio.core.PlateStamp
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaDialog
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.plateSpec
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Discovery
import com.vanta.studio.data.VantaCollection
import com.vanta.studio.data.VantaState

@Composable
fun CollectionScreen(
  state: VantaState,
  bars: SystemBars,
  onOpen: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  onRestore: (String, Int) -> Unit,
  onToggleInCollection: (String, String) -> Unit,
  onCreate: () -> Unit,
  onEdit: (String) -> Unit,
  onDelete: (String) -> Unit,
  onExplore: () -> Unit,
) {
  val t = LocalVanta.current
  val snackbar = LocalSnackbar.current
  var tab by rememberSaveable { mutableStateOf("saved") }
  var grid by rememberSaveable { mutableStateOf(true) }
  var confirmDelete by remember { mutableStateOf<VantaCollection?>(null) }

  LaunchedEffect(state.collections) {
    if (tab != "saved" && state.collections.none { it.id == tab }) tab = "saved"
  }

  val collection = state.collections.firstOrNull { it.id == tab }
  val items: List<Discovery> = if (collection == null) {
    state.saved.mapNotNull { Atlas.byId[it] }
  } else {
    collection.itemIds.mapNotNull { Atlas.byId[it] }
  }

  Column(Modifier.fillMaxSize().padding(top = bars.top)) {
    Row(
      Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f)) {
        Meta(if (t.isRtl) "أطلسك" else "YOUR ATLAS", color = t.palette.accent)
        Spacer(Modifier.height(8.dp))
        Text(
          if (t.isRtl) "مجموعتي" else "Collection",
          style = t.type.displayXl,
          color = t.palette.ink,
        )
      }
      GlassButton(
        icon = VantaIcons.Plus,
        contentDescription = if (t.isRtl) "مجموعة جديدة" else "New collection",
        onClick = onCreate,
        size = 44.dp,
      )
    }

    Spacer(Modifier.height(18.dp))
    CollectionProgress(
      saved = state.collectedCount,
      total = Atlas.all.size,
      modifier = Modifier.padding(horizontal = 20.dp),
    )
    Spacer(Modifier.height(18.dp))

    LazyRow(
      contentPadding = PaddingValues(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        Chip(
          text = if (t.isRtl) "المحفوظة" else "Saved",
          selected = tab == "saved",
          onClick = { tab = "saved" },
        )
      }
      items(state.collections, key = { it.id }) { c ->
        Chip(
          text = c.name,
          selected = tab == c.id,
          onClick = { tab = c.id },
        )
      }
    }

    if (collection != null) {
      Spacer(Modifier.height(14.dp))
      Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Box(Modifier.size(3.dp, 26.dp).clip(PillShape).background(Color(collection.accent)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
          if (collection.note.isNotBlank()) {
            Text(
              collection.note,
              style = t.type.bodySm,
              color = t.palette.muted,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          } else {
            Meta(
              if (t.isRtl) "${collection.itemIds.size} لوحة" else "${collection.itemIds.size} plates",
              color = t.palette.dim,
            )
          }
        }
        IconAction(VantaIcons.Pencil, if (t.isRtl) "تعديل" else "Edit") { onEdit(collection.id) }
        Spacer(Modifier.width(4.dp))
        IconAction(VantaIcons.Trash, if (t.isRtl) "حذف" else "Delete") { confirmDelete = collection }
      }
    }

    Spacer(Modifier.height(12.dp))
    Row(
      Modifier.fillMaxWidth().padding(horizontal = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Mono(
        when {
          items.isEmpty() -> if (t.isRtl) "لا لوحات" else "No plates"
          items.size == 1 -> if (t.isRtl) "لوحة واحدة" else "1 plate"
          else -> if (t.isRtl) "${items.size} لوحات" else "${items.size} plates"
        },
        color = t.palette.dim,
      )
      Spacer(Modifier.weight(1f))
      IconToggle(grid, VantaIcons.Grid, if (t.isRtl) "شبكة" else "Grid") { grid = true }
      Spacer(Modifier.width(4.dp))
      IconToggle(!grid, VantaIcons.List, if (t.isRtl) "قائمة" else "List") { grid = false }
    }
    Spacer(Modifier.height(8.dp))

    if (items.isEmpty()) {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.padding(top = 54.dp)) {
          if (collection == null) {
            EmptyState(
              icon = VantaIcons.Layers,
              title = if (t.isRtl) "مجموعتك في انتظارك" else "Your collection is waiting",
              body = if (t.isRtl) "احفظ لوحة من الأطلس وستبقى هنا، دون اتصال."
              else "Save a plate from the atlas and it will live here, offline.",
              primaryLabel = if (t.isRtl) "استكشف الأطلس" else "Explore the atlas",
              onPrimary = onExplore,
              secondaryLabel = if (t.isRtl) "أنشئ مجموعة" else "Create a collection",
              onSecondary = onCreate,
            )
          } else {
            EmptyState(
              icon = VantaIcons.Layers,
              title = if (t.isRtl) "هذه المجموعة فارغة" else "This collection is empty",
              body = if (t.isRtl) "أضف لوحات من الأطلس لتملأها." else "Add plates from the atlas to fill it.",
              primaryLabel = if (t.isRtl) "استكشف الأطلس" else "Explore the atlas",
              onPrimary = onExplore,
            )
          }
        }
      }
    } else if (grid) {
      LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Fixed(2),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = bars.bottom + 100.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
        modifier = Modifier.fillMaxSize(),
      ) {
        items(items, key = { it.id }) { d ->
          CollectionTile(
            discovery = d,
            height = if ((d.plate.toIntOrNull() ?: 0) % 3 == 0) 286.dp else 236.dp,
            onOpen = { onOpen(d.id) },
            onRemove = {
              if (collection == null) {
                val index = state.saved.indexOf(d.id)
                onToggleSave(d.id)
                snackbar?.show(
                  if (t.isRtl) "أُزيلت «${d.title.of(t.language)}»" else "Removed “${d.title.of(t.language)}”",
                  if (t.isRtl) "تراجع" else "Undo",
                ) { onRestore(d.id, index) }
              } else {
                onToggleInCollection(collection.id, d.id)
                snackbar?.show(
                  if (t.isRtl) "أُزيلت من ${collection.name}" else "Removed from ${collection.name}",
                  if (t.isRtl) "تراجع" else "Undo",
                ) { onToggleInCollection(collection.id, d.id) }
              }
            },
          )
        }
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bars.bottom + 100.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        items(items, key = { it.id }) { d ->
          CompactPlateRow(
            discovery = d,
            saved = true,
            onOpen = { onOpen(d.id) },
            onToggleSave = {
              if (collection == null) {
                val index = state.saved.indexOf(d.id)
                onToggleSave(d.id)
                snackbar?.show(
                  if (t.isRtl) "أُزيلت «${d.title.of(t.language)}»" else "Removed “${d.title.of(t.language)}”",
                  if (t.isRtl) "تراجع" else "Undo",
                ) { onRestore(d.id, index) }
              } else {
                onToggleInCollection(collection.id, d.id)
              }
            },
          )
        }
      }
    }
  }

  confirmDelete?.let { target ->
    VantaDialog(onDismiss = { confirmDelete = null }) {
      Text(
        if (t.isRtl) "حذف المجموعة" else "Delete collection",
        style = t.type.displayMd,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(10.dp))
      Text(
        if (t.isRtl) "هل تريد حذف «${target.name}»؟ ستبقى اللوحات محفوظة."
        else "Delete “${target.name}”? The plates stay saved in your collection.",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
      Spacer(Modifier.height(22.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton(if (t.isRtl) "إلغاء" else "Cancel", { confirmDelete = null }, Modifier.weight(1f))
        PrimaryButton(
          text = if (t.isRtl) "حذف" else "Delete",
          onClick = {
            onDelete(target.id)
            confirmDelete = null
            tab = "saved"
            snackbar?.show(if (t.isRtl) "حُذفت المجموعة" else "Collection deleted")
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}

@Composable
private fun CollectionProgress(saved: Int, total: Int, modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  val progress by animateFloatAsState(
    (saved.toFloat() / total.toFloat()).coerceIn(0f, 1f),
    com.vanta.studio.core.VantaMotion.tween(600),
    label = "progress",
  )
  Column(modifier.fillMaxWidth()) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Meta(if (t.isRtl) "المُجمَّع" else "COLLECTED", color = t.palette.dim)
      Spacer(Modifier.weight(1f))
      Mono(
        if (t.isRtl) "$saved من $total" else "$saved of $total",
        color = t.palette.muted,
      )
    }
    Spacer(Modifier.height(9.dp))
    Box(Modifier.fillMaxWidth().height(2.dp).clip(PillShape).background(t.palette.hairline)) {
      Box(
        Modifier
          .fillMaxWidth(progress)
          .height(2.dp)
          .clip(PillShape)
          .background(t.palette.accent),
      )
    }
  }
}

@Composable
private fun IconAction(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
  val t = LocalVanta.current
  Box(
    Modifier
      .size(34.dp)
      .clip(CircleShape)
      .border(1.dp, t.palette.hairline, CircleShape)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, cd, tint = t.palette.muted, modifier = Modifier.size(14.dp))
  }
}

@Composable
private fun CollectionTile(
  discovery: Discovery,
  height: androidx.compose.ui.unit.Dp,
  onOpen: () -> Unit,
  onRemove: () -> Unit,
) {
  val t = LocalVanta.current
  Box(
    Modifier
      .fillMaxWidth()
      .height(height)
      .clip(com.vanta.studio.core.CardShape)
      .border(1.dp, Color.White.copy(alpha = 0.10f), com.vanta.studio.core.CardShape)
      .clickable(onClick = onOpen),
  ) {
    PlateArt(
      spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed),
      modifier = Modifier.fillMaxSize(),
      contentDescription = discovery.title.of(t.language),
    )
    ArtScrim(bottom = 0.95f, top = 0.25f)
    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.Top) {
      PlateStamp(discovery.plate)
      Spacer(Modifier.weight(1f))
      Box(
        Modifier
          .size(28.dp)
          .clip(CircleShape)
          .background(Color.Black.copy(alpha = 0.34f))
          .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
          .clickable(onClick = onRemove),
        contentAlignment = Alignment.Center,
      ) {
        Icon(VantaIcons.Close, if (t.isRtl) "إزالة" else "Remove", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(12.dp))
      }
    }
    Column(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
      Meta(
        com.vanta.studio.data.terrainLabel(discovery.terrain, t.language) + " · " + discovery.country.of(t.language),
        color = Color.White.copy(alpha = 0.7f),
      )
      Spacer(Modifier.height(5.dp))
      Text(
        discovery.title.of(t.language),
        style = t.type.titleLg,
        color = Color.White,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
