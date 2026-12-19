package com.emirgasic.forecastfm.feature.auth.register

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.datastore.TokenManager
import com.emirgasic.forecastfm.core.navigation.Routes
import com.emirgasic.forecastfm.core.ui.components.auth.AuthButton
import com.emirgasic.forecastfm.core.ui.components.auth.EmailField
import com.emirgasic.forecastfm.core.ui.components.auth.PasswordField
import com.emirgasic.forecastfm.data.repository.AuthRepository
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun RegisterScreen(
    navController: NavController,
    tokenManager: TokenManager,
    modifier: Modifier = Modifier
) {
    val forecastColors = LocalForecastColors.current
    val useWhiteLogo = forecastColors.background.luminance() < 0.25f

    val registerViewModel: RegisterViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return RegisterViewModel(
                    tokenManager = tokenManager,
                    authRepository = AuthRepository(),
                    onRegisterSuccess = {
                        navController.navigate(Routes.Onboarding) {
                            popUpTo(Routes.Register) { inclusive = true }
                        }
                    }
                ) as T
            }
        }
    )

    val username by registerViewModel.username.collectAsState()
    val email by registerViewModel.email.collectAsState()
    val password by registerViewModel.password.collectAsState()
    val confirmPassword by registerViewModel.confirmPassword.collectAsState()
    val checkMark by registerViewModel.checkMark.collectAsState()
    val isLoading by registerViewModel.isLoading.collectAsState()
    val errorMessage by registerViewModel.errorMessage.collectAsState()

    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 24.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.logo),
                contentDescription = "Logo",
                colorFilter = if (useWhiteLogo) ColorFilter.tint(Color.White) else null,
                modifier = Modifier.size(210.dp)
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(320.dp)
            ) {
                Text(
                    text = "Create Account",
                    color = forecastColors.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Join the Bascarsija vibe today",
                    color = forecastColors.body,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.width(320.dp)
            ) {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage.orEmpty(),
                        color = forecastColors.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Username",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { registerViewModel.updateUsername(it) },
                        placeholder = {
                            Text(
                                text = "User78",
                                color = forecastColors.muted
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        enabled = !isLoading,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = forecastColors.card,
                            unfocusedContainerColor = forecastColors.card,
                            focusedBorderColor = forecastColors.primary,
                            unfocusedBorderColor = forecastColors.border,
                            focusedTextColor = forecastColors.title,
                            unfocusedTextColor = forecastColors.title,
                            cursorColor = forecastColors.primary
                        )
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Email",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    EmailField(
                        email = email,
                        onEmailChange = { registerViewModel.updateEmail(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Password",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    PasswordField(
                        password = password,
                        onPasswordChange = { registerViewModel.updatePassword(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Confirm Password",
                        color = forecastColors.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                    PasswordField(
                        password = confirmPassword,
                        onPasswordChange = { registerViewModel.updateConfirmPassword(it) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checkMark,
                        onCheckedChange = { registerViewModel.updateCheckMark(it) },
                        enabled = !isLoading,
                        colors = CheckboxDefaults.colors(
                            checkedColor = forecastColors.primary,
                            uncheckedColor = forecastColors.muted,
                            checkmarkColor = Color.White
                        )
                    )
                    Text(
                        text = "I Agree to the Terms & Privacy",
                        modifier = Modifier.padding(start = 6.dp),
                        color = forecastColors.body,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                AuthButton(
                    text = if (isLoading) "Creating Account..." else "Create Account",
                    onClick = {
                        if (!isLoading) registerViewModel.register()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = forecastColors.border
                    )
                    Text(
                        text = "OR",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = forecastColors.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    HorizontalDivider(
                        modifier = Modifier.weight(1f),
                        color = forecastColors.border
                    )
                }

                Text(
                    text = "Continue with Google",
                    color = forecastColors.body,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Log In",
                    color = forecastColors.primary,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.clickable {
                        navController.navigate(Routes.Login)
                    }
                )
            }
        }
    }
}