package com.vanta.studio.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.Body
import com.vanta.studio.core.Chip
import com.vanta.studio.core.CompactPlateRow
import com.vanta.studio.core.Display
import com.vanta.studio.core.EmptyState
import com.vanta.studio.core.GhostButton
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PillShape
import com.vanta.studio.core.PosterCard
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SheetGrabber
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.VantaMotion
import com.vanta.studio.core.WidePlateCard
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Effort
import com.vanta.studio.data.Filters
import com.vanta.studio.data.Region
import com.vanta.studio.data.Season
import com.vanta.studio.data.SortKey
import com.vanta.studio.data.VantaState
import com.vanta.studio.data.effortLabel
import com.vanta.studio.data.regionLabel
import com.vanta.studio.data.seasonLabel
import com.vanta.studio.data.terrainLabel
import com.vanta.studio.core.Terrain

class ExploreUiState {
  var filters by mutableStateOf(Filters())
  var sort by mutableStateOf(SortKey.CURATED)
  var grid by mutableStateOf(true)
  var query by mutableStateOf("")
}

@Composable
fun ExploreScreen(
  state: VantaState,
  ui: ExploreUiState,
  bars: SystemBars,
  onOpen: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  onSearch: () -> Unit,
) {
  val t = LocalVanta.current
  var sheetOpen by remember { mutableStateOf(false) }
  var sortOpen by remember { mutableStateOf(false) }

  val results = Atlas.search(ui.query, ui.filters, ui.sort, t.language)

  Column(Modifier.fillMaxSize().padding(top = bars.top)) {
    Column(Modifier.padding(horizontal = 20.dp).padding(top = 10.dp)) {
      Meta(if (t.isRtl) "الأطلس" else "THE ATLAS", color = t.palette.accent)
      Spacer(Modifier.height(8.dp))
      Row(verticalAlignment = Alignment.Bottom) {
        Text(
          if (t.isRtl) "استكشف" else "Explore",
          style = t.type.displayXl,
          color = t.palette.ink,
          modifier = Modifier.weight(1f),
        )
        Mono(
          if (t.isRtl) "${results.size} لوحة" else "${results.size} plates",
          color = t.palette.dim,
          modifier = Modifier.padding(bottom = 8.dp),
        )
      }
      Spacer(Modifier.height(16.dp))
      SearchBarButton(
        hint = if (t.isRtl) "ابحث عن مكان أو تضاريس أو مزاج" else "Search places, terrain, moods",
        onClick = onSearch,
        onFilter = { sheetOpen = true },
        filterCount = ui.filters.activeCount,
      )
    }
    Spacer(Modifier.height(14.dp))
    LazyRow(
      contentPadding = PaddingValues(horizontal = 20.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item {
        Chip(
          text = if (t.isRtl) "الكل" else "All",
          selected = ui.filters.terrains.isEmpty(),
          onClick = { ui.filters = ui.filters.copy(terrains = emptySet()) },
        )
      }
      items(Terrain.entries.toList()) { terrain ->
        Chip(
          text = terrainLabel(terrain, t.language),
          selected = terrain in ui.filters.terrains,
          onClick = {
            ui.filters = ui.filters.copy(
              terrains = if (terrain in ui.filters.terrains) ui.filters.terrains - terrain
              else ui.filters.terrains + terrain,
            )
          },
        )
      }
    }
    Spacer(Modifier.height(12.dp))
    Row(
      Modifier.fillMaxWidth().padding(horizontal = 20.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Mono(if (t.isRtl) "ترتيب" else "SORT", color = t.palette.dim)
        Spacer(Modifier.width(8.dp))
        Box {
          Row(
            Modifier
              .clip(PillShape)
              .clickable { sortOpen = true }
              .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(sortLabel(ui.sort, t.isRtl), style = t.type.titleSm, color = t.palette.ink)
            Spacer(Modifier.width(5.dp))
            Icon(VantaIcons.ChevronDown, null, tint = t.palette.dim, modifier = Modifier.size(13.dp))
          }
          DropdownMenu(
            expanded = sortOpen,
            onDismissRequest = { sortOpen = false },
            containerColor = t.palette.raised,
            shape = RoundedCornerShape(18.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, t.palette.hairline),
          ) {
            SortKey.entries.forEach { key ->
              DropdownMenuItem(
                text = {
                  Text(
                    sortLabel(key, t.isRtl),
                    style = t.type.titleSm,
                    color = if (key == ui.sort) t.palette.accent else t.palette.ink,
                  )
                },
                trailingIcon = {
                  if (key == ui.sort) Icon(VantaIcons.Check, null, tint = t.palette.accent, modifier = Modifier.size(15.dp))
                },
                onClick = { ui.sort = key; sortOpen = false },
              )
            }
          }
        }
      }
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconToggle(ui.grid, VantaIcons.Grid, if (t.isRtl) "شبكة" else "Grid") { ui.grid = true }
        Spacer(Modifier.width(4.dp))
        IconToggle(!ui.grid, VantaIcons.List, if (t.isRtl) "قائمة" else "List") { ui.grid = false }
      }
    }
    Spacer(Modifier.height(10.dp))
    Rule(Modifier.padding(horizontal = 20.dp))
    Box(Modifier.weight(1f).fillMaxWidth()) {
    if (results.isEmpty()) {
    Column(Modifier.fillMaxSize().padding(top = 60.dp)) {
      EmptyState(
        icon = VantaIcons.Search,
        title = if (t.isRtl) "لا توجد لوحات مطابقة" else "No plates match",
        body = if (t.isRtl) "خفّف التصفية أو جرّب كلمة أخرى. الأطلس صغير عن قصد."
        else "Loosen a filter or try another word. The atlas is small on purpose.",
        primaryLabel = if (t.isRtl) "إعادة ضبط" else "Reset filters",
        onPrimary = { ui.filters = Filters() },
      )
    }
  } else {
    AnimatedContent(
      targetState = ui.grid,
      transitionSpec = { fadeIn(VantaMotion.tween(200)) togetherWith fadeOut(VantaMotion.tween(150)) },
      label = "layout",
    ) { grid ->
      if (grid) {
        LazyVerticalStaggeredGrid(
          columns = StaggeredGridCells.Fixed(2),
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = bars.bottom + 100.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalItemSpacing = 12.dp,
          modifier = Modifier.fillMaxSize(),
        ) {
          item(span = StaggeredGridItemSpan.FullLine, key = "feature") {
            WidePlateCard(
              discovery = results.first(),
              saved = state.saved.contains(results.first().id),
              onOpen = { onOpen(results.first().id) },
              onToggleSave = { onToggleSave(results.first().id) },
            )
          }
          items(results.drop(1), key = { it.id }) { d ->
            val tall = (d.plate.toIntOrNull() ?: 0) % 3 == 0
            PosterCard(
              discovery = d,
              saved = state.saved.contains(d.id),
              onOpen = { onOpen(d.id) },
              onToggleSave = { onToggleSave(d.id) },
              height = if (tall) 300.dp else 246.dp,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = bars.bottom + 100.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(results, key = { it.id }) { d ->
            CompactPlateRow(
              discovery = d,
              saved = state.saved.contains(d.id),
              onOpen = { onOpen(d.id) },
              onToggleSave = { onToggleSave(d.id) },
            )
          }
        }
      }
    }
    }
    }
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
      FilterSheetContent(
        filters = ui.filters,
        language = t.language,
        resultCount = results.size,
        onChange = { ui.filters = it },
        onClose = { sheetOpen = false },
      )
    }
  }
}

@Composable
fun IconToggle(selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
  val t = LocalVanta.current
  Box(
    Modifier
      .size(34.dp)
      .clip(CircleShape)
      .background(if (selected) t.palette.raised else Color.Transparent)
      .clickable(onClick = onClick),
    contentAlignment = Alignment.Center,
  ) {
    Icon(icon, cd, tint = if (selected) t.palette.ink else t.palette.dim, modifier = Modifier.size(16.dp))
  }
}

private fun sortLabel(sort: SortKey, isRtl: Boolean): String = when (sort) {
  SortKey.CURATED -> if (isRtl) "منتقى" else "Curated"
  SortKey.AZ -> if (isRtl) "أبجديًا" else "A–Z"
  SortKey.ELEVATION -> if (isRtl) "الارتفاع" else "Elevation"
  SortKey.NEWEST -> if (isRtl) "الأحدث" else "Newest"
}

@Composable
fun FilterSheetContent(
  filters: Filters,
  language: String,
  resultCount: Int,
  onChange: (Filters) -> Unit,
  onClose: () -> Unit,
) {
  val t = LocalVanta.current
  val isRtl = language == "ar"
  Column(
    Modifier
      .fillMaxWidth()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 22.dp)
      .padding(bottom = 28.dp),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(
        if (isRtl) "عوامل التصفية" else "Filters",
        style = t.type.displayMd,
        color = t.palette.ink,
        modifier = Modifier.weight(1f),
      )
      if (!filters.isEmpty) {
        TextAction(if (isRtl) "إعادة ضبط" else "Reset", { onChange(Filters()) })
      }
    }
    Spacer(Modifier.height(6.dp))
    Meta(if (isRtl) "ضيّق الأطلس" else "NARROW THE ATLAS")

    Spacer(Modifier.height(22.dp))
    Meta(if (isRtl) "التضاريس" else "TERRAIN", color = t.palette.muted)
    Spacer(Modifier.height(10.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Terrain.entries.forEach { terrain ->
        Chip(
          text = terrainLabel(terrain, language),
          selected = terrain in filters.terrains,
          onClick = {
            onChange(filters.copy(terrains = filters.terrains.toggle(terrain)))
          },
        )
      }
    }

    Spacer(Modifier.height(22.dp))
    Meta(if (isRtl) "المنطقة" else "REGION", color = t.palette.muted)
    Spacer(Modifier.height(10.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Region.entries.forEach { region ->
        Chip(
          text = regionLabel(region, language),
          selected = region in filters.regions,
          onClick = { onChange(filters.copy(regions = filters.regions.toggle(region))) },
        )
      }
    }

    Spacer(Modifier.height(22.dp))
    Meta(if (isRtl) "الجهد" else "EFFORT", color = t.palette.muted)
    Spacer(Modifier.height(10.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Effort.entries.forEach { effort ->
        Chip(
          text = effortLabel(effort, language),
          selected = effort in filters.efforts,
          onClick = { onChange(filters.copy(efforts = filters.efforts.toggle(effort))) },
        )
      }
    }

    Spacer(Modifier.height(22.dp))
    Meta(if (isRtl) "الموسم" else "SEASON", color = t.palette.muted)
    Spacer(Modifier.height(10.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Season.entries.forEach { season ->
        Chip(
          text = seasonLabel(season, language),
          selected = season in filters.seasons,
          onClick = { onChange(filters.copy(seasons = filters.seasons.toggle(season))) },
        )
      }
    }

    Spacer(Modifier.height(28.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      PrimaryButton(
        text = if (isRtl) "اعرض $resultCount لوحة" else "Show $resultCount plates",
        onClick = onClose,
        modifier = Modifier.weight(1f),
      )
    }
    Spacer(Modifier.height(10.dp))
    Text(
      if (isRtl) "التغييرات تُطبّق فورًا" else "Changes apply immediately",
      style = t.type.bodySm,
      color = t.palette.dim,
      textAlign = TextAlign.Center,
      modifier = Modifier.fillMaxWidth(),
    )
  }
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (contains(value)) this - value else this + value
