package com.emirgasic.forecastfm.data.repository

import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferencesSnapshot
import com.emirgasic.forecastfm.network.ApiClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable

@Serializable
data class UserPreferencesResponse(
    val userId: String,
    val ageGroup: String? = null,
    val companions: List<String> = emptyList(),
    val weatherPrefs: List<String> = emptyList(),
    val musicGenres: List<String> = emptyList(),
    val placeCategories: List<String> = emptyList(),
    val moods: List<String> = emptyList(),
    val onboardingCompleted: Boolean = false,
    val updatedAt: String? = null
)

@Serializable
data class UpdateUserPreferencesPayload(
    val ageGroup: String? = null,
    val companions: List<String> = emptyList(),
    val weatherPrefs: List<String> = emptyList(),
    val musicGenres: List<String> = emptyList(),
    val placeCategories: List<String> = emptyList(),
    val moods: List<String> = emptyList(),
    val onboardingCompleted: Boolean = true
)

sealed interface PreferencesResult {
    data class Success(val snapshot: OnboardingPreferencesSnapshot) : PreferencesResult
    data class Error(val message: String) : PreferencesResult
}

class UserPreferencesRepository(
    private val client: HttpClient = ApiClient.client,
    private val baseUrlProvider: () -> String = { ApiClient.baseUrl() }
) {

    suspend fun getPreferences(userId: String): PreferencesResult {
        if (userId.isBlank()) return PreferencesResult.Error("Missing user ID")
        return try {
            val response = client.get("${baseUrlProvider()}/users/$userId/preferences")
            when (response.status.value) {
                200 -> {
                    val dto: UserPreferencesResponse = response.body()
                    PreferencesResult.Success(dto.toSnapshot())
                }
                404 -> PreferencesResult.Error("No preferences found for user")
                else -> PreferencesResult.Error("Failed to load preferences (${response.status.value})")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PreferencesResult.Error(e.message ?: "Network error loading preferences")
        }
    }

    suspend fun savePreferences(
        userId: String,
        snapshot: OnboardingPreferencesSnapshot
    ): PreferencesResult {
        if (userId.isBlank()) return PreferencesResult.Error("Missing user ID")
        return try {
            val payload = UpdateUserPreferencesPayload(
                ageGroup = snapshot.ageGroup,
                companions = snapshot.companions.toList(),
                weatherPrefs = snapshot.weatherPrefs.toList(),
                musicGenres = snapshot.musicGenres.toList(),
                placeCategories = snapshot.placeCategories.toList(),
                moods = snapshot.moods.toList(),
                onboardingCompleted = snapshot.onboardingCompleted
            )
            val response = client.put("${baseUrlProvider()}/users/$userId/preferences") {
                header(HttpHeaders.ContentType, ContentType.Application.Json.toString())
                setBody(payload)
            }
            when (response.status.value) {
                200, 201 -> {
                    val dto: UserPreferencesResponse = response.body()
                    PreferencesResult.Success(dto.toSnapshot())
                }
                404 -> PreferencesResult.Error("User account not found")
                else -> PreferencesResult.Error("Failed to save preferences (${response.status.value})")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            PreferencesResult.Error(e.message ?: "Network error saving preferences")
        }
    }

    private fun UserPreferencesResponse.toSnapshot(): OnboardingPreferencesSnapshot =
        OnboardingPreferencesSnapshot(
            ageGroup = ageGroup,
            companions = companions.toSet(),
            weatherPrefs = weatherPrefs.toSet(),
            musicGenres = musicGenres.toSet(),
            placeCategories = placeCategories.toSet(),
            moods = moods.toSet(),
            onboardingCompleted = onboardingCompleted
        )


    suspend fun hydrateLocalPreferences(
        userId: String,
        onboardingPreferences: com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
    ): Boolean {
        return when (val result = getPreferences(userId)) {
            is PreferencesResult.Success -> {
                onboardingPreferences.applySnapshot(result.snapshot)
                result.snapshot.onboardingCompleted
            }
            is PreferencesResult.Error -> {
                onboardingPreferences.clear()
                false
            }
        }
    }
}