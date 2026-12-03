package com.vanta.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.github.takahirom.roborazzi.captureRoboImage
import com.vanta.studio.core.LocalHaptics
import com.vanta.studio.core.LocalSnackbar
import com.vanta.studio.core.LocalSystemBars
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaTheme
import com.vanta.studio.core.paletteFor
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.VantaCollection
import com.vanta.studio.data.VantaState
import com.vanta.studio.ui.CollectionScreen
import com.vanta.studio.ui.CreateScreen
import com.vanta.studio.ui.DetailScreen
import com.vanta.studio.ui.ExploreScreen
import com.vanta.studio.ui.ExploreUiState
import com.vanta.studio.ui.FilterSheetContent
import com.vanta.studio.ui.HomeScreen
import com.vanta.studio.ui.ProfileScreen
import com.vanta.studio.ui.SearchScreen
import com.vanta.studio.ui.SplashScreen
import com.vanta.studio.ui.ViewerScreen
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {

  @get:Rule
  val compose = createComposeRule()

  private val bars = SystemBars(24.dp, 16.dp)

  private val demoState = VantaState(
    saved = listOf("quiet-ice", "wadi", "salt-mirror", "long-light"),
    collections = listOf(
      VantaCollection(
        id = "c1", name = "Silence and stone", note = "Places where the wind does the talking.",
        accent = 0xFF8FC0A9, coverId = "quiet-ice",
        itemIds = listOf("quiet-ice", "salt-mirror"), createdAt = 0L,
      ),
      VantaCollection(
        id = "c2", name = "Cold light", note = "For the blue hour.",
        accent = 0xFF7FB6C6, coverId = "white-silence",
        itemIds = listOf("white-silence"), createdAt = 0L,
      ),
    ),
    displayName = "Noor",
    seen = setOf("quiet-ice", "wadi", "salt-mirror"),
  )

  @Composable
  private fun Harness(
    theme: VantaTheme = VantaTheme.VOID,
    language: String = "en",
    content: @Composable () -> Unit,
  ) {
    VantaTheme(theme = theme, language = language, motion = false) {
      CompositionLocalProvider(
        LocalLayoutDirection provides if (language == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr,
        LocalSystemBars provides bars,
        LocalHaptics provides {},
        LocalSnackbar provides null,
      ) {
        Box(Modifier.fillMaxSize().background(paletteFor(theme).background)) { content() }
      }
    }
  }

  private fun capture(name: String) {
    compose.waitForIdle()
    compose.onRoot().captureRoboImage("build/screenshots/$name.png")
  }

  @Test
  fun home() {
    compose.setContent {
      Harness {
        HomeScreen(
          state = demoState, bars = bars,
          onOpen = {}, onToggleSave = {}, onExplore = {}, onChapter = {},
          onCollection = {}, onProfile = {}, onSearch = {}, onShare = {},
        )
      }
    }
    capture("01_home_en")
  }

  @Test
  fun explore() {
    compose.setContent {
      Harness {
        ExploreScreen(
          state = demoState, ui = ExploreUiState(), bars = bars,
          onOpen = {}, onToggleSave = {}, onSearch = {},
        )
      }
    }
    capture("02_explore_en")
  }

  @Test
  fun detail() {
    compose.setContent {
      Harness {
        DetailScreen(
          discovery = Atlas.featured, state = demoState, bars = bars,
          onBack = {}, onToggleSaveId = {}, onToggleInCollection = { _, _ -> },
          onCreateCollection = {}, onOpen = {}, onViewPlate = {},
        )
      }
    }
    capture("03_detail_en")
  }

  @Test
  fun collection() {
    compose.setContent {
      Harness {
        CollectionScreen(
          state = demoState, bars = bars, onOpen = {}, onToggleSave = {},
          onRestore = { _, _ -> }, onToggleInCollection = { _, _ -> },
          onCreate = {}, onEdit = {}, onDelete = {}, onExplore = {},
        )
      }
    }
    capture("04_collection_en")
  }

  @Test
  fun create() {
    compose.setContent {
      Harness {
        CreateScreen(
          existing = null, bars = bars, isNameTaken = { false },
          onBack = {}, onSubmit = { _, _, _, _ -> }, onDelete = {},
        )
      }
    }
    capture("05_create_en")
  }

  @Test
  fun profile() {
    compose.setContent {
      Harness {
        ProfileScreen(
          state = demoState, bars = bars, onTheme = {}, onLanguage = {},
          onName = {}, onNotifications = {}, onReset = {},
        )
      }
    }
    capture("06_profile_en")
  }

  @Test
  fun search() {
    val ui = ExploreUiState().apply { query = "ice" }
    compose.setContent {
      Harness {
        SearchScreen(
          state = demoState, ui = ui, bars = bars, onBack = {}, onOpen = {},
          onToggleSave = {}, onCommitSearch = {}, onClearRecent = {},
        )
      }
    }
    capture("07_search_en")
  }

  @Test
  fun arabicHome() {
    compose.setContent {
      Harness(language = "ar") {
        HomeScreen(
          state = demoState.copy(language = "ar"), bars = bars,
          onOpen = {}, onToggleSave = {}, onExplore = {}, onChapter = {},
          onCollection = {}, onProfile = {}, onSearch = {}, onShare = {},
        )
      }
    }
    capture("08_home_ar")
  }

  @Test
  fun splash() {
    compose.setContent { Harness { SplashScreen(bars) {} } }
    capture("00_splash_en")
  }

  @Test
  fun filterSheet() {
    compose.setContent {
      Harness {
        Box(Modifier.fillMaxSize().background(paletteFor(VantaTheme.VOID).surface)) {
          FilterSheetContent(
            filters = com.vanta.studio.data.Filters(
              terrains = setOf(com.vanta.studio.core.Terrain.ICE),
              efforts = setOf(com.vanta.studio.data.Effort.DEMANDING),
            ),
            language = "en", resultCount = 3, onChange = {}, onClose = {},
          )
        }
      }
    }
    capture("09_filters_en")
  }

  @Test
  fun viewer() {
    compose.setContent {
      Harness {
        ViewerScreen(Atlas.featured, 0, bars) {}
      }
    }
    capture("10_viewer_en")
  }
}
