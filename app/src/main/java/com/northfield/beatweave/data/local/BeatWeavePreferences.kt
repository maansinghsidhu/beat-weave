package com.northfield.beatweave.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.beatWeaveDataStore: DataStore<Preferences> by preferencesDataStore(name = "beatweave_prefs")

enum class ThemeModePreference {
    SYSTEM,
    LIGHT,
    DARK,
}

data class BeatWeaveSettings(
    val activeNovelId: String? = null,
    val useDynamicColor: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val proPreviewEnabled: Boolean = false,
    val cloudSyncEnabled: Boolean = false,
)

class BeatWeavePreferences(private val context: Context) {

    private object Keys {
        val ACTIVE_NOVEL_ID = stringPreferencesKey("active_novel_id")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PRO_PREVIEW_ENABLED = booleanPreferencesKey("pro_preview_enabled")
        val CLOUD_SYNC_ENABLED = booleanPreferencesKey("cloud_sync_enabled")
    }

    val settingsFlow: Flow<BeatWeaveSettings> = context.beatWeaveDataStore.data.map { prefs ->
        BeatWeaveSettings(
            activeNovelId = prefs[Keys.ACTIVE_NOVEL_ID],
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
            themeMode = prefs[Keys.THEME_MODE]?.let { raw ->
                runCatching { ThemeModePreference.valueOf(raw) }.getOrDefault(ThemeModePreference.SYSTEM)
            } ?: ThemeModePreference.SYSTEM,
            proPreviewEnabled = prefs[Keys.PRO_PREVIEW_ENABLED] ?: false,
            cloudSyncEnabled = prefs[Keys.CLOUD_SYNC_ENABLED] ?: false,
        )
    }

    suspend fun getSnapshot(): BeatWeaveSettings = withContext(Dispatchers.IO) {
        settingsFlow.first()
    }

    suspend fun setActiveNovelId(novelId: String) {
        withContext(Dispatchers.IO) {
            context.beatWeaveDataStore.edit { it[Keys.ACTIVE_NOVEL_ID] = novelId }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.beatWeaveDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        withContext(Dispatchers.IO) {
            context.beatWeaveDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.beatWeaveDataStore.edit { it[Keys.PRO_PREVIEW_ENABLED] = enabled }
        }
    }

    suspend fun setCloudSyncEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.beatWeaveDataStore.edit { it[Keys.CLOUD_SYNC_ENABLED] = enabled }
        }
    }
}
