package com.vanta.studio

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vanta.studio.core.LocalSystemBars
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaTheme
import com.vanta.studio.core.paletteFor
import com.vanta.studio.data.VantaViewModel
import com.vanta.studio.ui.VantaApp
import java.util.Locale

class MainActivity : ComponentActivity() {

  override fun attachBaseContext(newBase: Context) {
    val language = newBase
      .getSharedPreferences("vanta.store", Context.MODE_PRIVATE)
      .getString("language", null)
    super.attachBaseContext(
      if (language == "ar" || language == "en") newBase.withLocale(language) else newBase
    )
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: VantaViewModel = viewModel()
      val state by vm.state.collectAsStateWithLifecycle()
      val bars = rememberSystemBars()
      val view = LocalView.current
      val palette = paletteFor(state.theme)

      SideEffect {
        val window = view.context.findActivity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
          isAppearanceLightStatusBars = palette.isLight
          isAppearanceLightNavigationBars = palette.isLight
        }
      }

      VantaTheme(theme = state.theme, language = state.language) {
        CompositionLocalProvider(LocalSystemBars provides bars) {
          VantaApp(
            vm = vm,
            state = state,
            bars = bars,
            onLanguageChange = { language ->
              vm.setLanguage(language)
              recreate()
            },
          )
        }
      }
    }
  }
}

@Composable
private fun rememberSystemBars(): SystemBars {
  val density = LocalDensity.current
  val insets = WindowInsets.systemBars
  val top = with(density) { insets.getTop(this).toDp() }
  val bottom = with(density) { insets.getBottom(this).toDp() }
  return SystemBars(top, bottom)
}

private fun Context.withLocale(language: String): Context {
  val locale = Locale(language)
  Locale.setDefault(locale)
  val config = Configuration(resources.configuration)
  config.setLocale(locale)
  config.setLayoutDirection(locale)
  return createConfigurationContext(config)
}

private fun Context.findActivity(): Activity? {
  var context = this
  while (context is ContextWrapper) {
    if (context is Activity) return context
    context = context.baseContext
  }
  return null
}
