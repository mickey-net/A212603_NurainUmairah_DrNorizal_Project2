
package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.location

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.LocationDataRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.LocationStorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LocationUiState(
    val location: String = "Kajang, Selangor",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val isLoading: Boolean = false,
    val message: String? = null
)

class LocationViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val locationDataRepository = LocationDataRepository(application)
    private val locationStorageRepository = LocationStorageRepository(application)
    private val _uiState = MutableStateFlow(LocationUiState())
    val uiState: StateFlow<LocationUiState> = _uiState.asStateFlow()

    fun getCurrentLocation() {

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                message = null
            )

            try {
                // Step 1: Get GPS coordinates and readable address
                val locationData =
                    locationDataRepository.getLocationData()

                if (locationData == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = "Unable to retrieve your location. Please try again."
                    )
                    return@launch
                }
                // Step 2: Save location into Room and Firestore
                val result = locationStorageRepository.saveLocation(locationData)
                // Step 3: Update Home UI
                _uiState.value = _uiState.value.copy(
                    location = result.location.address,
                    latitude = locationData.latitude,
                    longitude = locationData.longitude,
                    isLoading = false,
                    message = if (result.uploadedToCloud) {
                        "Location saved locally and uploaded to Firebase."
                    } else {
                        "Location saved locally. Firebase upload was unsuccessful."
                    }
                )
            } catch (e: Exception) {

                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    message = "Something went wrong: ${e.message}"
                )
            }
        }
    }

    fun setMessage(message: String) {
        _uiState.value = _uiState.value.copy(message = message)
    }
}
