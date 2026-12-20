package com.example.a212603_NurainUmairah_drnorizal_Lab5.ui.auth

import android.app.Application
import android.util.Base64
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.ShareHubDatabase
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.local.entity.UserEntity
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository.OfflineUserRepository
import com.example.a212603_NurainUmairah_drnorizal_Lab5.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository =
        OfflineUserRepository(
            ShareHubDatabase.getDatabase(application).userDao()
        )

    private val _authMessage = MutableStateFlow("")
    val authMessage: StateFlow<String> = _authMessage

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    private val _isCommunityMember = MutableStateFlow(false)
    val isCommunityMember: StateFlow<Boolean> = _isCommunityMember
    val currentUser: StateFlow<UserEntity?> = _currentUser

    fun register(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String
    ) {
        viewModelScope.launch {
            when {
                fullName.isBlank() || email.isBlank() ||
                        password.isBlank() || confirmPassword.isBlank() -> {
                    _authMessage.value = "Please fill in all fields."
                }

                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    _authMessage.value = "Please enter a valid email."
                }

                password.length < 8 -> {
                    _authMessage.value = "Password must be at least 8 characters."
                }

                password != confirmPassword -> {
                    _authMessage.value = "Passwords do not match."
                }

                repository.getUserByEmail(email.trim()) != null -> {
                    _authMessage.value = "Email already registered."
                }

                else -> {
                    val user = UserEntity(
                        fullName = fullName.trim(),
                        email = email.trim(),
                        passwordHash = hashPassword(password)
                    )

                    repository.registerUser(user)
                    _authMessage.value = "Registration successful."
                }
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email.trim())

            if (user == null || !verifyPassword(password, user.passwordHash)) {
                _authMessage.value = "Invalid email or password."
            } else {
                _currentUser.value = user
                _isLoggedIn.value = true
                _isCommunityMember.value = user.isCommunityMember
                _authMessage.value = "Login successful."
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