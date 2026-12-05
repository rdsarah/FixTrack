package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.Mocha
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onNavigateToStaffLogin: () -> Unit = {},
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onLoginSuccess()
            viewModel.resetState()
        }
    }

    Scaffold(
        containerColor = Ivory
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Header
                Text(
                    text = "FixTrack",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "Maintenance made simple.",
                    style = MaterialTheme.typography.titleMedium.copy(color = Mocha, fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
                )

                // Login Form Card
                FixTrackCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Welcome back",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        )
                        Text(
                            text = "Sign in to manage your home's repairs.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                        )

                        // Error Banner
                        uiState.errorMessage?.let { errorMsg ->
                            Text(
                                text = errorMsg,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // Info Banner
                        uiState.infoMessage?.let { infoMsg ->
                            Text(
                                text = infoMsg,
                                color = Mocha,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        // Email Field
                        FixTrackTextField(
                            value = uiState.email,
                            onValueChange = { viewModel.onEmailChange(it) },
                            label = "Email",
                            placeholder = "you@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        // Password Field
                        FixTrackTextField(
                            value = uiState.password,
                            onValueChange = { viewModel.onPasswordChange(it) },
                            label = "Password",
                            placeholder = "Enter your password",
                            visualTransformation = if (uiState.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                Text(
                                    text = if (uiState.isPasswordVisible) "Hide" else "Show",
                                    color = Espresso,
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier
                                        .clickable { viewModel.togglePasswordVisibility() }
                                        .padding(horizontal = 8.dp)
                                )
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )

                        // Forgot Password Link
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                text = "Forgot password?",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Mocha,
                                    fontWeight = FontWeight.Medium
                                ),
                                modifier = Modifier.clickable { viewModel.onForgotPasswordClick() }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Submit Button / Loading
                        if (uiState.isLoading) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Espresso)
                            }
                        } else {
                            PrimaryButton(
                                text = "Sign in",
                                onClick = { viewModel.login() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Register Link
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "New to FixTrack? ",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                    TextButton(onClick = onNavigateToRegister) {
                        Text(
                            text = "Create account",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Espresso,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Maintenance staff? ",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                    TextButton(onClick = onNavigateToStaffLogin) {
                        Text(
                            text = "Staff Portal",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Espresso,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "For residents of participating properties.",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                )
            }
        }
    }
}
