
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import android.content.Context
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.LocationEntity
import com.google.firebase.auth.FirebaseAuth

data class LocationSaveResult(
    val location: LocationEntity,
    val savedLocally: Boolean,
    val uploadedToCloud: Boolean
)

class LocationStorageRepository(context: Context) {
    private val locationDao = ShareHubDatabase.getDatabase(context).locationDao()
    private val firestoreRepository = FirestoreLocationRepository()
    private val auth = FirebaseAuth.getInstance()
    suspend fun saveLocation(
        locationData: LocationData
    ): LocationSaveResult {
        val location = LocationEntity(
            latitude = locationData.latitude,
            longitude = locationData.longitude,
            address = locationData.address,
            firebaseUid = auth.currentUser?.uid
        )
        // Save location into Room first
        locationDao.insertLocation(location)
        // Upload the same location into Firestore
        val uploaded = firestoreRepository.uploadLocation(location)
        return LocationSaveResult(
            location = location,
            savedLocally = true,
            uploadedToCloud = uploaded
        )
    }
}
