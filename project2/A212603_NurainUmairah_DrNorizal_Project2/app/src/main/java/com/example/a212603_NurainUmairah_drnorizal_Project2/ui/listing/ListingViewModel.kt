package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.listing

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.ItemType
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.ListingRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.OfflineListingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.CloudSnapshot
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.FirestoreListingRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.PickupLocationResult
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.LocationDataRepository

class ListingViewModel(application: Application) : AndroidViewModel(application) {

    private val database = ShareHubDatabase.getDatabase(application)
    private val repository: ListingRepository = OfflineListingRepository(
        database.listingDao()
    )
    private val userDao = database.userDao()
    private val firestoreRepository = FirestoreListingRepository()
    private val locationDataRepository = LocationDataRepository(application)
    private val _draft = MutableStateFlow(Listing())
    private val _pickupSearchResults = MutableStateFlow<List<PickupLocationResult>>(emptyList())
    val pickupSearchResults: StateFlow<List<PickupLocationResult>> = _pickupSearchResults.asStateFlow()
    private val _isSearchingPickupLocation = MutableStateFlow(false)
    val isSearchingPickupLocation: StateFlow<Boolean> = _isSearchingPickupLocation.asStateFlow()
    val draft: StateFlow<Listing> = _draft.asStateFlow()
    // UI reads from Room only
    val posted: StateFlow<List<Listing>> = repository.getAllListingsStream()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Firestore -> Room
    init {
        viewModelScope.launch {
            firestoreRepository.observeListings()
                .retryWhen { cause, _ ->
                    // e.g. not signed in yet: wait, then listen again
                    Log.e("FirestoreSync", "Listener failed, retrying", cause)
                    delay(5_000)
                    true
                }
                .collect { cloud ->
                    try {
                        syncToRoom(cloud)
                    } catch (e: Exception) {
                        Log.e("FirestoreSync", "Failed to sync to Room", e)
                    }
                }
        }
    }

    private suspend fun syncToRoom(cloud: CloudSnapshot) {
        // Insert or update, oldest first
        for (listing in cloud.listings.asReversed()) {
            val cloudId = listing.cloudId ?: continue
            val existing = repository.getListingByCloudId(cloudId)
            val localOwner = listing.ownerUid?.let { userDao.getUserByFirebaseUid(it) }
            val synced = listing.copy(
                id = existing?.id ?: 0,
                ownerId = localOwner?.id ?: existing?.ownerId ?: 0
            )
            if (existing == null) repository.insertListing(synced)
            else repository.updateListing(synced)
        }

        // Remove listings that no longer exist in Firestore
        if (cloud.fromServer) {
            val cloudIds = cloud.listings.mapNotNull { it.cloudId }.toSet()
            repository.getAllListingsStream().first()
                .filter { it.ownerUid != null && it.cloudId !in cloudIds }
                .forEach { repository.deleteListing(it) }
        }
    }

    fun startPost(category: PostCategory) {
        val type = if (
            category == PostCategory.Sell ||
            category == PostCategory.Lend ||
            category == PostCategory.Wanted
        ) {
            ItemType.NonFood
        } else {
            null
        }

        _draft.value = Listing(category = category, itemType = type)
    }

    fun setItemType(type: ItemType) = _draft.update { it.copy(itemType = type) }
    fun setTitle(value: String) = _draft.update { it.copy(title = value) }
    fun setDescription(value: String) = _draft.update { it.copy(description = value) }
    fun setLocation(value: String) = _draft.update { it.copy(location = value) }
    fun setPrice(value: Float) = _draft.update { it.copy(price = value) }
    fun setPickupTime(value: String) = _draft.update { it.copy(pickupTime = value) }
    fun setPickupLocation(result: PickupLocationResult) {
        _draft.update {
            it.copy(
                pickupAddress = result.address,
                pickupLatitude = result.latitude,
                pickupLongitude = result.longitude
            )
        }
    }
    fun searchPickupLocation(address: String) {
        if (address.isBlank()) return

        viewModelScope.launch {
            _isSearchingPickupLocation.value = true
            try {
                _pickupSearchResults.value =
                    locationDataRepository.searchPickupLocation(address.trim())
            } finally {
                _isSearchingPickupLocation.value = false
            }
        }
    }

    fun clearPickupSearchResults() {
        _pickupSearchResults.value = emptyList()
    }

    /** Saves the draft into the Room database (id is generated by Room). */
    fun submit(
        currentUserId: Int,
        onSuccess: (Listing) -> Unit
    ) {
        viewModelScope.launch {
            val listing = _draft.value.copy(
                ownerId = currentUserId,
                cloudId = UUID.randomUUID().toString()
            )

            try {
                // Step 1: Save listing in Room
                repository.insertListing(listing)

                // Step 2: Upload listing to Firestore
                firestoreRepository.uploadListing(listing)

                Log.d("ListingUpload", "Listing submitted successfully")

                // Step 3: Notify ShareHubApp after successful submission
                onSuccess(listing)

            } catch (e: Exception) {
                Log.e("ListingUpload", "Failed to submit listing", e)
            }
        }
    }
    fun deletePost(cloudId: String, onSuccess: (Listing) -> Unit) {
        viewModelScope.launch {
            val listing = posted.value.firstOrNull { it.cloudId == cloudId }
                ?: return@launch
            try {
                firestoreRepository.deleteListingFromFirestore(cloudId)

                repository.getListingByCloudId(cloudId)?.let { repository.deleteListing(it) }

                onSuccess(listing)
            } catch (e: Exception) {
                Log.e("ListingDelete", "Failed to delete listing", e)
            }
        }
    }

    fun reset() {
        _draft.value = Listing()
    }
}