package com.emirgasic.forecastfm.feature.auth.forgotpassword

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.utils.EmailValidator
import com.emirgasic.forecastfm.data.repository.AuthRepository
import com.emirgasic.forecastfm.data.repository.ForgotPasswordResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository,
    private val onSuccess: () -> Unit
) : ViewModel() {

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    private var resetJob: Job? = null

    fun updateEmail(value: String) {
        _email.update { value }
        _errorMessage.update { null }
        _successMessage.update { null }
    }

    fun sendResetLink() {
        if (_isLoading.value) return

        val trimmedEmail = _email.value.trim()

        if (trimmedEmail.isBlank()) {
            _errorMessage.update { "Email is required" }
            return
        }
        if (!EmailValidator.isValid(trimmedEmail)) {
            _errorMessage.update { "Invalid email format" }
            return
        }

        resetJob?.cancel()
        resetJob = viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.update { null }
            _successMessage.update { null }

            try {
                Log.d("ForgotPassword", "Sending reset link")

                when (val result = authRepository.forgotPassword(trimmedEmail)) {
                    is ForgotPasswordResult.Success -> {
                        Log.d("ForgotPassword", "Reset link sent successfully")
                        _isLoading.value = false
                        _successMessage.update { "Password reset link sent to your email" }

                        delay(2_000)
                        onSuccess()
                    }

                    is ForgotPasswordResult.Error -> {
                        Log.e("ForgotPassword", "Failed: ${result.message}")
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
                        else -> e.message?.let { "Failed to send reset link: $it" }
                            ?: "Failed to send reset link"
                    }
                }
                Log.e("ForgotPassword", "Error: ${e.message}", e)
            }
        }
    }
}