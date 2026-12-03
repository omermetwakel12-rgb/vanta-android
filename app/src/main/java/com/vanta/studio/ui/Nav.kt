package com.vanta.studio.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PillShape
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.VantaMotion

object Routes {
  const val SPLASH = "splash"
  const val HOME = "home"
  const val EXPLORE = "explore"
  const val COLLECTION = "collection"
  const val PROFILE = "profile"
  const val SEARCH = "search"
  const val DETAIL = "detail"
  const val CREATE = "create"
  const val VIEWER = "viewer"

  fun detail(id: String) = "$DETAIL/$id"
  fun collection(id: String) = "$COLLECTION/$id"
  fun create(editId: String? = null) = if (editId == null) CREATE else "$CREATE?edit=$editId"
  fun viewer(id: String, index: Int) = "$VIEWER/$id?index=$index"
  fun explore(chapter: String? = null, terrain: String? = null): String {
    val params = listOfNotNull(
      chapter?.let { "chapter=$it" },
      terrain?.let { "terrain=$it" },
    )
    return if (params.isEmpty()) EXPLORE else "$EXPLORE?" + params.joinToString("&")
  }
}

data class NavDestination(
  val route: String,
  val labelEn: String,
  val labelAr: String,
  val icon: ImageVector,
)

val TabDestinations = listOf(
  NavDestination(Routes.HOME, "Home", "الرئيسية", VantaIcons.Compass),
  NavDestination(Routes.EXPLORE, "Explore", "استكشف", VantaIcons.Explore),
  NavDestination(Routes.COLLECTION, "Collection", "مجموعتي", VantaIcons.Layers),
  NavDestination(Routes.PROFILE, "Profile", "الملف", VantaIcons.Profile),
)

@Composable
fun VantaBottomBar(
  currentRoute: String?,
  bars: SystemBars,
  onSelect: (String) -> Unit,
) {
  val t = LocalVanta.current
  Box(
    Modifier
      .fillMaxWidth()
      .padding(start = 18.dp, end = 18.dp, bottom = bars.bottom + 10.dp)
      .height(66.dp)
      .clip(PillShape)
      .background(t.palette.raised.copy(alpha = 0.94f))
      .border(1.dp, t.palette.hairline, PillShape),
  ) {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
      TabDestinations.forEach { destination ->
        val active = currentRoute == destination.route
        val tint by animateColorAsState(
          if (active) t.palette.accent else t.palette.dim,
          VantaMotion.tween(VantaMotion.Fast), label = "tab-tint",
        )
        val labelColor by animateColorAsState(
          if (active) t.palette.ink else t.palette.dim,
          VantaMotion.tween(VantaMotion.Fast), label = "tab-label",
        )
        val scale by animateFloatAsState(if (active) 1.06f else 1f, VantaMotion.press(), label = "tab-scale")
        Column(
          Modifier
            .weight(1f)
            .fillMaxSize()
            .clickable { onSelect(destination.route) },
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          Icon(
            destination.icon,
            null,
            tint = tint,
            modifier = Modifier.size(21.dp).graphicsLayer { scaleX = scale; scaleY = scale },
          )
          Spacer(Modifier.height(5.dp))
          Text(
            if (t.isRtl) destination.labelAr else destination.labelEn,
            style = t.type.label.copy(fontSize = if (t.isRtl) 9.sp else 8.sp, letterSpacing = if (t.isRtl) 0.sp else 0.8.sp),
            color = labelColor,
            maxLines = 1,
            textAlign = TextAlign.Center,
          )
        }
      }
    }
  }
}

@Composable
fun ScreenTopBar(
  title: String?,
  onBack: (() -> Unit)?,
  modifier: Modifier = Modifier,
  trailing: @Composable (() -> Unit)? = null,
  kicker: String? = null,
) {
  val t = LocalVanta.current
  Row(
    modifier
      .fillMaxWidth()
      .padding(horizontal = 18.dp, vertical = 10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (onBack != null) {
      GlassButton(VantaIcons.ArrowLeft, if (t.isRtl) "رجوع" else "Back", onBack, size = 40.dp)
      Spacer(Modifier.width(12.dp))
    }
    Column(Modifier.weight(1f)) {
      if (kicker != null) {
        Meta(kicker, color = t.palette.accent)
        Spacer(Modifier.height(2.dp))
      }
      if (title != null) {
        Text(
          title,
          style = t.type.titleLg,
          color = t.palette.ink,
          maxLines = 1,
        )
      }
    }
    trailing?.invoke()
  }
}

@Composable
fun PageTitle(
  kicker: String,
  title: String,
  subtitle: String? = null,
  modifier: Modifier = Modifier,
) {
  val t = LocalVanta.current
  Column(modifier.fillMaxWidth()) {
    Meta(kicker, color = t.palette.accent)
    Spacer(Modifier.height(10.dp))
    Text(title, style = t.type.displayXl, color = t.palette.ink)
    if (subtitle != null) {
      Spacer(Modifier.height(8.dp))
      Text(subtitle, style = t.type.bodySm, color = t.palette.muted)
    }
  }
}

@Composable
fun StatusBarScrim(bars: SystemBars) {
  val t = LocalVanta.current
  Box(
    Modifier
      .fillMaxWidth()
      .height(bars.top)
      .background(t.palette.background.copy(alpha = 0.0f)),
  )
}

@Composable
fun Dot(active: Boolean, modifier: Modifier = Modifier) {
  val t = LocalVanta.current
  val size by animateFloatAsState(if (active) 1f else 0.001f, VantaMotion.press(), label = "dot")
  Box(
    modifier
      .size(3.dp)
      .graphicsLayer { scaleX = size; scaleY = size }
      .clip(CircleShape)
      .background(t.palette.accent),
  )
}

@Composable
fun TitleRule(color: Color = LocalVanta.current.palette.hairline) {
  Spacer(Modifier.fillMaxWidth().height(1.dp).background(color))
}

@Composable
fun TopScrim(bars: SystemBars) {
  val t = LocalVanta.current
  Box(
    Modifier
      .fillMaxWidth()
      .height(bars.top + 64.dp)
      .background(
        androidx.compose.ui.graphics.Brush.verticalGradient(
          0f to t.palette.scrim.copy(alpha = 0.65f),
          1f to Color.Transparent,
        )
      ),
  )
}

@Composable
fun EdgeTopBar(
  bars: SystemBars,
  onProfile: () -> Unit,
  savedCount: Int,
) {
  val t = LocalVanta.current
  Row(
    Modifier
      .fillMaxWidth()
      .statusBarsPadding()
      .padding(horizontal = 20.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column {
      Text(
        "VANTA",
        style = t.type.label.copy(letterSpacing = if (t.isRtl) 0.sp else 3.sp),
        color = t.palette.ink,
      )
      Spacer(Modifier.height(3.dp))
      Meta(if (t.isRtl) "العدد ٠٧ · كانون الأول" else "EDITION 07 · DECEMBER", color = Color.White.copy(alpha = 0.55f))
    }
    Spacer(Modifier.weight(1f))
    if (savedCount > 0) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(VantaIcons.Heart, null, tint = t.palette.accent, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(5.dp))
        Mono("$savedCount", color = Color.White.copy(alpha = 0.75f))
        Spacer(Modifier.width(14.dp))
      }
    }
    GlassButton(VantaIcons.Profile, if (t.isRtl) "الملف" else "Profile", onProfile, size = 38.dp, iconSize = 17.dp)
  }
}

@Composable
fun SearchBarButton(
  hint: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  onFilter: (() -> Unit)? = null,
  filterCount: Int = 0,
) {
  val t = LocalVanta.current
  Row(
    modifier
      .fillMaxWidth()
      .height(50.dp)
      .clip(PillShape)
      .background(t.palette.raised)
      .border(1.dp, t.palette.hairline, PillShape)
      .clickable(onClick = onClick)
      .padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(VantaIcons.Search, null, tint = t.palette.dim, modifier = Modifier.size(16.dp))
    Spacer(Modifier.width(10.dp))
    Text(hint, style = t.type.bodySm, color = t.palette.dim, maxLines = 1, modifier = Modifier.weight(1f))
    if (onFilter != null) {
      Box(
        Modifier
          .size(32.dp)
          .clip(CircleShape)
          .clickable(onClick = onFilter),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          VantaIcons.Sliders,
          if (t.isRtl) "تصفية" else "Filters",
          tint = if (filterCount > 0) t.palette.accent else t.palette.muted,
          modifier = Modifier.size(16.dp),
        )
        if (filterCount > 0) {
          Box(Modifier.align(Alignment.TopEnd).size(6.dp).clip(CircleShape).background(t.palette.accent))
        }
      }
    }
  }
}
