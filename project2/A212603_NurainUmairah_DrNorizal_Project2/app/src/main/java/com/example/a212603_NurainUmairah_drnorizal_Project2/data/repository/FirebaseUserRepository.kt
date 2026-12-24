package com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.ListenerRegistration

data class CloudProfile(val fullName: String, val isCommunityMember: Boolean)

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

    /** Loads the profile from Firestore. Creates it only if it does not exist yet. */
    suspend fun loadOrCreateProfile(
        fullName: String,
        email: String,
        localMember: Boolean
    ): CloudProfile {
        val uid = firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")
        val ref = firestore.collection("users").document(uid)
        val doc = ref.get().await()

        if (!doc.exists()) {
            ref.set(
                mapOf(
                    "uid" to uid,
                    "fullName" to fullName,
                    "email" to email,
                    "isCommunityMember" to localMember,
                    "updatedAt" to System.currentTimeMillis()
                )
            ).await()
            return CloudProfile(fullName, localMember)
        }

        var isMember = doc.getBoolean("isCommunityMember")
        if (isMember == null) {
            // Old profile without this field: upload the value from Room
            isMember = localMember
            if (localMember) setCommunityMember(true)
        }
        return CloudProfile(doc.getString("fullName") ?: fullName, isMember)
    }

    suspend fun setCommunityMember(isMember: Boolean) {
        val uid = firebaseAuth.currentUser?.uid
            ?: throw Exception("User is not authenticated.")
        firestore.collection("users")
            .document(uid)
            .set(
                mapOf(
                    "isCommunityMember" to isMember,
                    "updatedAt" to System.currentTimeMillis()
                ),
                SetOptions.merge()
            )
            .await()
    }

    fun observeUserProfile(
        uid: String,
        onProfileChanged: (String, String, Boolean?) -> Unit
    ): ListenerRegistration {

        return firestore.collection("users")
            .document(uid)
            .addSnapshotListener { document, error ->

                if (error != null) {
                    return@addSnapshotListener
                }

                if (document != null && document.exists()) {

                    val fullName = document.getString("fullName")
                    val email = document.getString("email")

                    if (fullName != null && email != null) {
                        onProfileChanged(fullName, email, document.getBoolean("isCommunityMember"))
                    }
                }
            }
    }
}