package com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.dao.UserDao
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.UserEntity

class OfflineUserRepository(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun registerUser(user: UserEntity) {
        userDao.registerUser(user)
    }

    override suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    override suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    ) {
        userDao.updateCommunityMembership(userId, isMember)
    }
}