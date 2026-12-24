package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.dao.UserDao
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.UserEntity

class OfflineUserRepository(
    private val userDao: UserDao
) : UserRepository {

    override suspend fun registerUser(user: UserEntity) { userDao.registerUser(user) }
    override suspend fun getUserByEmail(email: String): UserEntity? { return userDao.getUserByEmail(email) }
    override suspend fun getUserByFirebaseUid(uid: String
    ): UserEntity? { return userDao.getUserByFirebaseUid(uid) }
    override suspend fun updateFirebaseUid(
        userId: Int,
        uid: String
    ) { userDao.updateFirebaseUid(userId, uid) }
    override suspend fun updateCommunityMembership(
        userId: Int,
        isMember: Boolean
    ) { userDao.updateCommunityMembership(userId, isMember) }
    override suspend fun updateFullName(userId: Int, fullName: String) {
        userDao.updateFullName(userId, fullName)
    }

    override suspend fun updateUserFromFirestore(
        uid: String,
        fullName: String,
        email: String
    ) {
        userDao.updateUserFromFirestore(
            uid = uid,
            fullName = fullName,
            email = email
        )
    }
}