package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import kotlinx.coroutines.flow.Flow

/**
 * Repository that provides insert, update, delete, and retrieve of [Listing] from a given data source.
 */
interface ListingRepository {
    fun getAllListingsStream(): Flow<List<Listing>>
    fun getListingStream(id: Int): Flow<Listing?>
    suspend fun insertListing(listing: Listing)
    suspend fun updateListing(listing: Listing)
    suspend fun deleteListing(listing: Listing)
    suspend fun getListingByCloudId(cloudId: String): Listing?
    suspend fun updateCloudId(listingId: Int, cloudId: String)
}