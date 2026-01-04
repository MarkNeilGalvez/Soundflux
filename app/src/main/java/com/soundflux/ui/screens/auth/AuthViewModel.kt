package com.soundflux.ui.screens.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import com.soundflux.data.model.User
import com.soundflux.data.repository.AuthRepository
import com.soundflux.util.ServiceLocator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val message: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false
)

data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val message: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false
)

data class ResetUiState(
    val email: String = "",
    val emailError: String? = null,
    val message: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = false
)

enum class AuthMode { OFFLINE, NETWORK }

class AuthViewModel(
    private val authRepository: AuthRepository = ServiceLocator.authRepository
) : ViewModel() {

    private val _loginState = MutableStateFlow(LoginUiState())
    val loginState = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow(RegisterUiState())
    val registerState = _registerState.asStateFlow()

    private val _resetState = MutableStateFlow(ResetUiState())
    val resetState = _resetState.asStateFlow()

    private val _authMode = MutableStateFlow(AuthMode.OFFLINE)
    val authMode = _authMode.asStateFlow()

    fun setAuthMode(mode: AuthMode) {
        _authMode.value = mode
        clearMessages()
    }

    fun onLoginEmailChanged(value: String) {
        _loginState.update { it.copy(email = value, emailError = null, message = null) }
    }

    fun onLoginPasswordChanged(value: String) {
        _loginState.update { it.copy(password = value, passwordError = null, message = null) }
    }

    fun onRegisterNameChanged(value: String) {
        _registerState.update { it.copy(name = value, nameError = null, message = null) }
    }

    fun onRegisterEmailChanged(value: String) {
        _registerState.update { it.copy(email = value, emailError = null, message = null) }
    }

    fun onRegisterPasswordChanged(value: String) {
        _registerState.update { it.copy(password = value, passwordError = null, message = null) }
    }

    fun onRegisterConfirmChanged(value: String) {
        _registerState.update { it.copy(confirmPassword = value, confirmError = null, message = null) }
    }

    fun onResetEmailChanged(value: String) {
        _resetState.update { it.copy(email = value, emailError = null, message = null) }
    }

    fun login(onSuccess: () -> Unit) {
        val data = _loginState.value
        val emailError = validateEmail(data.email)
        val passwordError = validatePassword(data.password)
        if (emailError != null || passwordError != null) {
            _loginState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError
                )
            }
            return
        }

        viewModelScope.launch {
            _loginState.update { it.copy(isLoading = true, message = null) }
            if (_authMode.value == AuthMode.OFFLINE) {
                delay(800)
                val mockUser = User(
                    id = "mock_user_${System.currentTimeMillis()}",
                    email = data.email.trim(),
                    displayName = data.email.trim().substringBefore("@"),
                    photoUrl = "",
                    createdAt = Timestamp.now()
                )
                _loginState.update {
                    it.copy(
                        isLoading = false,
                        message = "Welcome back ${mockUser.displayName.ifBlank { mockUser.email }}",
                        isError = false
                    )
                }
                onSuccess()
            } else {
                authRepository.login(data.email.trim(), data.password)
                    .onSuccess { user ->
                        _loginState.update {
                            it.copy(
                                isLoading = false,
                                message = "Welcome back ${user.displayName.ifBlank { user.email }}",
                                isError = false
                            )
                        }
                        onSuccess()
                    }
                    .onFailure { throwable ->
                        _loginState.update {
                            it.copy(
                                isLoading = false,
                                message = throwable.message ?: "Unable to login",
                                isError = true
                            )
                        }
                    }
            }
        }
    }

    fun register(onSuccess: () -> Unit) {
        val data = _registerState.value
        val nameError = if (data.name.trim().length < 2) "Please enter your stage name" else null
        val emailError = validateEmail(data.email)
        val passwordError = validatePassword(data.password)
        val confirmError = if (data.password != data.confirmPassword) "Passwords must match" else null
        if (listOf(nameError, emailError, passwordError, confirmError).any { it != null }) {
            _registerState.update {
                it.copy(
                    nameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmError = confirmError
                )
            }
            return
        }

        viewModelScope.launch {
            _registerState.update { it.copy(isLoading = true, message = null) }
            if (_authMode.value == AuthMode.OFFLINE) {
                delay(1000)
                _registerState.update {
                    it.copy(
                        isLoading = false,
                        message = "Account created! Welcome ${data.name}",
                        isError = false
                    )
                }
                onSuccess()
            } else {
                authRepository.register(
                    email = data.email.trim(),
                    password = data.password,
                    displayName = data.name.trim()
                ).onSuccess {
                    _registerState.update {
                        it.copy(
                            isLoading = false,
                            message = "Account created! Welcome ${data.name}",
                            isError = false
                        )
                    }
                    onSuccess()
                }.onFailure { throwable ->
                    _registerState.update {
                        it.copy(
                            isLoading = false,
                            message = throwable.message ?: "Unable to create account",
                            isError = true
                        )
                    }
                }
            }
        }
    }

    fun sendReset(onComplete: () -> Unit = {}) {
        val data = _resetState.value
        val emailError = validateEmail(data.email)
        if (emailError != null) {
            _resetState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _resetState.update { it.copy(isLoading = true, message = null) }
            if (_authMode.value == AuthMode.OFFLINE) {
                delay(600)
                _resetState.update {
                    it.copy(
                        isLoading = false,
                        message = "Reset link sent to ${data.email.trim()}",
                        isError = false
                    )
                }
                onComplete()
            } else {
                authRepository.sendPasswordReset(data.email.trim())
                    .onSuccess {
                        _resetState.update {
                            it.copy(
                                isLoading = false,
                                message = "Reset link sent to ${data.email.trim()}",
                                isError = false
                            )
                        }
                        onComplete()
                    }
                    .onFailure { throwable ->
                        _resetState.update {
                            it.copy(
                                isLoading = false,
                                message = throwable.message ?: "Failed to send reset email",
                                isError = true
                            )
                        }
                    }
            }
        }
    }

    fun clearMessages() {
        _loginState.update { it.copy(message = null, isError = false) }
        _registerState.update { it.copy(message = null, isError = false) }
        _resetState.update { it.copy(message = null, isError = false) }
    }

    private fun validateEmail(value: String): String? {
        val trimmed = value.trim()
        return when {
            trimmed.isEmpty() -> "Email is required"
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> "Invalid email"
            else -> null
        }
    }

    private fun validatePassword(value: String): String? {
        return when {
            value.length < 6 -> "Min 6 characters"
            else -> null
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return AuthViewModel() as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}

