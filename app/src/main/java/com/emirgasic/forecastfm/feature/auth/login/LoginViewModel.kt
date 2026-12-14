package com.emirgasic.forecastfm.feature.auth.login

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.data.repository.AuthRepository
import com.emirgasic.forecastfm.data.repository.LoginResult
import com.emirgasic.forecastfm.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val tokenManager: TokenManager,
    private val authRepository: AuthRepository,
    private val onLoginSuccess: () -> Unit,
    private val onboardingPreferences: OnboardingPreferences? = null,
    private val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository()
) : ViewModel() {
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private var loginJob: Job? = null

    fun updateEmail(value: String) {
        _email.update { value }
        _errorMessage.update { null }
    }

    fun updatePassword(value: String) {
        _password.update { value }
        _errorMessage.update { null }
    }

    fun login() {
        if (_isLoading.value) return

        val trimmedEmail = _email.value.trim()
        val currentPassword = _password.value

        if (trimmedEmail.isBlank() || currentPassword.isBlank()) {
            _errorMessage.update { "Email and password are required" }
            return
        }

        loginJob?.cancel()
        loginJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.update { null }

            try {
                when (val result = authRepository.login(trimmedEmail, currentPassword)) {
                    is LoginResult.Success -> {
                        Log.d("Login", "Login successful for user: ${result.response.user.email}")

                        runCatching {
                            tokenManager.saveTokens(
                                token = result.response.token,
                                refreshToken = result.response.refreshToken,
                                userId = result.response.user.id,
                                email = result.response.user.email,
                                username = result.response.user.username,
                                profileImageUrl = result.response.user.profileImageUrl.orEmpty()
                            )
                        }

                        if (onboardingPreferences != null) {
                            runCatching {
                                preferencesRepository.hydrateLocalPreferences(
                                    userId = result.response.user.id,
                                    onboardingPreferences = onboardingPreferences
                                )
                            }
                        }

                        _isLoading.value = false
                        onLoginSuccess()
                    }

                    is LoginResult.Error -> {
                        Log.e("Login", "Login failed: ${result.message}")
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
                        else -> e.message?.let { "Login failed: $it" } ?: "Login failed"
                    }
                }
                Log.e("Login", "Error: ${e.message}", e)
            }
        }
    }
}