package com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): UserEntity?

    @Query("SELECT * FROM users WHERE firebaseUid = :uid LIMIT 1")
    suspend fun getUserByFirebaseUid(uid: String): UserEntity?

    @Query("UPDATE users SET firebaseUid = :uid WHERE id = :userId")
    suspend fun updateFirebaseUid(userId: Int, uid: String)

    @Query("UPDATE users SET fullName = :fullName WHERE id = :userId")
    suspend fun updateFullName(userId: Int, fullName: String)

    @Query("""
        UPDATE users
        SET isCommunityMember = :isMember
        WHERE id = :userId
    """)
    suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    )

    @Query("""
    UPDATE users
    SET fullName = :fullName,
        email = :email
    WHERE firebaseUid = :uid
""")
    suspend fun updateUserFromFirestore(
        uid: String,
        fullName: String,
        email: String
    )
}