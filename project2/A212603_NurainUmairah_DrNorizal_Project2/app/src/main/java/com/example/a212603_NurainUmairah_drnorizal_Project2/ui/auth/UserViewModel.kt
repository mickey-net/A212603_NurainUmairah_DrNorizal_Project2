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
import com.example.a212603_NurainUmairah_drnorizal_Project2.data.repository.FirestoreUserRepository

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository =
        OfflineUserRepository(
            ShareHubDatabase.getDatabase(application).userDao()
        )
    private val _authMessage = MutableStateFlow("")
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestoreUserRepository = FirestoreUserRepository()
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    private val _isCommunityMember = MutableStateFlow(false)
    private val _isLoggedIn = MutableStateFlow(false)
    val authMessage: StateFlow<String> = _authMessage
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn
    val isCommunityMember: StateFlow<Boolean> = _isCommunityMember
    val currentUser: StateFlow<UserEntity?> = _currentUser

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
                // Step 1: Find existing local account
                val localUser = repository.getUserByEmail(cleanEmail)

                if (localUser == null) {
                    _authMessage.value = "Invalid email or password."
                    return@launch
                }
                var firebaseUser: FirebaseUser

                if (localUser.firebaseUid != null) {
                    // Step 2: Existing Firebase-linked account
                    val result = firebaseAuth
                        .signInWithEmailAndPassword(cleanEmail, password)
                        .await()
                    firebaseUser = result.user
                        ?: throw Exception("Firebase login failed.")

                    // Verify that the Firebase account matches Room account
                    if (firebaseUser.uid != localUser.firebaseUid) {
                        firebaseAuth.signOut()
                        _authMessage.value = "Account verification failed."
                        return@launch
                    }
                } else {

                    // Step 3: Existing Room account not linked yet
                    if (!verifyPassword(password, localUser.passwordHash)) {
                        _authMessage.value = "Invalid email or password."
                        return@launch
                    }
                    // Try creating a Firebase account first
                    try {
                        val result = firebaseAuth
                            .createUserWithEmailAndPassword(cleanEmail, password)
                            .await()
                        firebaseUser = result.user
                            ?: throw Exception("Firebase account creation failed.")

                    } catch (e: com.google.firebase.auth.FirebaseAuthUserCollisionException) {

                        // Firebase account already exists: authenticate it
                        val result = firebaseAuth
                            .signInWithEmailAndPassword(cleanEmail, password)
                            .await()

                        firebaseUser = result.user
                            ?: throw Exception("Firebase login failed.")
                    }

                    // Step 4: Link Firebase UID to existing Room account
                    repository.updateFirebaseUid(
                        userId = localUser.id,
                        uid = firebaseUser.uid
                    )
                }

                // Step 5: Update local login state
                val updatedUser = localUser.copy(
                    firebaseUid = firebaseUser.uid
                )
                _currentUser.value = updatedUser
                _isLoggedIn.value = true
                _isCommunityMember.value = updatedUser.isCommunityMember

                // Sync user profile to Firestore
                try {
                    firestoreUserRepository.syncUserProfile(
                        fullName = updatedUser.fullName,
                        email = updatedUser.email
                    )

                    _authMessage.value = "Login successful."

                } catch (e: Exception) {
                    _authMessage.value =
                        "Login successful, but profile sync failed. Please try again later."
                }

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
            repository.updateCommunityMembership(
                userId = user.id,
                isMember = true
            )
            _currentUser.value = user.copy(
                isCommunityMember = true
            )
            _isCommunityMember.value = true
            _authMessage.value = "Welcome to the ShareHub community!"
        }
    }

    fun logout() {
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
}