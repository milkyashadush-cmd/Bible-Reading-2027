package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bible_reading_prefs")

data class AppPreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val languageMode: LanguageMode = LanguageMode.BILINGUAL,
  val textScale: Float = 1.0f,
)

class PreferencesManager(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE_MODE = stringPreferencesKey("language_mode")
    val TEXT_SCALE = floatPreferencesKey("text_scale")
  }

  val preferencesFlow: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
    val theme = runCatching {
      ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
    }.getOrDefault(ThemeMode.SYSTEM)
    val lang = runCatching {
      LanguageMode.valueOf(prefs[Keys.LANGUAGE_MODE] ?: LanguageMode.BILINGUAL.name)
    }.getOrDefault(LanguageMode.BILINGUAL)
    val scale = (prefs[Keys.TEXT_SCALE] ?: 1.0f).coerceIn(0.88f, 1.45f)
    AppPreferences(themeMode = theme, languageMode = lang, textScale = scale)
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
  }

  suspend fun setLanguageMode(mode: LanguageMode) {
    context.dataStore.edit { it[Keys.LANGUAGE_MODE] = mode.name }
  }

  suspend fun setTextScale(scale: Float) {
    context.dataStore.edit { it[Keys.TEXT_SCALE] = scale.coerceIn(0.88f, 1.45f) }
  }
}
