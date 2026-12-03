package com.vanta.studio.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vanta.studio.core.GlassButton
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.Meta
import com.vanta.studio.core.Mono
import com.vanta.studio.core.PlateArt
import com.vanta.studio.core.PlateStamp
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.plateSpec
import com.vanta.studio.data.Discovery
import com.vanta.studio.data.ltrIsolated
import com.vanta.studio.data.terrainLabel

@Composable
fun ViewerScreen(
  discovery: Discovery,
  initialPage: Int,
  bars: SystemBars,
  onClose: () -> Unit,
) {
  val t = LocalVanta.current
  val pager = rememberPagerState(initialPage = initialPage.coerceIn(0, 2)) { 3 }
  var chrome by remember { mutableStateOf(true) }

  Box(
    Modifier
      .fillMaxSize()
      .background(Color.Black)
      .pointerInput(Unit) {
        detectTapGestures(onTap = { chrome = !chrome })
      },
  ) {
    HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
      Box(Modifier.fillMaxSize()) {
        PlateArt(
          spec = plateSpec(discovery.palette, discovery.terrain, discovery.seed, variant = page + 1),
          modifier = Modifier.fillMaxSize(),
          contentDescription = discovery.title.of(t.language),
        )
        Box(
          Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                0f to Color.Black.copy(alpha = 0.45f),
                0.3f to Color.Transparent,
                0.7f to Color.Transparent,
                1f to Color.Black.copy(alpha = 0.72f),
              )
            ),
        )
      }
    }

    AnimatedVisibility(
      visible = chrome,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.TopCenter),
    ) {
      Row(
        Modifier
          .fillMaxWidth()
          .padding(top = bars.top)
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        GlassButton(VantaIcons.Close, if (t.isRtl) "إغلاق" else "Close", onClose, strong = true)
        Spacer(Modifier.weight(1f))
        Mono(
          "0${pager.currentPage + 1} / 03",
          color = Color.White.copy(alpha = 0.8f),
        )
      }
    }

    AnimatedVisibility(
      visible = chrome,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.align(Alignment.BottomCenter),
    ) {
      Column(
        Modifier
          .fillMaxWidth()
          .padding(horizontal = 22.dp)
          .padding(bottom = bars.bottom + 22.dp),
      ) {
        PlateStamp(discovery.plate, color = Color.White.copy(alpha = 0.65f))
        Spacer(Modifier.height(12.dp))
        Text(
          discovery.title.of(t.language),
          style = t.type.displayLg,
          color = Color.White,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          terrainLabel(discovery.terrain, t.language) + " · " + discovery.place.of(t.language) + " · " + discovery.coordinateLabel().ltrIsolated(),
          style = t.type.meta,
          color = Color.White.copy(alpha = 0.65f),
        )
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          repeat(3) { i ->
            Box(
              Modifier
                .size(if (i == pager.currentPage) 18.dp else 5.dp, 3.dp)
                .clip(CircleShape)
                .background(if (i == pager.currentPage) Color.White else Color.White.copy(alpha = 0.3f)),
            )
          }
          Spacer(Modifier.width(8.dp))
          Meta(
            if (t.isRtl) "اسحب للتنقل" else "SWIPE TO MOVE",
            color = Color.White.copy(alpha = 0.45f),
          )
        }
      }
    }
  }
}

@Composable
fun SplashScreen(
  bars: SystemBars,
  onDone: () -> Unit,
) {
  val t = LocalVanta.current
  val anim = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    anim.animateTo(1f, tween(1050, easing = com.vanta.studio.core.VantaMotion.EaseOut))
    kotlinx.coroutines.delay(420)
    onDone()
  }

  Box(Modifier.fillMaxSize().background(t.palette.background)) {
    Box(
      Modifier
        .fillMaxSize()
        .background(
          Brush.radialGradient(
            0f to t.palette.accent.copy(alpha = 0.12f * anim.value),
            0.55f to t.palette.accent.copy(alpha = 0.03f * anim.value),
            1f to Color.Transparent,
            center = androidx.compose.ui.geometry.Offset(700f, 520f),
            radius = 1100f,
          )
        ),
    )
    Column(
      Modifier.align(Alignment.Center).padding(horizontal = 30.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        "VANTA",
        style = t.type.displayXl.copy(
          fontSize = 38.sp,
          letterSpacing = if (t.isRtl) 0.sp else (14f - 5f * anim.value).sp,
        ),
        color = t.palette.ink.copy(alpha = anim.value),
      )
      Spacer(Modifier.height(18.dp))
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          Modifier
            .width(54.dp * anim.value)
            .height(1.dp)
            .background(t.palette.accent.copy(alpha = 0.6f * anim.value))
        )
        Spacer(Modifier.width(10.dp))
        Box(
          Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(t.palette.accent.copy(alpha = anim.value)),
        )
        Spacer(Modifier.width(10.dp))
        Box(
          Modifier
            .width(54.dp * anim.value)
            .height(1.dp)
            .background(t.palette.accent.copy(alpha = 0.6f * anim.value))
        )
      }
      Spacer(Modifier.height(18.dp))
      Meta(
        if (t.isRtl) "فنّ الاكتشاف" else "THE ART OF DISCOVERY",
        color = t.palette.muted.copy(alpha = anim.value),
      )
    }

    Column(
      Modifier.align(Alignment.BottomCenter).padding(bottom = bars.bottom + 40.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Box(Modifier.width(120.dp).height(1.dp).background(t.palette.hairline)) {
        Box(
          Modifier
            .fillMaxWidth(anim.value)
            .height(1.dp)
            .background(t.palette.accent),
        )
      }
      Spacer(Modifier.height(14.dp))
      Mono(
        if (t.isRtl) "نُركّب الأطلس…" else "COMPOSING THE ATLAS",
        color = t.palette.dim.copy(alpha = 0.4f + 0.6f * anim.value),
      )
    }
  }
}
