package com.soundflux.ui.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.soundflux.data.model.User
import com.soundflux.data.repository.AuthRepository
import com.soundflux.data.repository.UserRepository
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UserSession(
    val id: String,
    val name: String,
    val email: String,
    val photoUrl: String,
    val followerCount: Int?,
    val playlistCount: Int?,
    val uploadsCount: Int?
)

class UserSessionViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository,
    private val userRepository: UserRepository = UserRepository(),
    private val firebaseAuth: FirebaseAuth = FirebaseModule.auth
) : ViewModel() {

    private val _user = MutableStateFlow<UserSession?>(null)
    val user = _user.asStateFlow()

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            _user.value = null
        } else {
            viewModelScope.launch {
                val storedUser = userRepository.getUser(firebaseUser.uid).getOrNull()
                _user.value = mapToSession(firebaseUser.uid, storedUser)
            }
        }
    }

    init {
        firebaseAuth.addAuthStateListener(authListener)
        firebaseAuth.currentUser?.let { current ->
            viewModelScope.launch {
                val storedUser = userRepository.getUser(current.uid).getOrNull()
                _user.value = mapToSession(current.uid, storedUser)
            }
        }
    }

    private fun mapToSession(userId: String, storedUser: User?): UserSession {
        val firebaseUser = firebaseAuth.currentUser
        val fallbackEmail = firebaseUser?.email.orEmpty()
        val fallbackName = firebaseUser?.displayName
            ?.takeIf { !it.isNullOrBlank() }
            ?: fallbackEmail.substringBefore("@").ifBlank { "User" }

        val name = storedUser?.displayName?.takeIf { it.isNotBlank() } ?: fallbackName
        val email = storedUser?.email?.takeIf { it.isNotBlank() } ?: fallbackEmail
        val photoUrl = storedUser?.photoUrl?.takeIf { it.isNotBlank() }
            ?: firebaseUser?.photoUrl?.toString().orEmpty()

        return UserSession(
            id = userId,
            name = name,
            email = email,
            photoUrl = photoUrl,
            followerCount = storedUser?.followerCount,
            playlistCount = storedUser?.playlistCount,
            uploadsCount = storedUser?.uploadsCount
        )
    }

    override fun onCleared() {
        firebaseAuth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(UserSessionViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return UserSessionViewModel() as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}


