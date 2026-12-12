package com.emirgasic.forecastfm.feature.settings.edit_profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.ui.components.common.SectionTitle
import com.emirgasic.forecastfm.core.ui.components.editprofile.ProfilePhotoEditor
import com.emirgasic.forecastfm.core.ui.components.editprofile.ProfileTextField
import com.emirgasic.forecastfm.core.ui.components.map.LocationDropdown
import com.emirgasic.forecastfm.data.repository.ProfileRepository
import com.emirgasic.forecastfm.data.repository.UserRepository
import com.emirgasic.forecastfm.network.location.LocationApi
import com.emirgasic.forecastfm.network.profile.ProfileApi
import com.emirgasic.forecastfm.network.user.UserApi
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier,
    viewModel: EditProfileViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return EditProfileViewModel(
                    tokenManager = tokenManager,
                    profileRepository = ProfileRepository(ProfileApi()),
                    userRepository = UserRepository(UserApi()),
                    locationApi = LocationApi()
                ) as T
            }
        }
    )
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current
    val profileRepository = remember { ProfileRepository(ProfileApi()) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
        viewModel.loadLocations()
    }

    var expanded by rememberSaveable { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { pickedUri ->
            viewModel.uploadImage(
                imageUri = pickedUri.toString(),
                uploadImage = { userId, imageUri ->
                    profileRepository.uploadProfileImage(
                        userId = userId,
                        contentResolver = context.contentResolver,
                        imageUri = imageUri
                    )
                }
            )
        }
    }

    LaunchedEffect(state.savedMessage) {
        if (state.savedMessage != null) {
            delay(2000)
            viewModel.clearMessages()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = forecastColors.primary
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp)
            ) {
                item(key = "edit_profile_header") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "← Back",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = forecastColors.title,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(forecastColors.card)
                                    .clickable { navController.popBackStack() }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        SectionTitle(title = "Edit Profile")
                    }
                }

                item(key = "edit_profile_photo") {
                    ProfilePhotoEditor(
                        image = state.profileImageUrl,
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    )
                }

                item(key = "edit_profile_username") {
                    ProfileTextField(
                        title = "Username",
                        value = state.username,
                        onValueChange = { viewModel.updateUsername(it) },
                        placeholder = "Emir"
                    )
                }

                item(key = "edit_profile_bio") {
                    ProfileTextField(
                        title = "Bio",
                        value = state.bio,
                        onValueChange = { viewModel.updateBio(it) },
                        placeholder = "Coffee. Music. Sarajevo.",
                        singleLine = false,
                        height = 120.dp
                    )
                }

                item(key = "edit_profile_location") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SectionTitle(title = "Favorite Location")
                        LocationDropdown(
                            selectedLocation = state.favoriteLocation,
                            locations = state.locations,
                            expanded = expanded,
                            onExpandedChange = { expanded = it },
                            onLocationSelected = { selected ->
                                viewModel.updateLocation(selected)
                                expanded = false
                            }
                        )
                    }
                }

                item(key = "edit_profile_save") {
                    Button(
                        onClick = { viewModel.saveProfile() },
                        enabled = !state.isSaving,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = if (state.isSaving) "Saving..." else "Save Changes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                state.savedMessage?.let { msg ->
                    item(key = "edit_profile_saved") {
                        Text(
                            text = msg,
                            color = forecastColors.success,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                state.error?.let { err ->
                    item(key = "edit_profile_error") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = err,
                                color = forecastColors.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Button(
                                onClick = {
                                    viewModel.loadProfile()
                                    viewModel.loadLocations()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = forecastColors.primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }
    }
}