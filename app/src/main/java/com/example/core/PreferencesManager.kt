package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.AppLanguage
import com.example.data.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "studio_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CODE_FONT_SIZE = intPreferencesKey("code_font_size")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    val themeMode: Flow<ThemeMode> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        enumValues<ThemeMode>().firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val codeFontSize: Flow<Int> = context.studioDataStore.data.map { prefs ->
        (prefs[Keys.CODE_FONT_SIZE] ?: 13).coerceIn(11, 18)
    }

    val appLanguage: Flow<AppLanguage> = context.studioDataStore.data.map { prefs ->
        val raw = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.BN.name
        enumValues<AppLanguage>().firstOrNull { it.name == raw } ?: AppLanguage.BN
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun setCodeFontSize(sizeSp: Int) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.CODE_FONT_SIZE] = sizeSp.coerceIn(11, 18)
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.name
        }
    }
}
