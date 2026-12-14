package com.emirgasic.forecastfm.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.data.model.SettingsOption
import com.emirgasic.forecastfm.data.repository.UserPreferencesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val tokenManager: TokenManager,
    private val onboardingPreferences: OnboardingPreferences? = null,
    private val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository()
) : ViewModel() {

    private val _accountOptions = MutableStateFlow(
        listOf(
            SettingsOption(
                title = "Edit Profile",
                route = Routes.EditProfile
            ),
            SettingsOption(
                title = "Saved",
                route = Routes.SavedHub
            )
        )
    )
    val accountOptions: StateFlow<List<SettingsOption>> = _accountOptions.asStateFlow()

    private val _preferenceOptions = MutableStateFlow(
        listOf(
            SettingsOption(
                title = "Default Location",
                route = Routes.DefaultLocation
            ),
            SettingsOption(
                title = "Notifications",
                route = Routes.Notifications
            )
        )
    )
    val preferenceOptions: StateFlow<List<SettingsOption>> = _preferenceOptions.asStateFlow()

    private val _aboutOptions = MutableStateFlow(
        listOf(
            SettingsOption(
                title = "Privacy Policy",
                route = Routes.PrivacyPolicy
            ),
            SettingsOption(
                title = "About App",
                route = Routes.AboutApp
            )
        )
    )
    val aboutOptions: StateFlow<List<SettingsOption>> = _aboutOptions.asStateFlow()

    val savedAccounts: StateFlow<List<SavedAccountItem>> = combine(
        tokenManager.getSavedAccounts(),
        tokenManager.getUserId()
    ) { accounts, activeUserId ->
        accounts
            .filter { it.userId != activeUserId }
            .map { session ->
                SavedAccountItem(
                    userId = session.userId,
                    username = session.username.ifBlank {
                        session.email.substringBefore("@").ifBlank { "User" }
                    },
                    email = session.email,
                    profileImageUrl = session.profileImageUrl
                )
            }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    fun switchAccount(
        userId: String,
        onSwitched: () -> Unit = {}
    ) {
        if (userId.isBlank()) return
        viewModelScope.launch {
            try {
                if (tokenManager.switchToAccount(userId)) {
                    if (onboardingPreferences != null) {
                        runCatching {
                            preferencesRepository.hydrateLocalPreferences(
                                userId = userId,
                                onboardingPreferences = onboardingPreferences
                            )
                        }
                    }
                    onSwitched()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            try {
                tokenManager.clearTokens()
                onboardingPreferences?.clear()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }
        }
    }


}