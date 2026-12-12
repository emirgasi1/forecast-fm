package com.emirgasic.forecastfm.feature.auth.register

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.utils.EmailValidator
import com.emirgasic.forecastfm.data.repository.AuthRepository
import com.emirgasic.forecastfm.data.repository.RegisterResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val tokenManager: TokenManager,
    private val authRepository: AuthRepository,
    private val onRegisterSuccess: () -> Unit
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _confirmPassword = MutableStateFlow("")
    val confirmPassword: StateFlow<String> = _confirmPassword.asStateFlow()

    private val _checkMark = MutableStateFlow(false)
    val checkMark: StateFlow<Boolean> = _checkMark.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var registerJob: Job? = null

    fun updateEmail(value: String) {
        _email.update { value }
        _errorMessage.update { null }
    }

    fun updateUsername(value: String) {
        _username.update { value }
        _errorMessage.update { null }
    }

    fun updatePassword(value: String) {
        _password.update { value }
        _errorMessage.update { null }
    }

    fun updateConfirmPassword(value: String) {
        _confirmPassword.update { value }
        _errorMessage.update { null }
    }

    fun updateCheckMark(value: Boolean) {
        _checkMark.update { value }
        _errorMessage.update { null }
    }

    fun register() {
        if (_isLoading.value) return

        val trimmedEmail = _email.value.trim()
        val trimmedUsername = _username.value.trim()
        val currentPassword = _password.value
        val currentConfirmPassword = _confirmPassword.value

        if (trimmedEmail.isBlank()) {
            _errorMessage.update { "Email is required" }
            return
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            _errorMessage.update { "Invalid email format" }
            return
        }
        if (trimmedUsername.isBlank()) {
            _errorMessage.update { "Username is required" }
            return
        }
        if (trimmedUsername.length < 3) {
            _errorMessage.update { "Username must be at least 3 characters" }
            return
        }
        if (currentPassword.isBlank()) {
            _errorMessage.update { "Password is required" }
            return
        }
        if (currentPassword.length < 8) {
            _errorMessage.update { "Password must be at least 8 characters" }
            return
        }
        if (currentPassword != currentConfirmPassword) {
            _errorMessage.update { "Passwords do not match" }
            return
        }
        if (!_checkMark.value) {
            _errorMessage.update { "You must agree to the Terms & Privacy" }
            return
        }

        registerJob?.cancel()
        registerJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.update { null }

            try {
                when (
                    val result = authRepository.register(
                        email = trimmedEmail,
                        username = trimmedUsername,
                        password = currentPassword,
                        bio = null
                    )
                ) {
                    is RegisterResult.Success -> {
                        Log.d("Register", "Registration successful for user: ${result.response.user.email}")

                        runCatching {
                            tokenManager.saveTokens(
                                token = result.response.token,
                                refreshToken = result.response.refreshToken,
                                userId = result.response.user.id,
                                email = result.response.user.email
                            )
                        }

                        _isLoading.value = false
                        onRegisterSuccess()
                    }

                    is RegisterResult.Error -> {
                        Log.e("Register", "Registration failed: ${result.message}")
                        _isLoading.value = false
                        _errorMessage.update { result.message }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _isLoading.value = false
                _errorMessage.update {
                    when {
                        e.message?.contains("connect", ignoreCase = true) == true ->
                            "Cannot connect to server. Please check your connection."
                        else -> e.message?.let { "Registration failed: $it" } ?: "Registration failed"
                    }
                }
                Log.e("Register", "Registration error", e)
            }
        }
    }
}