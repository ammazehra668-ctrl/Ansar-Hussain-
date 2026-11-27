package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ToolkitLocalState
import com.example.data.local.ToolkitPreferences
import com.example.domain.shia.CityLocation
import com.example.domain.shia.DailyPrayerSchedule
import com.example.domain.shia.DuasZiyaratData
import com.example.domain.shia.QiblaMath
import com.example.domain.shia.ShiaPrayerCalculator
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.TimeZone

data class ToolkitUiState(
    val localState: ToolkitLocalState = ToolkitLocalState(),
    val prayerSchedule: DailyPrayerSchedule = ShiaPrayerCalculator.calculateSchedule(
        ShiaPrayerCalculator.internationalCities.first()
    ),
    val qiblaBearingDegrees: Float = QiblaMath.calculateQiblaBearing(
        ShiaPrayerCalculator.internationalCities.first().latitude,
        ShiaPrayerCalculator.internationalCities.first().longitude
    ),
    val statusMessage: String? = null
)

class ToolkitViewModel(
    private val preferences: ToolkitPreferences
) : ViewModel() {

    private val statusMessageFlow = MutableStateFlow<String?>(null)

    private val minuteTicker = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }

    val uiState: StateFlow<ToolkitUiState> = combine(
        preferences.stateFlow,
        minuteTicker,
        statusMessageFlow
    ) { local, nowMillis, message ->
        val schedule = ShiaPrayerCalculator.calculateSchedule(local.city, nowMillis)
        val bearing = QiblaMath.calculateQiblaBearing(local.city.latitude, local.city.longitude)
        ToolkitUiState(
            localState = local,
            prayerSchedule = schedule,
            qiblaBearingDegrees = bearing,
            statusMessage = message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = ToolkitUiState()
    )

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            preferences.saveCity(city)
            statusMessageFlow.value = "Prayer & Qibla updated for ${city.name}, ${city.country}"
        }
    }

    @SuppressLint("MissingPermission")
    fun detectDeviceLocation(context: Context) {
        viewModelScope.launch {
            try {
                val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
                val location = client.lastLocation.await()
                if (location != null) {
                    val tzId = TimeZone.getDefault().id
                    val customCity = CityLocation(
                        name = "My Location",
                        country = tzId.substringAfter("/", tzId).replace("_", " "),
                        latitude = location.latitude,
                        longitude = location.longitude,
                        timeZoneId = tzId
                    )
                    preferences.saveCity(customCity)
                    statusMessageFlow.value = "Updated to your GPS coordinates"
                } else {
                    statusMessageFlow.value = "GPS location unavailable right now — pick a city below."
                }
            } catch (e: Exception) {
                statusMessageFlow.value = "Unable to read location: ${e.localizedMessage ?: "error"}"
            }
        }
    }

    fun incrementTasbeeh() {
        viewModelScope.launch {
            val presetId = uiState.value.localState.tasbeehPresetId
            val preset = DuasZiyaratData.tasbeehPresets.firstOrNull { it.id == presetId }
                ?: DuasZiyaratData.tasbeehPresets.first()
            preferences.incrementTasbeeh(preset.targetCount)
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch { preferences.resetTasbeeh() }
    }

    fun selectTasbeehPreset(presetId: String) {
        viewModelScope.launch { preferences.setTasbeehPreset(presetId) }
    }

    fun setQuranFontSize(sizeSp: Float) {
        viewModelScope.launch { preferences.setQuranFontSize(sizeSp) }
    }

    fun setLastSurah(surahNumber: Int) {
        viewModelScope.launch { preferences.setLastSurah(surahNumber) }
    }

    fun toggleFavorite(itemId: String) {
        viewModelScope.launch { preferences.toggleFavorite(itemId) }
    }

    fun clearStatusMessage() {
        statusMessageFlow.value = null
    }
}
