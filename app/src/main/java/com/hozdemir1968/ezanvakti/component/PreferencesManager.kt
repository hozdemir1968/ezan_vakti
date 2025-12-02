package com.hozdemir1968.ezanvakti.component

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.hozdemir1968.ezanvakti.data.model.ThemeSettings
import com.hozdemir1968.ezanvakti.data.model.TownInfo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "prayer_app_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        private val SELECTED_TOWN_ID = intPreferencesKey("selected_town_id")
        private val SELECTED_TOWN_CODE = stringPreferencesKey("selected_town_code")
        private val SELECTED_TOWN_NAME = stringPreferencesKey("selected_town_name")
        private val SELECTED_CITY_ID = intPreferencesKey("selected_city_id")
        private val SELECTED_CITY_NAME = stringPreferencesKey("selected_city_name")
        private val SELECTED_COUNTRY_NAME = stringPreferencesKey("selected_country_name")
        private val DARK_MODE = booleanPreferencesKey("dark_mode")
        private val USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
    }

    suspend fun saveSelectedTown(townId: Int, townCode: String, townName: String, cityId: Int, cityName: String, countryName: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_TOWN_ID] = townId
            preferences[SELECTED_TOWN_CODE] = townCode
            preferences[SELECTED_TOWN_NAME] = townName
            preferences[SELECTED_CITY_ID] = cityId
            preferences[SELECTED_CITY_NAME] = cityName
            preferences[SELECTED_COUNTRY_NAME] = countryName
        }
    }

    val selectedTownId: Flow<Int?> = context.dataStore.data
        .map { preferences ->
            preferences[SELECTED_TOWN_ID]
        }

    val selectedTownInfo: Flow<TownInfo?> = context.dataStore.data
        .map { preferences ->
            val townId = preferences[SELECTED_TOWN_ID]
            val townCode = preferences[SELECTED_TOWN_CODE]
            val townName = preferences[SELECTED_TOWN_NAME]
            val cityId = preferences[SELECTED_CITY_ID]
            val cityName = preferences[SELECTED_CITY_NAME]
            val countryName = preferences[SELECTED_COUNTRY_NAME]

            if (townId != null && townCode != null && townName != null && cityId != null && cityName != null && countryName != null) {
                TownInfo(townId, townCode,townName, cityId,cityName, countryName)
            } else {
                null
            }
        }

    suspend fun clearSelectedTown() {
        context.dataStore.edit { preferences ->
            preferences.remove(SELECTED_TOWN_ID)
            preferences.remove(SELECTED_TOWN_CODE)
            preferences.remove(SELECTED_TOWN_NAME)
            preferences.remove(SELECTED_CITY_ID)
            preferences.remove(SELECTED_CITY_NAME)
            preferences.remove(SELECTED_COUNTRY_NAME)
        }
    }

    // Dark Mode kaydetme
    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE] = enabled
        }
    }

    // System theme kullanımını kaydet
    suspend fun setUseSystemTheme(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[USE_SYSTEM_THEME] = enabled
        }
    }

    // Zaten mevcut, sadece kullanım için
    suspend fun toggleDarkMode() {
        context.dataStore.edit { preferences ->
            val current = preferences[DARK_MODE] ?: false
            preferences[DARK_MODE] = !current
        }
    }

    suspend fun toggleSystemTheme() {
        context.dataStore.edit { preferences ->
            val current = preferences[USE_SYSTEM_THEME] ?: true
            preferences[USE_SYSTEM_THEME] = !current
        }
    }

    // Dark Mode durumunu okuma
    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[DARK_MODE] ?: false
        }

    // System theme kullanımını okuma
    val useSystemTheme: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[USE_SYSTEM_THEME] ?: true // Varsayılan: system theme kullan
        }

    // Tema ayarlarını komple al
    val themeSettings: Flow<ThemeSettings> = context.dataStore.data
        .map { preferences ->
            ThemeSettings(
                darkMode = preferences[DARK_MODE] ?: false,
                useSystemTheme = preferences[USE_SYSTEM_THEME] ?: true
            )
        }
}
