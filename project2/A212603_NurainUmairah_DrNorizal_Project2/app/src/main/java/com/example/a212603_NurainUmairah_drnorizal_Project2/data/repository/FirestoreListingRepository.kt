
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import android.util.Log
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.ItemType
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.UUID

data class CloudSnapshot(val listings: List<Listing>, val fromServer: Boolean)

class FirestoreListingRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val firebaseAuth = FirebaseAuth.getInstance()
    private val listingsCollection = firestore.collection("listings")

    private fun DocumentSnapshot.toListing(): Listing? {
        val data = data ?: return null
        return Listing(
            category = (data["category"] as? String)
                ?.let {
                    runCatching {
                        PostCategory.valueOf(it)
                    }.getOrNull()
                },
            itemType = (data["itemType"] as? String)
                ?.let {
                    runCatching {
                        ItemType.valueOf(it)
                    }.getOrNull()
                },
            title = data["title"] as? String ?: "",
            description = data["description"] as? String ?: "",
            location = data["location"] as? String ?: "",
            pickupAddress = data["pickupAddress"] as? String ?: "",
            pickupLatitude = (data["pickupLatitude"] as? Number)?.toDouble(),
            pickupLongitude = (data["pickupLongitude"] as? Number)?.toDouble(),
            price = (data["price"] as? Number)?.toFloat() ?: 0f,
            pickupTime = data["pickupTime"] as? String ?: "",
            cloudId = data["cloudId"] as? String ?: id,
            ownerUid = data["ownerUid"] as? String,
            ownerId = (data["ownerId"] as? Number)?.toInt() ?: 0
        )
    }

    suspend fun uploadListing(listing: Listing) {
        var currentUser = firebaseAuth.currentUser

        if (currentUser == null) {
            try {
                val authResult = firebaseAuth.signInAnonymously().await()
                currentUser = authResult.user
            } catch (e: Exception) {
                Log.w("FirestoreListingRepository", "Anonymous auth failed", e)
            }
        }
        val uid = currentUser?.uid ?: throw Exception("User is not authenticated with Firebase.")

        val cloudId = listing.cloudId
            ?: UUID.randomUUID().toString()

        val listingData = hashMapOf(
            "cloudId" to cloudId,
            "category" to listing.category?.name,
            "itemType" to listing.itemType?.name,
            "title" to listing.title,
            "description" to listing.description,
            "location" to listing.location,
            "pickupAddress" to listing.pickupAddress,
            "pickupLatitude" to listing.pickupLatitude,
            "pickupLongitude" to listing.pickupLongitude,
            "price" to listing.price,
            "pickupTime" to listing.pickupTime,
            "ownerUid" to uid,
            "ownerId" to listing.ownerId,
            "userId" to uid,
            "createdAt" to System.currentTimeMillis(),
        )

        try {
            listingsCollection
                .document(cloudId)
                .set(listingData)
                .await()
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                Log.e(
                    "ListingUpload",
                    "PERMISSION_DENIED: Firebase Security Rules reject writes to 'listings'. " +
                            "Please check Firestore Security Rules in Firebase Console.",
                    e,
                )
            }
            throw e
        }
    }

    suspend fun getAllListingsAsListing(): List<Listing> {
        val snapshot = listingsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .get()
            .await()
        return snapshot.documents.mapNotNull { document ->
            document.toListing()
        }
    }

    fun observeListings(): Flow<CloudSnapshot> = callbackFlow {

        val listener = listingsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener

                trySend(
                    CloudSnapshot(
                        listings = snapshot.documents.mapNotNull { it.toListing() },
                        fromServer = !snapshot.metadata.isFromCache
                    )
                )
            }

        awaitClose {
            listener.remove()
        }
    }

    suspend fun deleteListingFromFirestore(cloudId: String) {
        val uid = firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")

        val document = listingsCollection
            .document(cloudId)
            .get()
            .await()

        if (!document.exists()) {
            throw Exception("Listing not found in Firestore.")
        }

        val ownerUid = document.getString("ownerUid")

        if (ownerUid != uid) {
            throw Exception("You are not authorized to delete this listing.")
        }

        listingsCollection
            .document(cloudId)
            .delete()
            .await()
    }
}


