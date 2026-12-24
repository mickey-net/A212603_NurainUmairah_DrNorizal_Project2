package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.UserEntity

interface UserRepository {

    suspend fun registerUser(user: UserEntity)
    suspend fun getUserByEmail(email: String): UserEntity?
    suspend fun getUserByFirebaseUid(uid: String): UserEntity?
    suspend fun updateFirebaseUid(
        userId: Int,
        uid: String
    )
    suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    )
    suspend fun updateFullName(userId: Int, fullName: String)
    suspend fun updateUserFromFirestore(
        uid: String,
        fullName: String,
        email: String
    )
}