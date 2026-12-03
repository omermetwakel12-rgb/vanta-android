package com.vanta.studio.ui

import android.content.Intent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vanta.studio.core.LocalHaptics
import com.vanta.studio.core.LocalSnackbar
import com.vanta.studio.core.LocalVanta
import com.vanta.studio.core.SystemBars
import com.vanta.studio.core.VantaIcons
import com.vanta.studio.core.VantaSnackbar
import com.vanta.studio.core.VantaTheme
import com.vanta.studio.core.typeFor
import com.vanta.studio.data.Atlas
import com.vanta.studio.data.Filters
import com.vanta.studio.data.VantaState
import com.vanta.studio.data.VantaViewModel
import com.vanta.studio.core.Terrain

@Composable
fun VantaApp(
  vm: VantaViewModel,
  state: VantaState,
  bars: SystemBars,
  motion: Boolean = true,
  startRoute: String = Routes.SPLASH,
  onLanguageChange: (String) -> Unit,
) {
  val nav = rememberNavController()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  val snackbar = remember { VantaSnackbar(snackbarHostState, scope) }
  val ui = remember { ExploreUiState() }
  val haptic = LocalHapticFeedback.current
  val context = LocalContext.current
  val t = LocalVanta.current

  val backStack by nav.currentBackStackEntryAsState()
  val route = backStack?.destination?.route
  val baseRoute = route?.substringBefore('?')
  val showNav = baseRoute == Routes.HOME || baseRoute == Routes.EXPLORE ||
    baseRoute == Routes.COLLECTION || baseRoute == Routes.PROFILE

  val goTab: (String) -> Unit = { target ->
    if (baseRoute == target) {
      // re-tap: scroll to top is handled by screens; keep a subtle no-op
    } else {
      nav.navigate(target) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
      }
    }
  }

  CompositionLocalProvider(
    LocalSnackbar provides snackbar,
    LocalHaptics provides { strong ->
      haptic.performHapticFeedback(if (strong) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
    },
  ) {
    Box(Modifier.fillMaxSize().background(t.palette.background)) {
      NavHost(
        navController = nav,
        startDestination = startRoute,
        modifier = Modifier.fillMaxSize(),
        enterTransition = { fadeIn(tween(340, easing = com.vanta.studio.core.VantaMotion.EaseOut)) },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300, easing = com.vanta.studio.core.VantaMotion.EaseOut)) },
        popExitTransition = { fadeOut(tween(200)) },
      ) {
        composable(Routes.SPLASH) {
          SplashScreen(bars) {
            nav.navigate(Routes.HOME) {
              popUpTo(Routes.SPLASH) { inclusive = true }
            }
          }
        }

        composable(Routes.HOME) {
          HomeScreen(
            state = state,
            bars = bars,
            onOpen = { nav.navigate(Routes.detail(it)) },
            onToggleSave = { vm.toggleSaved(it) },
            onExplore = { goTab(Routes.EXPLORE) },
            onChapter = { nav.navigate(Routes.explore(chapter = it)) },
            onCollection = { goTab(Routes.COLLECTION) },
            onProfile = { goTab(Routes.PROFILE) },
            onSearch = { nav.navigate(Routes.SEARCH) },
            onShare = { d ->
              val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                  Intent.EXTRA_TEXT,
                  if (t.language == "ar") "${d.title.ar} — ${d.place.ar}. اكتُشفت في فانتا."
                  else "${d.title.en} — ${d.place.en}. Discovered in VANTA.",
                )
              }
              context.startActivity(Intent.createChooser(send, d.title.of(t.language)))
            },
          )
        }

        composable(
          route = "${Routes.EXPLORE}?chapter={chapter}&terrain={terrain}",
          arguments = listOf(
            navArgument("chapter") { type = NavType.StringType; nullable = true; defaultValue = null },
            navArgument("terrain") { type = NavType.StringType; nullable = true; defaultValue = null },
          ),
        ) { entry ->
          val chapterId = entry.arguments?.getString("chapter")
          val terrainArg = entry.arguments?.getString("terrain")
          LaunchedEffect(chapterId, terrainArg) {
            if (chapterId != null) {
              Atlas.chapters.firstOrNull { it.id == chapterId }?.let {
                ui.filters = Filters(terrains = it.terrains.toSet())
              }
            } else if (terrainArg != null) {
              runCatching { Terrain.valueOf(terrainArg) }.getOrNull()?.let {
                ui.filters = Filters(terrains = setOf(it))
              }
            }
          }
          ExploreScreen(
            state = state,
            ui = ui,
            bars = bars,
            onOpen = { nav.navigate(Routes.detail(it)) },
            onToggleSave = { vm.toggleSaved(it) },
            onSearch = { nav.navigate(Routes.SEARCH) },
          )
        }

        composable(Routes.COLLECTION) {
          CollectionScreen(
            state = state,
            bars = bars,
            onOpen = { nav.navigate(Routes.detail(it)) },
            onToggleSave = { vm.toggleSaved(it) },
            onRestore = { id, index -> vm.restoreSaved(id, index) },
            onToggleInCollection = { c, d -> vm.toggleInCollection(c, d) },
            onCreate = { nav.navigate(Routes.create()) },
            onEdit = { nav.navigate(Routes.create(it)) },
            onDelete = { vm.deleteCollection(it) },
            onExplore = { goTab(Routes.EXPLORE) },
          )
        }

        composable(Routes.PROFILE) {
          ProfileScreen(
            state = state,
            bars = bars,
            onTheme = { vm.setTheme(it) },
            onLanguage = onLanguageChange,
            onName = { vm.setName(it) },
            onNotifications = { vm.setNotifications(it) },
            onReset = { vm.resetAll() },
          )
        }

        composable(
          route = "${Routes.DETAIL}/{id}",
          arguments = listOf(navArgument("id") { type = NavType.StringType }),
          enterTransition = {
            fadeIn(tween(320, easing = com.vanta.studio.core.VantaMotion.EaseOut)) +
              slideInVertically(tween(420, easing = com.vanta.studio.core.VantaMotion.EaseOut)) { it / 14 }
          },
          exitTransition = { fadeOut(tween(180)) },
          popEnterTransition = { fadeIn(tween(240)) },
          popExitTransition = {
            fadeOut(tween(220)) + slideOutVertically(tween(300)) { it / 18 }
          },
        ) { entry ->
          val id = entry.arguments?.getString("id")
          val discovery = id?.let { Atlas.byId[it] }
          if (discovery != null) {
            LaunchedEffect(discovery.id) { vm.markSeen(discovery.id) }
            DetailScreen(
              discovery = discovery,
              state = state,
              bars = bars,
              onBack = { nav.popBackStack() },
              onToggleSaveId = { vm.toggleSaved(it) },
              onToggleInCollection = { c, d -> vm.toggleInCollection(c, d) },
              onCreateCollection = { nav.navigate(Routes.create()) },
              onOpen = { nav.navigate(Routes.detail(it)) },
              onViewPlate = { nav.navigate(Routes.viewer(discovery.id, it)) },
            )
          }
        }

        composable(Routes.SEARCH) {
          SearchScreen(
            state = state,
            ui = ui,
            bars = bars,
            onBack = { nav.popBackStack() },
            onOpen = { nav.navigate(Routes.detail(it)) },
            onToggleSave = { vm.toggleSaved(it) },
            onCommitSearch = { vm.addRecentSearch(it) },
            onClearRecent = { vm.clearRecentSearches() },
          )
        }

        composable(
          route = "${Routes.CREATE}?edit={edit}",
          arguments = listOf(navArgument("edit") { type = NavType.StringType; nullable = true; defaultValue = null }),
        ) { entry ->
          val editId = entry.arguments?.getString("edit")
          val existing = editId?.let { id -> state.collections.firstOrNull { it.id == id } }
          CreateScreen(
            existing = existing,
            bars = bars,
            isNameTaken = { name -> !vm.uniqueName(name, existing?.id) },
            onBack = { nav.popBackStack() },
            onSubmit = { name, note, accent, cover ->
              if (existing == null) vm.createCollection(name, note, accent, cover)
              else vm.updateCollection(existing.id, name, note, accent, cover)
            },
            onDelete = { vm.deleteCollection(it) },
          )
        }

        composable(
          route = "${Routes.VIEWER}/{id}?index={index}",
          arguments = listOf(
            navArgument("id") { type = NavType.StringType },
            navArgument("index") { type = NavType.IntType; defaultValue = 0 },
          ),
          enterTransition = { fadeIn(tween(300)) },
          exitTransition = { fadeOut(tween(200)) },
        ) { entry ->
          val id = entry.arguments?.getString("id")
          val index = entry.arguments?.getInt("index") ?: 0
          val discovery = id?.let { Atlas.byId[it] }
          if (discovery != null) {
            ViewerScreen(discovery, index, bars) { nav.popBackStack() }
          }
        }
      }

      SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(horizontal = 18.dp)
          .padding(bottom = if (showNav) bars.bottom + 88.dp else bars.bottom + 16.dp),
      ) { data ->
        Row(
          Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(t.palette.raised)
            .border(1.dp, t.palette.hairline, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(Modifier.width(2.dp).size(2.dp, 18.dp).clip(RoundedCornerShape(1.dp)).background(t.palette.accent))
          Spacer(Modifier.width(12.dp))
          Text(
            data.visuals.message,
            style = t.type.bodySm,
            color = t.palette.ink,
            modifier = Modifier.weight(1f),
          )
          data.visuals.actionLabel?.let { label ->
            Spacer(Modifier.width(10.dp))
            Text(
              label,
              style = t.type.label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
              color = t.palette.accent,
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { data.performAction() }
                .padding(horizontal = 6.dp, vertical = 6.dp),
            )
          }
        }
      }

      if (showNav) {
        VantaBottomBar(
          currentRoute = baseRoute,
          bars = bars,
          onSelect = goTab,
        )
      }
    }
  }
}
