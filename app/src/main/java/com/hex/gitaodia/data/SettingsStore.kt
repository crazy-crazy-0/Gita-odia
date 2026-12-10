package com.hex.gitaodia.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore("gita_odia_settings")

/** Everything the reader can change. Persisted, so the choice survives restarts. */
data class Settings(
    val fontScale: Float = 1f,
    val darkTheme: Boolean = false,
    val lastChapter: Int = 1,
    val lastVerse: Int = 1
)

class SettingsStore(private val context: Context) {

    private object Keys {
        val fontScale = floatPreferencesKey("font_scale")
        val darkTheme = booleanPreferencesKey("dark_theme")
        val lastChapter = intPreferencesKey("last_chapter")
        val lastVerse = intPreferencesKey("last_verse")
    }

    val settings: Flow<Settings> = context.settingsDataStore.data.map { prefs ->
        Settings(
            fontScale = prefs[Keys.fontScale] ?: 1f,
            darkTheme = prefs[Keys.darkTheme] ?: false,
            lastChapter = prefs[Keys.lastChapter] ?: 1,
            lastVerse = prefs[Keys.lastVerse] ?: 1
        )
    }

    suspend fun setFontScale(scale: Float) = context.settingsDataStore.edit {
        it[Keys.fontScale] = scale.coerceIn(0.8f, 1.8f)
    }

    suspend fun setDarkTheme(enabled: Boolean) = context.settingsDataStore.edit {
        it[Keys.darkTheme] = enabled
    }

    suspend fun setLastRead(chapter: Int, verse: Int) = context.settingsDataStore.edit {
        it[Keys.lastChapter] = chapter
        it[Keys.lastVerse] = verse
    }
}
