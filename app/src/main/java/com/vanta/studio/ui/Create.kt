package com.vanta.studio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.ArtScrim
import com.vanta.studio.core.CardShape
import com.vanta.studio.core.GhostButton
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PlateArt
import com.vanta.studio.core.PlateStamp
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.VantaDialog
import com.vanta.studio.core.VantaField
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.plateSpec
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.VantaCollection
import kotlinx.coroutines.delay

val AccentChoices = listOf(
  0xFFE8A44C, 0xFF8FC0A9, 0xFF7FB6C6, 0xFFD98E8E, 0xFFB49BE0, 0xFFD9B382,
)

@Composable
fun CreateScreen(
  existing: VantaCollection?,
  bars: SystemBars,
  isNameTaken: (String) -> Boolean,
  onBack: () -> Unit,
  onSubmit: (name: String, note: String, accent: Long, coverId: String) -> Unit,
  onDelete: (String) -> Unit,
) {
  val t = LocalVanta.current
  val isEdit = existing != null
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var note by remember { mutableStateOf(existing?.note ?: "") }
  var accent by remember { mutableStateOf(existing?.accent ?: AccentChoices[0]) }
  var coverId by remember { mutableStateOf(existing?.coverId ?: Atlas.featured.id) }
  var error by remember { mutableStateOf<String?>(null) }
  var success by remember { mutableStateOf(false) }
  var confirmDelete by remember { mutableStateOf(false) }

  val cover = Atlas.byId[coverId] ?: Atlas.featured

  LaunchedEffect(success) {
    if (success) {
      delay(950)
      onBack()
    }
  }

  Box(Modifier.fillMaxSize()) {
    Column(Modifier.fillMaxSize().padding(top = bars.top).imePadding()) {
      ScreenTopBar(
        title = when {
          isEdit -> if (t.isRtl) "تعديل المجموعة" else "Edit collection"
          else -> if (t.isRtl) "مجموعة جديدة" else "New collection"
        },
        onBack = onBack,
        kicker = if (t.isRtl) "المجموعات" else "COLLECTIONS",
      )

      Column(
        Modifier
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = bars.bottom + 40.dp),
      ) {
        Meta(if (t.isRtl) "معاينة" else "PREVIEW", color = t.palette.dim)
        Spacer(Modifier.height(10.dp))
        Box(
          Modifier
            .fillMaxWidth()
            .height(206.dp)
            .clip(CardShape)
            .border(1.dp, Color.White.copy(alpha = 0.10f), CardShape),
        ) {
          PlateArt(
            spec = plateSpec(cover.palette, cover.terrain, cover.seed, variant = 2),
            modifier = Modifier.fillMaxSize(),
          )
          ArtScrim(bottom = 0.92f, top = 0.2f)
          Box(
            Modifier
              .fillMaxWidth()
              .height(4.dp)
              .align(Alignment.TopCenter)
              .background(Color(accent)),
          )
          Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
            PlateStamp(cover.plate)
            Spacer(Modifier.weight(1f))
            Box(
              Modifier.size(10.dp).clip(CircleShape).background(Color(accent))
                .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape),
            )
          }
          Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
            Text(
              name.ifBlank { if (t.isRtl) "مجموعة بلا اسم" else "Untitled collection" },
              style = t.type.displayMd,
              color = if (name.isBlank()) Color.White.copy(alpha = 0.55f) else Color.White,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(5.dp))
            Text(
              note.ifBlank {
                if (t.isRtl) "ما الذي يجمع هذه المجموعة؟" else "What holds this collection together?"
              },
              style = t.type.bodySm,
              color = Color.White.copy(alpha = 0.65f),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        Spacer(Modifier.height(28.dp))
        VantaField(
          value = name,
          onValueChange = { name = it; if (error != null) error = null },
          label = if (t.isRtl) "الاسم · مطلوب" else "NAME · REQUIRED",
          placeholder = if (t.isRtl) "صمت وحجر" else "Silence and stone",
          error = error,
          maxChars = 32,
          imeAction = ImeAction.Next,
          testTag = "field_name",
        )

        Spacer(Modifier.height(22.dp))
        VantaField(
          value = note,
          onValueChange = { note = it },
          label = if (t.isRtl) "ملاحظة · اختياري" else "NOTE · OPTIONAL",
          placeholder = if (t.isRtl) "ما الذي يجمع هذه المجموعة؟" else "What holds this collection together?",
          singleLine = false,
          maxChars = 120,
          minHeight = 72.dp,
          imeAction = ImeAction.Default,
          testTag = "field_note",
        )

        Spacer(Modifier.height(26.dp))
        Meta(if (t.isRtl) "اللون" else "ACCENT", color = t.palette.dim)
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          AccentChoices.forEach { value ->
            val selected = value == accent
            Box(
              Modifier
                .size(40.dp)
                .clip(CircleShape)
                .border(
                  width = if (selected) 2.dp else 1.dp,
                  color = if (selected) t.palette.ink else t.palette.hairline,
                  shape = CircleShape,
                )
                .padding(5.dp)
                .clip(CircleShape)
                .background(Color(value))
                .clickable { accent = value },
              contentAlignment = Alignment.Center,
            ) {
              if (selected) Icon(VantaIcons.Check, null, tint = t.palette.onAccent, modifier = Modifier.size(14.dp))
            }
          }
        }

        Spacer(Modifier.height(26.dp))
        Meta(if (t.isRtl) "لوحة الغلاف" else "COVER PLATE", color = t.palette.dim)
        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(Atlas.all, key = { it.id }) { d ->
            val selected = d.id == coverId
            Box(
              Modifier
                .size(width = 92.dp, height = 68.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(
                  width = if (selected) 2.dp else 1.dp,
                  color = if (selected) Color(accent) else t.palette.hairline,
                  shape = RoundedCornerShape(12.dp),
                )
                .clickable { coverId = d.id },
            ) {
              PlateArt(
                spec = plateSpec(d.palette, d.terrain, d.seed),
                modifier = Modifier.fillMaxSize(),
              )
              if (selected) {
                Box(
                  Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(accent)),
                  contentAlignment = Alignment.Center,
                ) {
                  Icon(VantaIcons.Check, null, tint = t.palette.onAccent, modifier = Modifier.size(9.dp))
                }
              }
            }
          }
        }

        Spacer(Modifier.height(32.dp))
        PrimaryButton(
          text = if (isEdit) {
            if (t.isRtl) "حفظ التعديلات" else "Save changes"
          } else {
            if (t.isRtl) "أنشئ المجموعة" else "Create collection"
          },
          onClick = {
            val trimmed = name.trim()
            error = when {
              trimmed.length < 3 -> if (t.isRtl) "أدخل ثلاثة أحرف على الأقل" else "Give it at least 3 characters"
              isNameTaken(trimmed) -> if (t.isRtl) "هذا الاسم مستخدم" else "That name is already in use"
              else -> null
            }
            if (error == null) {
              onSubmit(trimmed, note.trim(), accent, coverId)
              success = true
            }
          },
          modifier = Modifier.fillMaxWidth(),
          icon = VantaIcons.ArrowRight,
        )
        if (isEdit && existing != null) {
          Spacer(Modifier.height(14.dp))
          TextAction(
            text = if (t.isRtl) "حذف المجموعة" else "Delete collection",
            onClick = { confirmDelete = true },
            color = t.palette.danger,
            modifier = Modifier.fillMaxWidth(),
          )
        }
        Spacer(Modifier.height(10.dp))
        Text(
          if (t.isRtl) "المجموعات محفوظة على هذا الجهاز فقط."
          else "Collections are stored on this device only.",
          style = t.type.meta,
          color = t.palette.dim,
          textAlign = TextAlign.Center,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    AnimatedVisibility(
      visible = success,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        Modifier
          .fillMaxSize()
          .background(t.palette.background.copy(alpha = 0.94f))
          .clickable {},
        contentAlignment = Alignment.Center,
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Box(
            Modifier
              .size(84.dp)
              .clip(CircleShape)
              .background(t.palette.accent.copy(alpha = 0.12f))
              .border(1.dp, t.palette.accent.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Icon(VantaIcons.Check, null, tint = t.palette.accent, modifier = Modifier.size(34.dp))
          }
          Spacer(Modifier.height(20.dp))
          Text(
            if (isEdit) {
              if (t.isRtl) "حُفظت التعديلات" else "Changes saved"
            } else {
              if (t.isRtl) "أُنشئت المجموعة" else "Collection created"
            },
            style = t.type.displayMd,
            color = t.palette.ink,
          )
          Spacer(Modifier.height(6.dp))
          Mono(name, color = t.palette.muted)
        }
      }
    }
  }

  if (confirmDelete && existing != null) {
    VantaDialog(onDismiss = { confirmDelete = false }) {
      Text(
        if (t.isRtl) "حذف المجموعة" else "Delete collection",
        style = t.type.displayMd,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(10.dp))
      Text(
        if (t.isRtl) "هل تريد حذف «${existing.name}»؟ ستبقى اللوحات محفوظة."
        else "Delete “${existing.name}”? The plates stay saved in your collection.",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
      Spacer(Modifier.height(22.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton(if (t.isRtl) "إلغاء" else "Cancel", { confirmDelete = false }, Modifier.weight(1f))
        PrimaryButton(
          text = if (t.isRtl) "حذف" else "Delete",
          onClick = {
            onDelete(existing.id)
            confirmDelete = false
            onBack()
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }
}
