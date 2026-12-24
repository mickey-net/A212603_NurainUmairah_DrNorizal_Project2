package com.example.a212603_NurainUmairah_drnorizal_Project2.ui.auth

import android.app.Application
import android.util.Base64
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.local.entity.UserEntity
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.OfflineUserRepository
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.firestore.ListenerRegistration
import android.util.Log
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.FirestoreUserRepository

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository =
        OfflineUserRepository(
            ShareHubDatabase.getDatabase(application).userDao()
        )
    private val _authMessage = MutableStateFlow("")
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestoreUserRepository = FirestoreUserRepository()
    private var userProfileListener: ListenerRegistration? = null
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    private val _isCommunityMember = MutableStateFlow(false)
    private val _isLoggedIn = MutableStateFlow(false)
    val authMessage: StateFlow<String> = _authMessage
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn
    val isCommunityMember: StateFlow<Boolean> = _isCommunityMember
    val currentUser: StateFlow<UserEntity?> = _currentUser

    private fun startUserProfileListener(uid: String) {

        userProfileListener?.remove()

        userProfileListener = firestoreUserRepository.observeUserProfile(uid) {
                fullName, email, isMember ->

            if (firebaseAuth.currentUser?.uid != uid) {
                return@observeUserProfile
            }

            viewModelScope.launch {
                try {
                    // Update existing user in Room
                    repository.updateUserFromFirestore(
                        uid = uid,
                        fullName = fullName,
                        email = email
                    )

                    if (isMember != null) {
                        repository.getUserByFirebaseUid(uid)?.let {
                            repository.updateCommunityMembership(it.id, isMember)
                        }
                    }

                    // Get updated user from Room
                    val updatedUser = repository.getUserByFirebaseUid(uid)

                    if (firebaseAuth.currentUser?.uid == uid && updatedUser != null) {
                        _currentUser.value = updatedUser
                        _isCommunityMember.value = updatedUser.isCommunityMember
                    }

                } catch (e: Exception) {
                    Log.e("UserViewModel", "User sync failed", e)
                }
            }
        }
    }

    private fun stopUserProfileListener() {
        userProfileListener?.remove()
        userProfileListener = null
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            val cleanName = fullName.trim()
            val cleanEmail = email.trim()
            when {
                cleanName.isBlank() || cleanEmail.isBlank() ||
                        password.isBlank() || confirmPassword.isBlank() -> {
                    _authMessage.value = "Please fill in all fields."
                }

                !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() -> {
                    _authMessage.value = "Please enter a valid email."
                }

                password.length < 8 -> {
                    _authMessage.value = "Password must be at least 8 characters."
                }

                password != confirmPassword -> {
                    _authMessage.value = "Passwords do not match."
                }

                repository.getUserByEmail(cleanEmail) != null -> {
                    _authMessage.value = "Email already registered."
                }

                else -> {
                    try {
                        // Step 1: Create account in Firebase Authentication
                        val authResult = firebaseAuth
                            .createUserWithEmailAndPassword(
                                cleanEmail,
                                password
                            )
                            .await()

                        val firebaseUser = authResult.user
                            ?: throw Exception("Firebase user creation failed.")

                        // Step 2: Create local Room user
                        val user = UserEntity(
                            fullName = cleanName,
                            email = cleanEmail,
                            passwordHash = hashPassword(password),
                            firebaseUid = firebaseUser.uid
                        )

                        repository.registerUser(user)

                        // Sync user profile to Firestore
                        try {
                            firestoreUserRepository.syncUserProfile(
                                fullName = user.fullName,
                                email = user.email
                            )
                            _authMessage.value = "Registration successful."

                        } catch (e: Exception) {
                            _authMessage.value =
                                "Registration successful, but profile sync failed. Please try again later."
                        }
                    } catch (e: Exception) {
                        // Prevent an orphaned Firebase session if local save fails.
                        firebaseAuth.signOut()

                        _authMessage.value =
                            e.localizedMessage ?: "Registration failed."
                    }
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val cleanEmail = email.trim()
            if (cleanEmail.isBlank() || password.isBlank()) {
                _authMessage.value = "Please enter email and password."
                return@launch
            }
            try {
                // Step 1: Firebase Authentication checks the password
                val firebaseUser = firebaseAuth
                    .signInWithEmailAndPassword(cleanEmail, password)
                    .await()
                    .user ?: throw Exception("Firebase login failed.")

                // Step 2: Firestore holds the profile (created only if missing)
                val localUser = repository.getUserByEmail(cleanEmail)
                val profile = firestoreUserRepository.loadOrCreateProfile(
                    fullName = localUser?.fullName ?: cleanEmail.substringBefore("@"),
                    email = cleanEmail,
                    localMember = localUser?.isCommunityMember ?: false
                )
                val cloudName = profile.fullName

                // Step 3: Room follows Firestore
                val finalUser = if (localUser == null) {
                    repository.registerUser(
                        UserEntity(
                            fullName = cloudName,
                            email = cleanEmail,
                            passwordHash = hashPassword(password),
                            isCommunityMember = profile.isCommunityMember,
                            firebaseUid = firebaseUser.uid
                        )
                    )
                    repository.getUserByEmail(cleanEmail)
                        ?: throw Exception("Could not save local profile.")
                } else {
                    if (localUser.fullName != cloudName) {
                        repository.updateFullName(localUser.id, cloudName)
                    }
                    if (localUser.firebaseUid != firebaseUser.uid) {
                        repository.updateFirebaseUid(localUser.id, firebaseUser.uid)
                    }
                    repository.updateCommunityMembership(localUser.id, profile.isCommunityMember)
                    localUser.copy(
                        fullName = cloudName,
                        firebaseUid = firebaseUser.uid,
                        isCommunityMember = profile.isCommunityMember
                    )
                }

                // Step 4: Update login state
                _currentUser.value = finalUser
                _isLoggedIn.value = true
                _isCommunityMember.value = finalUser.isCommunityMember

                // Start listening to Firestore user changes
                startUserProfileListener(firebaseUser.uid)

                _authMessage.value = "Login successful."

            } catch (e: Exception) {
                firebaseAuth.signOut()
                _authMessage.value =
                    e.localizedMessage ?: "Login failed. Please try again."
            }
        }
    }

    fun joinCommunity() {
        viewModelScope.launch {
            val user = _currentUser.value

            if (user == null || !_isLoggedIn.value) {
                _authMessage.value = "Please log in to join the community."
                return@launch
            }
            if (user.isCommunityMember) {
                _isCommunityMember.value = true
                return@launch
            }
            try {
                // Firestore first, then Room
                firestoreUserRepository.setCommunityMember(true)
                repository.updateCommunityMembership(
                    userId = user.id,
                    isMember = true
                )
                _currentUser.value = user.copy(isCommunityMember = true)
                _isCommunityMember.value = true
                _authMessage.value = "Welcome to the ShareHub community!"
            } catch (e: Exception) {
                Log.e("UserViewModel", "Join community failed", e)
                _authMessage.value = "Could not join the community. Please try again."
            }
        }
    }

    fun logout() {

        stopUserProfileListener()

        firebaseAuth.signOut()

        _currentUser.value = null
        _isLoggedIn.value = false
        _isCommunityMember.value = false
        _authMessage.value = ""
    }

    fun clearMessage() {
        _authMessage.value = ""
    }

    private fun hashPassword(password: String): String {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            210_000,
            256
        )

        val hash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded

        spec.clearPassword()

        val saltString = Base64.encodeToString(
            salt,
            Base64.NO_WRAP
        )

        val hashString = Base64.encodeToString(
            hash,
            Base64.NO_WRAP
        )

        return "$saltString:$hashString"
    }

    private fun verifyPassword(
        password: String,
        storedHash: String
    ): Boolean {
        val parts = storedHash.split(":")
        if (parts.size != 2) return false

        val salt = Base64.decode(
            parts[0],
            Base64.NO_WRAP
        )

        val expectedHash = Base64.decode(
            parts[1],
            Base64.NO_WRAP
        )

        val spec = PBEKeySpec(
            password.toCharArray(),
            salt,
            210_000,
            256
        )

        val actualHash = SecretKeyFactory
            .getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(spec)
            .encoded

        spec.clearPassword()

        return MessageDigest.isEqual(
            expectedHash,
            actualHash
        )
    }
    override fun onCleared() {
        stopUserProfileListener()
        super.onCleared()
    }
}