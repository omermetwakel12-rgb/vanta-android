package com.vanta.studio.ui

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.Chip
import com.vanta.studio.core.CompactPlateRow
import com.vanta.studio.core.EmptyState
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PillShape
import com.vanta.studio.core.SheetGrabber
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Filters
import com.vanta.studio.data.SortKey
import com.vanta.studio.data.VantaState

@Composable
fun SearchScreen(
  state: VantaState,
  ui: ExploreUiState,
  bars: SystemBars,
  onBack: () -> Unit,
  onOpen: (String) -> Unit,
  onToggleSave: (String) -> Unit,
  onCommitSearch: (String) -> Unit,
  onClearRecent: () -> Unit,
) {
  val t = LocalVanta.current
  val keyboard = LocalSoftwareKeyboardController.current
  val focus = remember { FocusRequester() }
  var sheetOpen by remember { mutableStateOf(false) }
  val results = Atlas.search(ui.query, ui.filters, ui.sort, t.language)

  LaunchedEffect(Unit) {
    focus.requestFocus()
    keyboard?.show()
  }

  fun commitAndOpen(id: String) {
    if (ui.query.isNotBlank()) onCommitSearch(ui.query)
    keyboard?.hide()
    onOpen(id)
  }

  Column(Modifier.fillMaxSize().padding(top = bars.top).imePadding()) {
    Row(
      Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassButton(VantaIcons.ArrowLeft, if (t.isRtl) "رجوع" else "Back", onBack, size = 40.dp)
      Spacer(Modifier.width(10.dp))
      Row(
        Modifier
          .weight(1f)
          .height(48.dp)
          .clip(PillShape)
          .background(t.palette.raised)
          .border(1.dp, t.palette.hairline, PillShape)
          .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(VantaIcons.Search, null, tint = t.palette.dim, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
          if (ui.query.isEmpty()) {
            Text(
              if (t.isRtl) "ابحث في الأطلس" else "Search the atlas",
              style = t.type.body,
              color = t.palette.dim,
              maxLines = 1,
            )
          }
          BasicTextField(
            value = ui.query,
            onValueChange = { ui.query = it },
            textStyle = t.type.body.copy(color = t.palette.ink),
            cursorBrush = SolidColor(t.palette.accent),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
              onSearch = {
                if (ui.query.isNotBlank()) onCommitSearch(ui.query)
                keyboard?.hide()
              },
            ),
            modifier = Modifier.fillMaxWidth().focusRequester(focus).testTag("search_input"),
          )
        }
        if (ui.query.isNotEmpty()) {
          Box(
            Modifier.size(26.dp).clip(CircleShape).clickable { ui.query = "" },
            contentAlignment = Alignment.Center,
          ) {
            Icon(VantaIcons.Close, if (t.isRtl) "مسح" else "Clear", tint = t.palette.muted, modifier = Modifier.size(12.dp))
          }
        }
      }
      Spacer(Modifier.width(8.dp))
      GlassButton(
        icon = VantaIcons.Sliders,
        contentDescription = if (t.isRtl) "تصفية" else "Filters",
        onClick = { sheetOpen = true },
        size = 40.dp,
        iconSize = 16.dp,
        tint = if (ui.filters.isEmpty) t.palette.muted else t.palette.accent,
      )
    }

    if (ui.filters.activeCount > 0) {
      Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Chip(
          text = if (t.isRtl) "تصفية · ${ui.filters.activeCount}" else "Filters · ${ui.filters.activeCount}",
          selected = true,
          onClick = { sheetOpen = true },
          leading = VantaIcons.Sliders,
        )
        Spacer(Modifier.width(8.dp))
        TextAction(if (t.isRtl) "مسح" else "Clear", { ui.filters = Filters() })
      }
    }

    if (ui.query.isBlank()) {
      Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(top = 22.dp)) {
        if (state.recentSearches.isNotEmpty()) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Meta(if (t.isRtl) "الأخيرة" else "RECENT", color = t.palette.dim)
            Spacer(Modifier.weight(1f))
            TextAction(if (t.isRtl) "مسح" else "Clear", onClearRecent)
          }
          Spacer(Modifier.height(10.dp))
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            state.recentSearches.forEach { recent ->
              Chip(recent, selected = false, onClick = { ui.query = recent })
            }
          }
          Spacer(Modifier.height(30.dp))
        }
        Meta(if (t.isRtl) "جرّب" else "TRY", color = t.palette.dim)
        Spacer(Modifier.height(12.dp))
        Atlas.suggestions(t.language).forEach { suggestion ->
          Row(
            Modifier
              .fillMaxWidth()
              .clip(PillShape)
              .clickable { ui.query = suggestion }
              .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(VantaIcons.Search, null, tint = t.palette.dim, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(12.dp))
            Text(
              suggestion,
              style = t.type.titleMd,
              color = t.palette.ink,
              modifier = Modifier.weight(1f),
            )
            Mono(
              "${Atlas.search(suggestion, Filters(), SortKey.CURATED, t.language).size}",
              color = t.palette.dim,
            )
          }
        }
        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
          Mono(if (t.isRtl) "لا شبكة. لا حسابات." else "NO NETWORK. NO ACCOUNTS.", color = t.palette.dim)
        }
        Spacer(Modifier.height(20.dp))
      }
    } else if (results.isEmpty()) {
      Column(Modifier.fillMaxSize().padding(top = 50.dp)) {
        EmptyState(
          icon = VantaIcons.Search,
          title = if (t.isRtl) "لا شيء" else "Nothing found",
          body = if (t.isRtl) "لا توجد لوحة أو مكان أو مزاج يطابق «${ui.query}»."
          else "No plate, place or mood matches “${ui.query}”.",
          primaryLabel = if (t.isRtl) "مسح البحث" else "Clear search",
          onPrimary = { ui.query = "" },
          secondaryLabel = if (ui.filters.isEmpty) null else if (t.isRtl) "إزالة التصفية" else "Remove filters",
          onSecondary = { ui.filters = Filters() },
        )
      }
    } else {
      LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = bars.bottom + 24.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        item(key = "count") {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 6.dp)) {
            Meta(
              if (t.isRtl) "${results.size} نتيجة" else if (results.size == 1) "1 RESULT" else "${results.size} RESULTS",
              color = t.palette.accent,
            )
            Spacer(Modifier.weight(1f))
            Mono("“${ui.query}”", color = t.palette.dim)
          }
        }
        items(results, key = { it.id }) { d ->
          CompactPlateRow(
            discovery = d,
            saved = state.saved.contains(d.id),
            onOpen = { commitAndOpen(d.id) },
            onToggleSave = { onToggleSave(d.id) },
          )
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
