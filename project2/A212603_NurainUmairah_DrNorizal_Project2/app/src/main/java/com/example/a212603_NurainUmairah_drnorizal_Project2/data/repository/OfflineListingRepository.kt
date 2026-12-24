
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.ListingDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.toEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.toListing
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Repository implementation that reads and writes through the Room DAO.
 */
class OfflineListingRepository(private val listingDao: ListingDao) : ListingRepository {

    override fun getAllListingsStream(): Flow<List<Listing>> =
        listingDao.getAllListings().map { rows ->
            rows.map { it.toListing() }
        }
    override fun getListingStream(id: Int): Flow<Listing?> =
        listingDao.getListing(id).map { it?.toListing() }
    override suspend fun insertListing(listing: Listing) =
        listingDao.insert(listing.toEntity())
    override suspend fun updateListing(listing: Listing) =
        listingDao.update(listing.toEntity())
    override suspend fun deleteListing(listing: Listing) =
        listingDao.delete(listing.toEntity())
    override suspend fun getListingByCloudId(cloudId: String): Listing? =
        listingDao.getListingByCloudId(cloudId)?.toListing()
    override suspend fun updateCloudId(listingId: Int, cloudId: String) =
        listingDao.updateCloudId(listingId, cloudId)
}
