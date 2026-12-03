package com.vanta.studio.data

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import com.vanta.studio.core.VantaTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

@Immutable
data class VantaCollection(
  val id: String,
  val name: String,
  val note: String,
  val accent: Long,
  val coverId: String,
  val itemIds: List<String>,
  val createdAt: Long,
)

@Immutable
data class NotificationPrefs(
  val weekly: Boolean = true,
  val drops: Boolean = true,
  val reminders: Boolean = false,
)

@Immutable
data class VantaState(
  val saved: List<String> = emptyList(),
  val collections: List<VantaCollection> = emptyList(),
  val theme: VantaTheme = VantaTheme.VOID,
  val language: String = "en",
  val notifications: NotificationPrefs = NotificationPrefs(),
  val displayName: String = "",
  val recentSearches: List<String> = emptyList(),
  val seen: Set<String> = emptySet(),
) {
  val savedCount: Int get() = saved.size
  val collectedCount: Int get() = (saved + collections.flatMap { it.itemIds }).toSet().size
}

/** Small, dependency-free store. Everything lives in one SharedPreferences file on the device. */
class VantaStore(context: Context) {

  private val prefs = context.getSharedPreferences("vanta.store", Context.MODE_PRIVATE)

  fun load(): VantaState {
    val systemArabic = Locale.getDefault().language == "ar"
    return VantaState(
      saved = prefs.getString(KEY_SAVED, null).toArray(),
      collections = prefs.getString(KEY_COLLECTIONS, null).toCollections(),
      theme = VantaTheme.of(prefs.getString(KEY_THEME, null)),
      language = prefs.getString(KEY_LANGUAGE, null) ?: if (systemArabic) "ar" else "en",
      notifications = NotificationPrefs(
        weekly = prefs.getBoolean(KEY_WEEKLY, true),
        drops = prefs.getBoolean(KEY_DROPS, true),
        reminders = prefs.getBoolean(KEY_REMINDERS, false),
      ),
      displayName = prefs.getString(KEY_NAME, "") ?: "",
      recentSearches = prefs.getString(KEY_RECENT, null).toArray(),
      seen = prefs.getString(KEY_SEEN, null).toArray().toSet(),
    )
  }

  fun save(state: VantaState) {
    prefs.edit()
      .putString(KEY_SAVED, JSONArray(state.saved).toString())
      .putString(KEY_COLLECTIONS, JSONArray().apply {
        state.collections.forEach { c ->
          put(JSONObject().apply {
            put("id", c.id)
            put("name", c.name)
            put("note", c.note)
            put("accent", c.accent)
            put("cover", c.coverId)
            put("items", JSONArray(c.itemIds))
            put("created", c.createdAt)
          })
        }
      }.toString())
      .putString(KEY_THEME, state.theme.key)
      .putString(KEY_LANGUAGE, state.language)
      .putBoolean(KEY_WEEKLY, state.notifications.weekly)
      .putBoolean(KEY_DROPS, state.notifications.drops)
      .putBoolean(KEY_REMINDERS, state.notifications.reminders)
      .putString(KEY_NAME, state.displayName)
      .putString(KEY_RECENT, JSONArray(state.recentSearches).toString())
      .putString(KEY_SEEN, JSONArray(state.seen.toList()).toString())
      .commit()
  }

  fun currentLanguage(): String? = prefs.getString(KEY_LANGUAGE, null)

  private fun String?.toArray(): List<String> {
    if (this.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(this)
      List(arr.length()) { i -> arr.optString(i) }.filter { it.isNotBlank() }
    }.getOrDefault(emptyList())
  }

  private fun String?.toCollections(): List<VantaCollection> {
    if (this.isNullOrBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(this)
      List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val items = o.optJSONArray("items") ?: JSONArray()
        VantaCollection(
          id = o.getString("id"),
          name = o.getString("name"),
          note = o.optString("note"),
          accent = o.optLong("accent", 0xFFE8A44C),
          coverId = o.optString("cover"),
          itemIds = List(items.length()) { k -> items.optString(k) },
          createdAt = o.optLong("created"),
        )
      }
    }.getOrDefault(emptyList())
  }

  private companion object {
    const val KEY_SAVED = "saved"
    const val KEY_COLLECTIONS = "collections"
    const val KEY_THEME = "theme"
    const val KEY_LANGUAGE = "language"
    const val KEY_WEEKLY = "weekly"
    const val KEY_DROPS = "drops"
    const val KEY_REMINDERS = "reminders"
    const val KEY_NAME = "name"
    const val KEY_RECENT = "recent"
    const val KEY_SEEN = "seen"
  }
}

class VantaViewModel(app: Application) : AndroidViewModel(app) {

  private val store = VantaStore(app)
  private val _state = MutableStateFlow(store.load())
  val state: StateFlow<VantaState> = _state.asStateFlow()

  private fun update(block: (VantaState) -> VantaState) {
    _state.update(block)
    store.save(_state.value)
  }

  fun isSaved(id: String): Boolean = _state.value.saved.contains(id)

  fun toggleSaved(id: String) {
    update { s ->
      if (s.saved.contains(id)) s.copy(saved = s.saved - id)
      else s.copy(saved = listOf(id) + s.saved)
    }
  }

  fun restoreSaved(id: String, atIndex: Int) {
    update { s ->
      if (s.saved.contains(id)) s
      else {
        val list = s.saved.toMutableList()
        list.add(atIndex.coerceIn(0, list.size), id)
        s.copy(saved = list)
      }
    }
  }

  fun markSeen(id: String) {
    if (_state.value.seen.contains(id)) return
    update { it.copy(seen = it.seen + id) }
  }

  fun createCollection(name: String, note: String, accent: Long, coverId: String): VantaCollection {
    val collection = VantaCollection(
      id = "col-" + System.currentTimeMillis().toString(36),
      name = name.trim(),
      note = note.trim(),
      accent = accent,
      coverId = coverId,
      itemIds = emptyList(),
      createdAt = System.currentTimeMillis(),
    )
    update { it.copy(collections = it.collections + collection) }
    return collection
  }

  fun updateCollection(id: String, name: String, note: String, accent: Long, coverId: String) {
    update { s ->
      s.copy(collections = s.collections.map {
        if (it.id == id) it.copy(name = name.trim(), note = note.trim(), accent = accent, coverId = coverId) else it
      })
    }
  }

  fun deleteCollection(id: String) {
    update { s -> s.copy(collections = s.collections.filterNot { it.id == id }) }
  }

  fun toggleInCollection(collectionId: String, discoveryId: String) {
    update { s ->
      s.copy(collections = s.collections.map { c ->
        if (c.id != collectionId) c
        else if (c.itemIds.contains(discoveryId)) c.copy(itemIds = c.itemIds - discoveryId)
        else c.copy(itemIds = c.itemIds + discoveryId)
      })
    }
  }

  fun setTheme(theme: VantaTheme) = update { it.copy(theme = theme) }

  fun setLanguage(language: String) = update { it.copy(language = language) }

  fun setName(name: String) = update { it.copy(displayName = name.trim()) }

  fun setNotifications(prefs: NotificationPrefs) = update { it.copy(notifications = prefs) }

  fun addRecentSearch(query: String) {
    val q = query.trim()
    if (q.length < 2) return
    update { s ->
      s.copy(recentSearches = (listOf(q) + s.recentSearches.filterNot { it.equals(q, ignoreCase = true) }).take(6))
    }
  }

  fun clearRecentSearches() = update { it.copy(recentSearches = emptyList()) }

  fun resetAll() {
    update { VantaState(theme = it.theme, language = it.language) }
  }

  fun uniqueName(name: String, ignoreId: String? = null): Boolean {
    val n = name.trim()
    return _state.value.collections.none { it.id != ignoreId && it.name.equals(n, ignoreCase = true) }
  }

  fun currentLanguage(): String = _state.value.language
}
