package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.shia.CityLocation
import com.example.domain.shia.ShiaPrayerCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.toolkitDataStore by preferencesDataStore(name = "alsadiq_toolkit_prefs")

data class ToolkitLocalState(
    val city: CityLocation = ShiaPrayerCalculator.internationalCities.first(),
    val tasbeehCount: Int = 0,
    val tasbeehTotalLifetime: Int = 0,
    val tasbeehPresetId: String = "tasbeeh_zahra",
    val quranFontSizeSp: Float = 26f,
    val lastSurahNumber: Int = 1,
    val favoriteIds: Set<String> = emptySet()
)

class ToolkitPreferences(context: Context) {
    private val dataStore = context.applicationContext.toolkitDataStore

    private object Keys {
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_COUNTRY = stringPreferencesKey("city_country")
        val CITY_LAT = doublePreferencesKey("city_lat")
        val CITY_LON = doublePreferencesKey("city_lon")
        val CITY_TZ = stringPreferencesKey("city_tz")
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val TASBEEH_LIFETIME = intPreferencesKey("tasbeeh_lifetime")
        val TASBEEH_PRESET = stringPreferencesKey("tasbeeh_preset")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val FAVORITES = stringSetPreferencesKey("favorite_ids")
    }

    val stateFlow: Flow<ToolkitLocalState> = dataStore.data.map { prefs ->
        val defaultCity = ShiaPrayerCalculator.internationalCities.first()
        val cityName = prefs[Keys.CITY_NAME] ?: defaultCity.name
        val city = CityLocation(
            name = cityName,
            country = prefs[Keys.CITY_COUNTRY] ?: defaultCity.country,
            latitude = prefs[Keys.CITY_LAT] ?: defaultCity.latitude,
            longitude = prefs[Keys.CITY_LON] ?: defaultCity.longitude,
            timeZoneId = prefs[Keys.CITY_TZ] ?: defaultCity.timeZoneId
        )
        ToolkitLocalState(
            city = city,
            tasbeehCount = prefs[Keys.TASBEEH_COUNT] ?: 0,
            tasbeehTotalLifetime = prefs[Keys.TASBEEH_LIFETIME] ?: 0,
            tasbeehPresetId = prefs[Keys.TASBEEH_PRESET] ?: "tasbeeh_zahra",
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 26f,
            lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
            favoriteIds = prefs[Keys.FAVORITES] ?: emptySet()
        )
    }

    suspend fun saveCity(city: CityLocation) {
        dataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = city.name
            prefs[Keys.CITY_COUNTRY] = city.country
            prefs[Keys.CITY_LAT] = city.latitude
            prefs[Keys.CITY_LON] = city.longitude
            prefs[Keys.CITY_TZ] = city.timeZoneId
        }
    }

    suspend fun incrementTasbeeh(targetMax: Int) {
        dataStore.edit { prefs ->
            val current = prefs[Keys.TASBEEH_COUNT] ?: 0
            val next = if (current + 1 > targetMax) 1 else current + 1
            prefs[Keys.TASBEEH_COUNT] = next
            prefs[Keys.TASBEEH_LIFETIME] = (prefs[Keys.TASBEEH_LIFETIME] ?: 0) + 1
        }
    }

    suspend fun resetTasbeeh() {
        dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_COUNT] = 0
        }
    }

    suspend fun setTasbeehPreset(presetId: String) {
        dataStore.edit { prefs ->
            prefs[Keys.TASBEEH_PRESET] = presetId
            prefs[Keys.TASBEEH_COUNT] = 0
        }
    }

    suspend fun setQuranFontSize(sizeSp: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.QURAN_FONT_SIZE] = sizeSp.coerceIn(18f, 40f)
        }
    }

    suspend fun setLastSurah(surahNumber: Int) {
        dataStore.edit { prefs ->
            prefs[Keys.LAST_SURAH] = surahNumber
        }
    }

    suspend fun toggleFavorite(itemId: String) {
        dataStore.edit { prefs ->
            val existing = prefs[Keys.FAVORITES] ?: emptySet()
            prefs[Keys.FAVORITES] = if (itemId in existing) existing - itemId else existing + itemId
        }
    }
}
