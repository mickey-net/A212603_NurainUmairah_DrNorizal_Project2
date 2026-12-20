package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing
import kotlinx.coroutines.flow.Flow

/**
 * Repository that provides insert, update, delete, and retrieve of [com.example.a212603_NurainUmairah_drnorizal_Lab5.data.Listing] from a given data source.
 */
interface ListingRepository {
    fun getAllListingsStream(): Flow<List<Listing>>
    fun getListingStream(id: Int): Flow<Listing?>
    suspend fun insertListing(listing: Listing)
    suspend fun updateListing(listing: Listing)
    suspend fun deleteListing(listing: Listing)
}