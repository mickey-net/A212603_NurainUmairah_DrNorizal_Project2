
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.ListingEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO = the functions that read and write the "listings" table.
 */
@Dao
interface ListingDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(listing: ListingEntity)

    @Update
    suspend fun update(listing: ListingEntity)

    @Delete
    suspend fun delete(listing: ListingEntity)

    @Query("SELECT * FROM listings WHERE id = :id")
    fun getListing(id: Int): Flow<ListingEntity?>

    @Query("SELECT * FROM listings ORDER BY id ASC")
    fun getAllListings(): Flow<List<ListingEntity>>

    // Find a listing using its unique cloud ID.
    @Query("SELECT * FROM listings WHERE cloudId = :cloudId LIMIT 1")
    suspend fun getListingByCloudId(cloudId: String): ListingEntity?

    // Assign a cloud ID to an existing local listing.
    @Query("UPDATE listings SET cloudId = :cloudId WHERE id = :listingId")
    suspend fun updateCloudId(listingId: Int, cloudId: String)

    @Query("SELECT * FROM listings WHERE id = :id LIMIT 1")
    suspend fun getListingById(id: Int): ListingEntity?
}
