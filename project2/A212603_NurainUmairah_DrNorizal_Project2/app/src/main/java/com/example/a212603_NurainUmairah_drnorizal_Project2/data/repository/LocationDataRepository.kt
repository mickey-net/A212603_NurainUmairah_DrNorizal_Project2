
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
    private val gpsRepository = LocationRepository(context) //pass task to location repo
    suspend fun getLocationData(): LocationData? { // reverse
        return try {
            val coordinates = gpsRepository.getCurrentLocation() //dapatkan location
                ?: return null
            val response = NominatimClient.api.reverseGeocode( // send coordinate to nominatim
                latitude = coordinates.first,
                longitude = coordinates.second,
                userAgent = "ShareHubAndroidApp/1.0"
            ) //nominatim find location based on coordinate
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
    ): List<PickupLocationResult> { //forward
        return try {
            val results = NominatimClient.api.searchLocation( //user input address
                query = address,
                userAgent = "ShareHubAndroidApp/1.0"
            )
            results.mapNotNull { result -> // api return location data
                val latitude = result.lat?.toDoubleOrNull()
                val longitude = result.lon?.toDoubleOrNull()
                if (latitude != null && longitude != null) {
                    PickupLocationResult( //save location data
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
