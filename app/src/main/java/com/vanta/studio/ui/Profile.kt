package com.vanta.studio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.BuildConfig
import com.vanta.studio.core.GhostButton
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalSnackbar
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PrimaryButton
import com.vanta.studio.core.Rule
import com.vanta.studio.core.SectionHead
import com.vanta.studio.core.Segmented
import com.vanta.studio.core.StatBlock
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.TextAction
import com.vanta.studio.core.Toggle
import com.vanta.studio.core.VantaDialog
import com.vanta.studio.core.VantaField
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.VantaTheme
import com.vanta.studio.core.paletteFor
import com.vanta.studio.core.typeFor
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.NotificationPrefs
import com.vanta.studio.data.VantaState

@Composable
fun ProfileScreen(
  state: VantaState,
  bars: SystemBars,
  onTheme: (VantaTheme) -> Unit,
  onLanguage: (String) -> Unit,
  onName: (String) -> Unit,
  onNotifications: (NotificationPrefs) -> Unit,
  onReset: () -> Unit,
) {
  val t = LocalVanta.current
  val snackbar = LocalSnackbar.current
  var renameOpen by remember { mutableStateOf(false) }
  var resetOpen by remember { mutableStateOf(false) }
  var licensesOpen by remember { mutableStateOf(false) }
  var nameDraft by remember { mutableStateOf(state.displayName) }
  var nameError by remember { mutableStateOf<String?>(null) }

  Column(
    Modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(top = bars.top)
      .padding(bottom = bars.bottom + 100.dp),
  ) {
    Box(Modifier.fillMaxWidth()) {
      Box(
        Modifier
          .fillMaxWidth()
          .height(220.dp)
          .background(
            Brush.verticalGradient(
              listOf(t.palette.accent.copy(alpha = 0.10f), Color.Transparent),
            )
          ),
      )
      Column(Modifier.padding(horizontal = 20.dp).padding(top = 14.dp)) {
        Meta(if (t.isRtl) "حسابك" else "YOUR ACCOUNT", color = t.palette.accent)
        Spacer(Modifier.height(8.dp))
        Text(
          if (t.isRtl) "الملف" else "Profile",
          style = t.type.displayXl,
          color = t.palette.ink,
        )
        Spacer(Modifier.height(26.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            Modifier
              .size(72.dp)
              .clip(CircleShape)
              .background(t.palette.raised)
              .border(1.dp, t.palette.accent.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              (state.displayName.trim().firstOrNull()?.uppercase()) ?: "V",
              style = t.type.displayMd.copy(fontSize = 30.sp),
              color = t.palette.accent,
            )
          }
          Spacer(Modifier.width(16.dp))
          Column(Modifier.weight(1f)) {
            Text(
              state.displayName.ifBlank { if (t.isRtl) "مستكشف" else "Explorer" },
              style = t.type.displayMd,
              color = t.palette.ink,
              maxLines = 1,
            )
            Spacer(Modifier.height(4.dp))
            Meta(if (t.isRtl) "أستكشف منذ ٢٠٢٤" else "EXPLORING SINCE 2024", color = t.palette.dim)
          }
          GlassButton(
            VantaIcons.Pencil,
            if (t.isRtl) "عدّل الاسم" else "Edit name",
            { nameDraft = state.displayName; nameError = null; renameOpen = true },
            size = 38.dp,
            iconSize = 15.dp,
          )
        }
        Spacer(Modifier.height(24.dp))
        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(t.palette.surface)
            .border(1.dp, t.palette.hairline, RoundedCornerShape(18.dp))
            .padding(vertical = 16.dp),
        ) {
          StatBlock("${state.savedCount}", if (t.isRtl) "محفوظة" else "Saved", Modifier.weight(1f).padding(start = 18.dp))
          Box(Modifier.width(1.dp).height(34.dp).background(t.palette.hairline))
          StatBlock("${state.collections.size}", if (t.isRtl) "مجموعات" else "Collections", Modifier.weight(1f).padding(start = 18.dp))
          Box(Modifier.width(1.dp).height(34.dp).background(t.palette.hairline))
          StatBlock("${state.seen.size}", if (t.isRtl) "شوهدت" else "Seen", Modifier.weight(1f).padding(start = 18.dp))
        }
      }
    }

    Column(Modifier.padding(horizontal = 20.dp)) {
      Spacer(Modifier.height(28.dp))
      SectionHead(
        title = if (t.isRtl) "المظهر" else "Appearance",
        kicker = if (t.isRtl) "السمة" else "THEME",
      )
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(
          Triple(VantaTheme.VOID, if (t.isRtl) "العتمة" else "Void", VantaIcons.Moon),
          Triple(VantaTheme.DUSK, if (t.isRtl) "الغسق" else "Dusk", VantaIcons.Sparkle),
          Triple(VantaTheme.GALLERY, if (t.isRtl) "الورق" else "Gallery", VantaIcons.Sun),
        ).forEach { (theme, label, icon) ->
          ThemeCard(
            theme = theme,
            label = label,
            icon = icon,
            selected = state.theme == theme,
            onClick = { onTheme(theme) },
            modifier = Modifier.weight(1f),
          )
        }
      }
      Spacer(Modifier.height(10.dp))
      Text(
        when (state.theme) {
          VantaTheme.VOID -> if (t.isRtl) "معرض أسود، ضوء جمر" else "Black gallery, ember light"
          VantaTheme.DUSK -> if (t.isRtl) "ليل بنفسجي، ضوء ذهبي" else "Plum night, gold light"
          VantaTheme.GALLERY -> if (t.isRtl) "ورق وحبر" else "Paper and ink"
        },
        style = t.type.bodySm,
        color = t.palette.dim,
      )

      Spacer(Modifier.height(30.dp))
      SectionHead(
        title = if (t.isRtl) "اللغة" else "Language",
        kicker = if (t.isRtl) "الاتجاه والخط" else "DIRECTION AND TYPE",
      )
      Segmented(
        options = listOf("en" to "English", "ar" to "العربية"),
        selectedKey = state.language,
        onSelect = { lang -> if (lang != state.language) onLanguage(lang) },
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(10.dp))
      Text(
        if (t.isRtl) "يتغيّر الاتجاه والخط مع اللغة." else "Layout, type and direction follow the language.",
        style = t.type.bodySm,
        color = t.palette.dim,
      )

      Spacer(Modifier.height(30.dp))
      SectionHead(
        title = if (t.isRtl) "الإشعارات" else "Notifications",
        kicker = if (t.isRtl) "على هذا الجهاز" else "ON THIS DEVICE",
      )
      NotifRow(
        title = if (t.isRtl) "العدد الأسبوعي" else "Weekly edition",
        subtitle = if (t.isRtl) "رسالة منتقاة كل جمعة" else "One curated letter each Friday",
        checked = state.notifications.weekly,
        onCheckedChange = { onNotifications(state.notifications.copy(weekly = it)) },
      )
      NotifRow(
        title = if (t.isRtl) "لوحات جديدة" else "New plates",
        subtitle = if (t.isRtl) "عندما يكبر الأطلس" else "When the atlas grows",
        checked = state.notifications.drops,
        onCheckedChange = { onNotifications(state.notifications.copy(drops = it)) },
      )
      NotifRow(
        title = if (t.isRtl) "تذكير بالمجموعة" else "Collection reminders",
        subtitle = if (t.isRtl) "تذكير بزيارة ما حفظت" else "A nudge to revisit saved places",
        checked = state.notifications.reminders,
        onCheckedChange = { onNotifications(state.notifications.copy(reminders = it)) },
        showRule = false,
      )
      Spacer(Modifier.height(10.dp))
      Text(
        if (t.isRtl) "الإشعارات محفوظة على هذا الجهاز فقط." else "Notifications are stored on this device only.",
        style = t.type.meta,
        color = t.palette.dim,
      )

      Spacer(Modifier.height(30.dp))
      SectionHead(
        title = if (t.isRtl) "حول" else "About",
        kicker = if (t.isRtl) "فانتا" else "VANTA",
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("VANTA", style = t.type.label.copy(letterSpacing = if (t.isRtl) 0.sp else 4.sp), color = t.palette.ink)
        Spacer(Modifier.width(10.dp))
        Mono("v${BuildConfig.VERSION_NAME}", color = t.palette.dim)
      }
      Spacer(Modifier.height(12.dp))
      Text(
        if (t.isRtl) "فانتا أطلس خاص لأماكن تستحقّ الرحلة. كل شيء محفوظ على هذا الجهاز، والتطبيق لا يتصل بالشبكة أبدًا."
        else "VANTA is a private atlas of places worth the journey. Everything lives on this device; the app never connects to the network.",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
      Spacer(Modifier.height(8.dp))
      Text(
        if (t.isRtl) "اللوحات أعمال فنية توليدية أصلية، لا صور فوتوغرافية."
        else "Plates are original generative artworks, not photographs.",
        style = t.type.bodySm,
        color = t.palette.dim,
      )
      Spacer(Modifier.height(12.dp))
      Row(
        Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .clickable { licensesOpen = true }
          .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(VantaIcons.Info, null, tint = t.palette.muted, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(10.dp))
        Text(
          if (t.isRtl) "الخطوط والتراخيص" else "Typefaces and licences",
          style = t.type.titleSm,
          color = t.palette.ink,
          modifier = Modifier.weight(1f),
        )
        Icon(VantaIcons.ChevronRight, null, tint = t.palette.dim, modifier = Modifier.size(14.dp))
      }

      Spacer(Modifier.height(24.dp))
      SectionHead(
        title = if (t.isRtl) "البيانات" else "Data",
        kicker = if (t.isRtl) "محلي" else "LOCAL ONLY",
      )
      Text(
        if (t.isRtl) "${Atlas.all.size} لوحة · ${state.savedCount} محفوظة · ${state.collections.size} مجموعات"
        else "${Atlas.all.size} plates · ${state.savedCount} saved · ${state.collections.size} collections",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
      Spacer(Modifier.height(12.dp))
      TextAction(
        text = if (t.isRtl) "إعادة ضبط الكل" else "Reset everything",
        onClick = { resetOpen = true },
        color = t.palette.danger,
      )
      Spacer(Modifier.height(40.dp))
      Text(
        "VANTA · ${if (t.isRtl) "فنّ الاكتشاف" else "THE ART OF DISCOVERY"}",
        style = t.type.meta,
        color = t.palette.dim,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
      )
      Spacer(Modifier.height(20.dp))
    }
  }

  if (renameOpen) {
    VantaDialog(onDismiss = { renameOpen = false }) {
      Text(
        if (t.isRtl) "اسمك" else "Your name",
        style = t.type.displayMd,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(16.dp))
      VantaField(
        value = nameDraft,
        onValueChange = { nameDraft = it; nameError = null },
        label = if (t.isRtl) "الاسم" else "NAME",
        placeholder = if (t.isRtl) "مستكشف" else "Explorer",
        error = nameError,
        maxChars = 24,
      )
      Spacer(Modifier.height(22.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton(if (t.isRtl) "إلغاء" else "Cancel", { renameOpen = false }, Modifier.weight(1f))
        PrimaryButton(
          text = if (t.isRtl) "حفظ" else "Save",
          onClick = {
            if (nameDraft.isBlank()) {
              nameError = if (t.isRtl) "أدخل اسمًا" else "Enter a name"
            } else {
              onName(nameDraft)
              renameOpen = false
            }
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }

  if (resetOpen) {
    VantaDialog(onDismiss = { resetOpen = false }) {
      Text(
        if (t.isRtl) "إعادة ضبط الكل" else "Reset everything",
        style = t.type.displayMd,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(10.dp))
      Text(
        if (t.isRtl) "سيؤدي هذا إلى حذف كل لوحة ومجموعة وتفضيل من هذا الجهاز. لا يمكن التراجع."
        else "This removes every saved plate, collection and preference from this device. It cannot be undone.",
        style = t.type.bodySm,
        color = t.palette.muted,
      )
      Spacer(Modifier.height(22.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        GhostButton(if (t.isRtl) "إلغاء" else "Cancel", { resetOpen = false }, Modifier.weight(1f))
        PrimaryButton(
          text = if (t.isRtl) "إعادة الضبط" else "Reset",
          onClick = {
            onReset()
            resetOpen = false
            snackbar?.show(if (t.isRtl) "أُعيد الضبط" else "Everything reset")
          },
          modifier = Modifier.weight(1f),
        )
      }
    }
  }

  if (licensesOpen) {
    VantaDialog(onDismiss = { licensesOpen = false }) {
      Text(
        if (t.isRtl) "الخطوط والتراخيص" else "Typefaces",
        style = t.type.displayMd,
        color = t.palette.ink,
      )
      Spacer(Modifier.height(12.dp))
      Column(Modifier.heightIn(max = 320.dp).verticalScroll(rememberScrollState())) {
        listOf(
          "DM Serif Display" to "SIL Open Font License 1.1",
          "IBM Plex Sans" to "SIL Open Font License 1.1",
          "IBM Plex Mono" to "SIL Open Font License 1.1",
          "IBM Plex Sans Arabic" to "SIL Open Font License 1.1",
          "Amiri" to "SIL Open Font License 1.1",
        ).forEach { (font, licence) ->
          Text(font, style = t.type.titleSm, color = t.palette.ink)
          Spacer(Modifier.height(2.dp))
          Text(licence, style = t.type.meta, color = t.palette.dim)
          Spacer(Modifier.height(12.dp))
        }
        Text(
          if (t.isRtl) "اللوحات من رسم فانتا التوليدي. لا تُستخدم صور خارجية."
          else "Plates are drawn by VANTA’s generative engine. No external imagery is used.",
          style = t.type.bodySm,
          color = t.palette.muted,
        )
      }
      Spacer(Modifier.height(20.dp))
      PrimaryButton(
        text = if (t.isRtl) "تم" else "Done",
        onClick = { licensesOpen = false },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

@Composable
private fun ThemeCard(
  theme: VantaTheme,
  label: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val t = LocalVanta.current
  val palette = paletteFor(theme)
  Column(
    modifier
      .clip(RoundedCornerShape(16.dp))
      .background(palette.background)
      .border(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) palette.accent else palette.hairline,
        shape = RoundedCornerShape(16.dp),
      )
      .clickable(onClick = onClick)
      .padding(10.dp),
  ) {
    Box(
      Modifier
        .fillMaxWidth()
        .height(52.dp)
        .clip(RoundedCornerShape(9.dp))
        .background(palette.surface),
    ) {
      Box(
        Modifier
          .align(Alignment.TopStart)
          .padding(8.dp)
          .size(15.dp)
          .clip(CircleShape)
          .background(palette.accent),
      )
      Column(Modifier.align(Alignment.BottomStart).padding(8.dp)) {
        Box(Modifier.fillMaxWidth(0.72f).height(3.dp).clip(CircleShape).background(palette.ink.copy(alpha = 0.82f)))
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth(0.44f).height(2.dp).clip(CircleShape).background(palette.ink.copy(alpha = 0.3f)))
      }
      Icon(
        icon,
        null,
        tint = palette.ink.copy(alpha = 0.65f),
        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp).size(13.dp),
      )
    }
    Spacer(Modifier.height(12.dp))
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(label, style = t.type.label, color = palette.ink, maxLines = 1, modifier = Modifier.weight(1f))
      if (selected) {
        Box(
          Modifier.size(14.dp).clip(CircleShape).background(palette.accent),
          contentAlignment = Alignment.Center,
        ) {
          Icon(VantaIcons.Check, null, tint = palette.onAccent, modifier = Modifier.size(8.dp))
        }
      }
    }
  }
}

@Composable
private fun NotifRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  showRule: Boolean = true,
) {
  val t = LocalVanta.current
  Column(Modifier.fillMaxWidth()) {
    Row(
      Modifier.fillMaxWidth().padding(vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(Modifier.weight(1f)) {
        Text(title, style = t.type.titleSm, color = t.palette.ink)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, style = t.type.bodySm, color = t.palette.dim)
      }
      Spacer(Modifier.width(12.dp))
      Toggle(checked = checked, onCheckedChange = onCheckedChange)
    }
    if (showRule) Rule()
  }
}
