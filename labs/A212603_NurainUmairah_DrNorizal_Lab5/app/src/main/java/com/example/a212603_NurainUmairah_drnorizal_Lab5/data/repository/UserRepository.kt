package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.UserEntity

interface UserRepository {

    suspend fun registerUser(user: UserEntity)

    suspend fun getUserByEmail(email: String): UserEntity?

    suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    )
}