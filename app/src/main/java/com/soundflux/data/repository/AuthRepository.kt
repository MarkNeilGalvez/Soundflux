package com.soundflux.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.soundflux.data.firebase.FirebaseModule
import com.soundflux.data.model.User
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseModule.auth,
    private val userRepository: UserRepository = UserRepository()
) {

    val currentUserId: String?
        get() = auth.currentUser?.uid

    suspend fun register(
        email: String,
        password: String,
        displayName: String
    ): Result<User> = try {
        val result = auth.createUserWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: error("User creation failed")
        firebaseUser.updateProfile(userProfileChangeRequest {
            this.displayName = displayName
        }).await()

        val user = User(
            id = firebaseUser.uid,
            email = firebaseUser.email.orEmpty(),
            displayName = displayName,
            photoUrl = firebaseUser.photoUrl?.toString().orEmpty()
        )
        Result.success(userRepository.createUser(user).getOrThrow())
    } catch (throwable: Throwable) {
        // Provide more helpful error messages
        val message = when {
            throwable.message?.contains("sign-in provider is disabled", ignoreCase = true) == true -> {
                "Email/Password authentication is not enabled in Firebase Console. " +
                "Please enable it in Firebase Console > Authentication > Sign-in method > Email/Password"
            }
            throwable.message?.contains("email address is already in use", ignoreCase = true) == true -> {
                "This email is already registered. Please log in instead."
            }
            throwable.message?.contains("password should be at least", ignoreCase = true) == true -> {
                "Password is too weak. Please use a stronger password."
            }
            throwable.message?.contains("invalid email", ignoreCase = true) == true -> {
                "Invalid email address. Please check and try again."
            }
            else -> throwable.message ?: "Registration failed. Please try again."
        }
        Result.failure(Exception(message, throwable))
    }

    suspend fun login(email: String, password: String): Result<User> = try {
        val result = auth.signInWithEmailAndPassword(email, password).await()
        val firebaseUser = result.user ?: error("Authentication failed")
        val storedUser = userRepository.getUser(firebaseUser.uid).getOrNull()
        Result.success(
            storedUser ?: User(
                id = firebaseUser.uid,
                email = firebaseUser.email.orEmpty(),
                displayName = firebaseUser.displayName.orEmpty(),
                photoUrl = firebaseUser.photoUrl?.toString().orEmpty()
            )
        )
    } catch (throwable: Throwable) {
        // Provide more helpful error messages
        val message = when {
            throwable.message?.contains("sign-in provider is disabled", ignoreCase = true) == true -> {
                "Email/Password authentication is not enabled in Firebase Console. " +
                "Please enable it in Firebase Console > Authentication > Sign-in method > Email/Password"
            }
            throwable.message?.contains("invalid login", ignoreCase = true) == true ||
            throwable.message?.contains("wrong password", ignoreCase = true) == true ||
            throwable.message?.contains("user not found", ignoreCase = true) == true -> {
                "Invalid email or password. Please check your credentials and try again."
            }
            throwable.message?.contains("too many attempts", ignoreCase = true) == true -> {
                "Too many failed login attempts. Please try again later."
            }
            else -> throwable.message ?: "Login failed. Please try again."
        }
        Result.failure(Exception(message, throwable))
    }

    fun logout(): Result<Unit> = runCatching {
        auth.signOut()
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun deleteAccount(): Result<Unit> = runCatching {
        val user = auth.currentUser ?: error("No authenticated user")
        userRepository.deleteUser(user.uid).getOrThrow()
        user.delete().await()
    }
}

