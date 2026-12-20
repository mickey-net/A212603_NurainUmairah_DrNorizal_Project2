package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val passwordHash: String,

    @ColumnInfo(defaultValue = "0")
    val isCommunityMember: Boolean = false,
    val firebaseUid: String? = null
)