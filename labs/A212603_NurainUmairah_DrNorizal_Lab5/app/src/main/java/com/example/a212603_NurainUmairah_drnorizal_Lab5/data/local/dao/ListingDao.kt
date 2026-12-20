package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.ListingEntity
import kotlinx.coroutines.flow.Flow
import android.util.Log


/** Room DAO = the functions that read and write the "listings" table. */
@Dao
interface ListingDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(listing: ListingEntity)

    @Update
    suspend fun update(listing: ListingEntity)

    @Delete
    suspend fun delete(listing: ListingEntity)

    // Flow: Room emits a new value automatically whenever the table changes.
    @Query("SELECT * FROM listings WHERE id = :id")
    fun getListing(id: Int): Flow<ListingEntity?>

    @Query("SELECT * FROM listings ORDER BY id ASC")
    fun getAllListings(): Flow<List<ListingEntity>>
}