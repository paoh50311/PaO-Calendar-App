package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CalendarNote
import com.example.model.DisplayLanguage
import com.example.model.NumeralStyle
import com.example.model.ThemeBackgroundPreset
import com.example.model.ThemePreference
import com.example.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pao_calendar_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("display_language")
        val NUMERAL_STYLE = stringPreferencesKey("numeral_style")
        val SHOW_ALMANAC = booleanPreferencesKey("show_almanac_details")
        val THEME = stringPreferencesKey("theme_preference")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val THEME_BG = stringPreferencesKey("theme_background")
        val CUSTOM_BG_PATH = stringPreferencesKey("custom_bg_path")
        val SABBATH_REMINDER = booleanPreferencesKey("sabbath_reminder")
        val HOLIDAY_REMINDER = booleanPreferencesKey("holiday_reminder")
        val NOTES_JSON = stringPreferencesKey("calendar_notes_json")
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

        val fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f)

        val themeBg = prefs[Keys.THEME_BG]?.let { name ->
            ThemeBackgroundPreset.entries.find { it.name == name }
        } ?: ThemeBackgroundPreset.DEFAULT

        UserPreferences(
            language = language,
            numeralStyle = numeralStyle,
            showAlmanacDetails = showAlmanac,
            themePreference = theme,
            fontScale = fontScale,
            themeBackground = themeBg,
            customBackgroundPath = prefs[Keys.CUSTOM_BG_PATH].orEmpty(),
            sabbathReminderEnabled = prefs[Keys.SABBATH_REMINDER] ?: false,
            holidayReminderEnabled = prefs[Keys.HOLIDAY_REMINDER] ?: false
        )
    }

    val notesFlow: Flow<List<CalendarNote>> = context.dataStore.data.map { prefs ->
        parseNotes(prefs[Keys.NOTES_JSON].orEmpty())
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

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setThemeBackground(preset: ThemeBackgroundPreset, customPath: String? = null) {
        context.dataStore.edit {
            it[Keys.THEME_BG] = preset.name
            if (customPath != null) {
                it[Keys.CUSTOM_BG_PATH] = customPath
            }
        }
    }

    suspend fun setSabbathReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SABBATH_REMINDER] = enabled }
    }

    suspend fun setHolidayReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HOLIDAY_REMINDER] = enabled }
    }

    suspend fun addNote(note: CalendarNote) {
        context.dataStore.edit { prefs ->
            val current = parseNotes(prefs[Keys.NOTES_JSON].orEmpty()).toMutableList()
            current.add(0, note)
            prefs[Keys.NOTES_JSON] = encodeNotes(current)
        }
    }

    suspend fun deleteNote(noteId: String) {
        context.dataStore.edit { prefs ->
            val updated = parseNotes(prefs[Keys.NOTES_JSON].orEmpty()).filterNot { it.id == noteId }
            prefs[Keys.NOTES_JSON] = encodeNotes(updated)
        }
    }

    private fun parseNotes(raw: String): List<CalendarNote> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        CalendarNote(
                            id = obj.optString("id"),
                            dateIso = obj.optString("dateIso"),
                            title = obj.optString("title"),
                            content = obj.optString("content")
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeNotes(notes: List<CalendarNote>): String {
        val array = JSONArray()
        notes.forEach { note ->
            array.put(
                JSONObject().apply {
                    put("id", note.id)
                    put("dateIso", note.dateIso)
                    put("title", note.title)
                    put("content", note.content)
                }
            )
        }
        return array.toString()
    }
}
