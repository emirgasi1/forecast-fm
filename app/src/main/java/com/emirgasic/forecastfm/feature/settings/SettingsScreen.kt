package com.emirgasic.forecastfm.feature.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.onboarding.OnboardingPreferences
import com.emirgasic.forecastfm.core.security.AdminConfig
import com.emirgasic.forecastfm.core.ui.components.settings.SettingsOptionCard
import com.emirgasic.forecastfm.core.ui.components.settings.SettingsSection
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors
import kotlinx.coroutines.launch

data class SavedAccountItem(
    val userId: String,
    val username: String,
    val email: String = "",
    val profileImageUrl: String = ""
)

@Composable
fun SettingsScreen(
    navController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier,
    savedAccounts: List<SavedAccountItem>? = null,
    onSwitchAccount: (SavedAccountItem) -> Unit = {},
    viewModel: SettingsViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val appContext = navController.context.applicationContext
                @Suppress("UNCHECKED_CAST")
                return SettingsViewModel(
                    tokenManager = tokenManager,
                    onboardingPreferences = OnboardingPreferences(appContext)
                ) as T
            }
        }
    )
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val onboardingPrefs = remember(context) { OnboardingPreferences(context.applicationContext) }

    val accountOptions by viewModel.accountOptions.collectAsState()
    val preferenceOptions by viewModel.preferenceOptions.collectAsState()
    val aboutOptions by viewModel.aboutOptions.collectAsState()
    val viewModelSavedAccounts by viewModel.savedAccounts.collectAsState()
    val accountsToDisplay = savedAccounts ?: viewModelSavedAccounts

    var showAdminPin by remember { mutableStateOf(false) }
    var showSwitchAccountDialog by remember { mutableStateOf(false) }

    val forecastColors = LocalForecastColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalAlignment = Alignment.Start,
            contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp)
        ) {
            item(key = "settings_title") {
                Text(
                    text = "Settings",
                    color = forecastColors.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            item(key = "settings_account") {
                SettingsSection(title = "Account") {
                    accountOptions.forEach { option ->
                        SettingsOptionCard(
                            title = option.title,
                            onClick = {
                                option.route?.let { route ->
                                    navController.navigate(route)
                                }
                            }
                        )
                    }
                }
            }

            item(key = "settings_preferences") {
                SettingsSection(title = "Preferences") {
                    preferenceOptions.forEach { option ->
                        SettingsOptionCard(
                            title = option.title,
                            onClick = {
                                option.route?.let { route ->
                                    navController.navigate(route)
                                }
                            }
                        )
                    }

                    SettingsOptionCard(
                        title = "Admin",
                        onClick = { showAdminPin = true }
                    )
                }
            }

            item(key = "settings_about") {
                SettingsSection(title = "About") {
                    aboutOptions.forEach { option ->
                        SettingsOptionCard(
                            title = option.title,
                            onClick = {
                                option.route?.let { route ->
                                    navController.navigate(route)
                                }
                            }
                        )
                    }
                }
            }

            item(key = "settings_session_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showSwitchAccountDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, forecastColors.border),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = forecastColors.card,
                            contentColor = forecastColors.title
                        )
                    ) {
                        Text(
                            text = "Switch Account",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            viewModel.logout()
                            navController.navigate(Routes.Login) {
                                popUpTo(Routes.Main) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.error,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Logout",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        if (showSwitchAccountDialog) {
            AlertDialog(
                onDismissRequest = { showSwitchAccountDialog = false },
                containerColor = forecastColors.card,
                title = {
                    Text(
                        text = "Switch Account",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = forecastColors.title
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (accountsToDisplay.isEmpty()) {
                            Text(
                                text = "No other saved accounts yet. Sign in to another account to add it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = forecastColors.muted
                            )
                        } else {
                            accountsToDisplay.forEach { account ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = forecastColors.surface,
                                    border = BorderStroke(1.dp, forecastColors.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showSwitchAccountDialog = false
                                            onSwitchAccount(account)
                                            viewModel.switchAccount(account.userId) {
                                                coroutineScope.launch {
                                                    val targetRoute = if (onboardingPrefs.isCompleted()) {
                                                        Routes.Main
                                                    } else {
                                                        Routes.Onboarding
                                                    }
                                                    navController.navigate(targetRoute) {
                                                        popUpTo(Routes.Main) { inclusive = true }
                                                        launchSingleTop = true
                                                    }
                                                }
                                            }
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AsyncImage(
                                            model = account.profileImageUrl.ifBlank { null },
                                            contentDescription = "${account.username} avatar",
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop,
                                            error = painterResource(R.drawable.ic_nav_profile_solid)
                                        )

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "@${account.username}",
                                                style = MaterialTheme.typography.bodyLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                color = forecastColors.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (account.email.isNotBlank()) {
                                                Text(
                                                    text = account.email,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = forecastColors.muted,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showSwitchAccountDialog = false
                            navController.navigate(Routes.Login)
                        }
                    ) {
                        Text(
                            text = "Add Account",
                            color = forecastColors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSwitchAccountDialog = false }) {
                        Text(
                            text = "Cancel",
                            color = forecastColors.muted
                        )
                    }
                }
            )
        }

        if (showAdminPin) {
            AdminPinDialog(
                onDismiss = { showAdminPin = false },
                onSubmit = { entered ->
                    if (entered == AdminConfig.PIN) {
                        navController.navigate(Routes.Admin)
                        true
                    } else {
                        false
                    }
                }
            )
        }
    }
}