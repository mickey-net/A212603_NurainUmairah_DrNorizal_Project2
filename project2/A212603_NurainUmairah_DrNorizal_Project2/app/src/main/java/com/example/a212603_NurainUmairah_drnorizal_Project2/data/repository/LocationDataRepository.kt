
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import android.content.Context
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.remote.NominatimClient

data class LocationData(
    val latitude: Double,
    val longitude: Double,
    val address: String
)

data class PickupLocationResult(
    val latitude: Double,
    val longitude: Double,
    val address: String
)

class LocationDataRepository(
    context: Context
) {
    private val gpsRepository = LocationRepository(context)
    suspend fun getLocationData(): LocationData? {
        return try {
            val coordinates = gpsRepository.getCurrentLocation()
                ?: return null
            val response = NominatimClient.api.reverseGeocode(
                latitude = coordinates.first,
                longitude = coordinates.second,
                userAgent = "ShareHubAndroidApp/1.0"
            )
            LocationData(
                latitude = coordinates.first,
                longitude = coordinates.second,
                address = response.display_name
                    ?: "Address unavailable"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun searchPickupLocation(
        address: String
    ): List<PickupLocationResult> {
        return try {
            val results = NominatimClient.api.searchLocation(
                query = address,
                userAgent = "ShareHubAndroidApp/1.0"
            )
            results.mapNotNull { result ->
                val latitude = result.lat?.toDoubleOrNull()
                val longitude = result.lon?.toDoubleOrNull()
                if (latitude != null && longitude != null) {
                    PickupLocationResult(
                        latitude = latitude,
                        longitude = longitude,
                        address = result.display_name ?: address
                    )
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}
