package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("""
        UPDATE users
        SET isCommunityMember = :isMember
        WHERE id = :userId
    """)
    suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    )
}