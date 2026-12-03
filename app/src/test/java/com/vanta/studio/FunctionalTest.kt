package com.vanta.studio

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vanta.studio.core.LocalHaptics
import com.vanta.studio.core.LocalSystemBars
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaTheme
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.VantaViewModel
import com.vanta.studio.ui.Routes
import com.vanta.studio.ui.VantaApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class FunctionalTest {

  @get:Rule
  val compose = createComposeRule()

  private lateinit var app: Application

  @Before
  fun setUp() {
    app = ApplicationProvider.getApplicationContext()
    app.getSharedPreferences("vanta.store", Application.MODE_PRIVATE).edit().clear().commit()
  }

  private fun newVm(): VantaViewModel = VantaViewModel(app)

  private fun launch(vm: VantaViewModel, start: String = Routes.HOME) {
    compose.setContent {
      val state by vm.state.collectAsState()
      VantaTheme(state.theme, state.language, motion = false) {
        CompositionLocalProvider(
          LocalSystemBars provides SystemBars(24.dp, 16.dp),
          LocalHaptics provides {},
        ) {
          VantaApp(
            vm = vm, state = state, bars = SystemBars(24.dp, 16.dp),
            motion = false, startRoute = start, onLanguageChange = { vm.setLanguage(it) },
          )
        }
      }
    }
    compose.waitForIdle()
  }

  private fun clickText(text: String) {
    compose.onAllNodesWithText(text).onFirst().performClick()
    compose.waitForIdle()
  }

  @Test
  fun navigation_home_to_detail_and_back() {
    val vm = newVm()
    launch(vm)
    compose.onNodeWithText("Enter the story").assertIsDisplayed()
    clickText("Enter the story")
    compose.onAllNodesWithText("The Quiet Ice").onFirst().assertIsDisplayed()
    compose.onNodeWithText("AT A GLANCE").assertIsDisplayed()
    compose.onNodeWithContentDescription("Back").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("CURATOR’S NOTE").assertIsDisplayed()
  }

  @Test
  fun bottom_navigation_reaches_all_tabs() {
    val vm = newVm()
    launch(vm)
    clickText("Explore")
    compose.onNodeWithText("THE ATLAS").assertIsDisplayed()
    clickText("Collection")
    compose.onNodeWithText("YOUR ATLAS").assertIsDisplayed()
    clickText("Profile")
    compose.onNodeWithText("YOUR ACCOUNT").assertIsDisplayed()
    clickText("Home")
    compose.onNodeWithText("CURATOR’S NOTE").assertIsDisplayed()
  }

  @Test
  fun search_finds_results_and_clears() {
    val vm = newVm()
    launch(vm, start = Routes.EXPLORE)
    clickText("Search places, terrain, moods")
    compose.onNodeWithTag("search_input").performTextInput("ice")
    compose.waitForIdle()
    compose.onNodeWithText("3 RESULTS").assertIsDisplayed()
    compose.onAllNodesWithText("The Quiet Ice").onFirst().assertIsDisplayed()
    compose.onNodeWithContentDescription("Clear").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Search the atlas").assertIsDisplayed()
    compose.onNodeWithTag("search_input").performTextInput("zzzz")
    compose.waitForIdle()
    compose.onNodeWithText("Nothing found").assertIsDisplayed()
  }

  @Test
  fun save_and_unsave_from_detail() {
    val vm = newVm()
    launch(vm, start = Routes.detail("wadi"))
    compose.onNodeWithContentDescription("Save plate").performClick()
    compose.waitForIdle()
    assertTrue(vm.state.value.saved.contains("wadi"))
    compose.onAllNodesWithContentDescription("Remove from saved").onFirst().performClick()
    compose.waitForIdle()
    assertFalse(vm.state.value.saved.contains("wadi"))
  }

  @Test
  fun create_collection_validates_and_persists() {
    val vm = newVm()
    launch(vm, start = Routes.COLLECTION)
    compose.onNodeWithContentDescription("New collection").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Create collection").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Give it at least 3 characters").assertIsDisplayed()
    compose.onNodeWithTag("field_name").performTextInput("Silence and stone")
    compose.onNodeWithText("Create collection").performClick()
    compose.waitForIdle()
    compose.onNodeWithText("Collection created").assertIsDisplayed()
    compose.mainClock.advanceTimeBy(1200)
    compose.waitForIdle()
    assertEquals(1, vm.state.value.collections.size)
    assertEquals("Silence and stone", vm.state.value.collections.first().name)
    // survives a fresh view model (activity recreation equivalent)
    val reloaded = newVm()
    assertEquals(1, reloaded.state.value.collections.size)
  }

  @Test
  fun filters_apply_and_reset() {
    val vm = newVm()
    launch(vm, start = Routes.EXPLORE)
    clickText("Dunes")
    compose.onNodeWithText("2 plates").assertIsDisplayed()
    compose.onNodeWithContentDescription("Filters").performClick()
    compose.waitForIdle()
    clickText("Ice")
    clickText("Show 4 plates")
    compose.onNodeWithText("4 plates").assertIsDisplayed()
    compose.onNodeWithContentDescription("Filters").performClick()
    compose.waitForIdle()
    clickText("Reset")
    clickText("Show 14 plates")
    compose.waitForIdle()
    compose.onNodeWithText("14 plates").assertIsDisplayed()
  }

  @Test
  fun collection_edit_and_delete() {
    val vm = newVm()
    vm.createCollection("Cold light", "For the blue hour", 0xFF7FB6C6, "white-silence")
    launch(vm, start = Routes.COLLECTION)
    clickText("Cold light")
    compose.onNodeWithContentDescription("Edit").performClick()
    compose.waitForIdle()
    compose.onNodeWithTag("field_name").performTextClearance()
    compose.onNodeWithTag("field_name").performTextInput("Blue hour")
    clickText("Save changes")
    compose.mainClock.advanceTimeBy(1200)
    compose.waitForIdle()
    assertEquals("Blue hour", vm.state.value.collections.first().name)
    compose.onNodeWithContentDescription("Edit").performClick()
    compose.waitForIdle()
    clickText("Delete collection")
    clickText("Delete")
    compose.waitForIdle()
    assertTrue(vm.state.value.collections.isEmpty())
  }

  @Test
  fun theme_and_language_persist() {
    val vm = newVm()
    vm.setTheme(com.vanta.studio.core.VantaTheme.DUSK)
    vm.setLanguage("ar")
    val reloaded = newVm()
    assertEquals(com.vanta.studio.core.VantaTheme.DUSK, reloaded.state.value.theme)
    assertEquals("ar", reloaded.state.value.language)
  }

  @Test
  fun saved_items_survive_recreation_and_undo_restores() {
    val vm = newVm()
    vm.toggleSaved("wadi")
    vm.toggleSaved("quiet-ice")
    val reloaded = newVm()
    assertEquals(listOf("quiet-ice", "wadi"), reloaded.state.value.saved)
    reloaded.toggleSaved("wadi")
    assertEquals(listOf("quiet-ice"), reloaded.state.value.saved)
    reloaded.restoreSaved("wadi", 1)
    assertEquals(listOf("quiet-ice", "wadi"), reloaded.state.value.saved)
  }

  @Test
  fun collection_membership_toggle() {
    val vm = newVm()
    val c = vm.createCollection("Stone", "", 0xFFE8A44C, "stone-library")
    vm.toggleInCollection(c.id, "stone-library")
    assertEquals(listOf("stone-library"), vm.state.value.collections.first().itemIds)
    vm.toggleInCollection(c.id, "stone-library")
    assertTrue(vm.state.value.collections.first().itemIds.isEmpty())
  }

  @Test
  fun atlas_search_is_bilingual() {
    assertEquals(3, Atlas.search("ice", com.vanta.studio.data.Filters(), com.vanta.studio.data.SortKey.CURATED, "en").size)
    assertTrue(Atlas.search("جليد", com.vanta.studio.data.Filters(), com.vanta.studio.data.SortKey.CURATED, "ar").isNotEmpty())
    assertEquals(0, Atlas.search("zzzz", com.vanta.studio.data.Filters(), com.vanta.studio.data.SortKey.CURATED, "en").size)
  }
}
