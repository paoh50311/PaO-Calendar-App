package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pao_calendar_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("display_language")
        val NUMERAL_STYLE = stringPreferencesKey("numeral_style")
        val SHOW_ALMANAC = booleanPreferencesKey("show_almanac_details")
        val THEME = stringPreferencesKey("theme_preference")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val language = prefs[Keys.LANGUAGE]?.let { name ->
            DisplayLanguage.entries.find { it.name == name }
        } ?: DisplayLanguage.PAO_BILINGUAL

        val numeralStyle = prefs[Keys.NUMERAL_STYLE]?.let { name ->
            NumeralStyle.entries.find { it.name == name }
        } ?: NumeralStyle.PAO_MYANMAR

        val showAlmanac = prefs[Keys.SHOW_ALMANAC] ?: true

        val theme = prefs[Keys.THEME]?.let { name ->
            ThemePreference.entries.find { it.name == name }
        } ?: ThemePreference.SYSTEM

        UserPreferences(
            language = language,
            numeralStyle = numeralStyle,
            showAlmanacDetails = showAlmanac,
            themePreference = theme
        )
    }

    suspend fun setLanguage(language: DisplayLanguage) {
        context.dataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun setNumeralStyle(style: NumeralStyle) {
        context.dataStore.edit { it[Keys.NUMERAL_STYLE] = style.name }
    }

    suspend fun setShowAlmanac(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_ALMANAC] = show }
    }

    suspend fun setThemePreference(theme: ThemePreference) {
        context.dataStore.edit { it[Keys.THEME] = theme.name }
    }
}
