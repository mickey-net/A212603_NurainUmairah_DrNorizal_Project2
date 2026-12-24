
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.ItemType
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.Listing
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.PostCategory

@Entity(tableName = "listings")
data class ListingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val category: String,
    val itemType: String?,
    val title: String,
    val description: String,
    val location: String,

    val pickupAddress: String = "",
    val pickupLatitude: Double? = null,
    val pickupLongitude: Double? = null,

    val price: Float = 0f,
    val pickupTime: String,

    @ColumnInfo(defaultValue = "0")
    val ownerId: Int = 0,

    @ColumnInfo(defaultValue = "NULL")
    val cloudId: String? = null,

    @ColumnInfo(defaultValue = "NULL")
    val ownerUid: String? = null
)

fun Listing.toEntity() = ListingEntity(
    id = id,
    category = (category ?: PostCategory.Free).name,
    itemType = itemType?.name,
    title = title,
    description = description,
    location = location,
    pickupAddress = pickupAddress,
    pickupLatitude = pickupLatitude,
    pickupLongitude = pickupLongitude,
    price = price,
    pickupTime = pickupTime,
    ownerId = ownerId,
    cloudId = cloudId,
    ownerUid = ownerUid
)

fun ListingEntity.toListing() = Listing(
    category = PostCategory.entries.firstOrNull { it.name == category },
    itemType = ItemType.entries.firstOrNull { it.name == itemType },
    title = title,
    description = description,
    location = location,
    pickupAddress = pickupAddress,
    pickupLatitude = pickupLatitude,
    pickupLongitude = pickupLongitude,
    price = price,
    pickupTime = pickupTime,
    id = id,
    ownerId = ownerId,
    cloudId = cloudId,
    ownerUid = ownerUid
)
