
package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreUserRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    suspend fun syncUserProfile(
        fullName: String,
        email: String
    ) {
        val currentUser = firebaseAuth.currentUser
            ?: throw Exception("User is not authenticated.")
        val uid = currentUser.uid
        val userProfile = mapOf(
            "uid" to uid,
            "fullName" to fullName,
            "email" to email,
            "updatedAt" to System.currentTimeMillis()
        )
        firestore.collection("users")
            .document(uid)
            .set(userProfile, SetOptions.merge())
            .await()
    }

    suspend fun getUserName(uid: String): String {
        val document = firestore.collection("users")
            .document(uid)
            .get()
            .await()
        return document.getString("fullName") ?: "Unknown User"
    }
}
