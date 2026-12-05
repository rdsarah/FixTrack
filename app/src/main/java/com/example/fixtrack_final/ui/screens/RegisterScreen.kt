package com.example.fixtrack_final.ui.screens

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
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackDropdownField
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateToLogin: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            viewModel.resetSuccess()
            onNavigateToLogin()
        }
    }

    Scaffold(
        containerColor = Ivory
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Top Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onNavigateToLogin) {
                        Text(
                            text = "‹ Create account",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Espresso,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Form Card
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
                            text = "Create your resident account",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        )

                        Text(
                            text = "Use the email linked to your property.",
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

                        // Full Name
                        FixTrackTextField(
                            value = uiState.fullName,
                            onValueChange = { viewModel.onFullNameChange(it) },
                            label = "Full name",
                            placeholder = "Enter your full name"
                        )

                        // Email
                        FixTrackTextField(
                            value = uiState.email,
                            onValueChange = { viewModel.onEmailChange(it) },
                            label = "Email",
                            placeholder = "you@example.com",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        // Phone Number
                        FixTrackTextField(
                            value = uiState.phoneNumber,
                            onValueChange = { viewModel.onPhoneChange(it) },
                            label = "Phone number",
                            placeholder = "Enter your phone number",
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        // Password
                        FixTrackTextField(
                            value = uiState.password,
                            onValueChange = { viewModel.onPasswordChange(it) },
                            label = "Password",
                            placeholder = "Create a password (use at least 8 characters)",
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )

                        // Confirm Password
                        FixTrackTextField(
                            value = uiState.confirmPassword,
                            onValueChange = { viewModel.onConfirmPasswordChange(it) },
                            label = "Confirm password",
                            placeholder = "Re-enter your password",
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                        )

                        Text(
                            text = "Property Location",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            ),
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        // Property Selection
                        FixTrackDropdownField(
                            value = uiState.selectedProperty?.name ?: "",
                            onValueChange = { selectedName ->
                                uiState.propertiesList.find { it.name == selectedName }?.let {
                                    viewModel.onPropertySelected(it)
                                }
                            },
                            label = "Property",
                            options = uiState.propertiesList.map { it.name },
                            placeholder = "Select Property"
                        )

                        // Building Selection
                        FixTrackDropdownField(
                            value = uiState.selectedBuilding?.name ?: "",
                            onValueChange = { selectedName ->
                                uiState.buildingsList.find { it.name == selectedName }?.let {
                                    viewModel.onBuildingSelected(it)
                                }
                            },
                            label = "Building",
                            options = uiState.buildingsList.map { it.name },
                            enabled = uiState.selectedProperty != null,
                            placeholder = if (uiState.selectedProperty == null) "Select Property First" else "Select Building"
                        )

                        // Floor Selection
                        FixTrackDropdownField(
                            value = uiState.selectedFloor?.floorNumber ?: "",
                            onValueChange = { selectedNum ->
                                uiState.floorsList.find { it.floorNumber == selectedNum }?.let {
                                    viewModel.onFloorSelected(it)
                                }
                            },
                            label = "Floor",
                            options = uiState.floorsList.map { it.floorNumber },
                            enabled = uiState.selectedBuilding != null,
                            placeholder = if (uiState.selectedBuilding == null) "Select Building First" else "Select Floor"
                        )

                        // Apartment Selection
                        FixTrackDropdownField(
                            value = uiState.selectedApartment?.unitNumber ?: "",
                            onValueChange = { selectedUnit ->
                                uiState.apartmentsList.find { it.unitNumber == selectedUnit }?.let {
                                    viewModel.onApartmentSelected(it)
                                }
                            },
                            label = "Apartment Unit",
                            options = uiState.apartmentsList.map { it.unitNumber },
                            enabled = uiState.selectedFloor != null,
                            placeholder = if (uiState.selectedFloor == null) "Select Floor First" else "Select Apartment Unit"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Submit Button / Progress Indicator
                        if (uiState.isLoading) {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Espresso)
                            }
                        } else {
                            PrimaryButton(
                                text = "Register",
                                onClick = { viewModel.registerResident() }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Back to Login Link
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account? ",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                    TextButton(onClick = onNavigateToLogin) {
                        Text(
                            text = "Sign in",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Espresso,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }
    }
}
