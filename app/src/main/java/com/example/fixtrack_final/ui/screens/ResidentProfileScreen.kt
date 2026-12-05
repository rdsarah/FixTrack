package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.components.SecondaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.AuthViewModel
import com.example.fixtrack_final.viewmodel.DashboardViewModel
import kotlinx.coroutines.launch

@Composable
fun ResidentProfileScreen(
    dashboardViewModel: DashboardViewModel,
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val uiState by dashboardViewModel.uiState.collectAsState()
    val resident = uiState.resident
    var showEditDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    if (showEditDialog) {
        var editableName by remember(resident) { mutableStateOf(resident?.fullName ?: "") }
        var editablePhone by remember(resident) { mutableStateOf(resident?.phoneNumber ?: "") }
        var editError by remember { mutableStateOf<String?>(null) }
        var isSaving by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            containerColor = Ivory,
            title = {
                Text(
                    text = "Edit Profile",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    editError?.let { err ->
                        Text(
                            text = err,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    FixTrackTextField(
                        value = editableName,
                        onValueChange = { editableName = it; editError = null },
                        label = "Full Name"
                    )

                    FixTrackTextField(
                        value = editablePhone,
                        onValueChange = { editablePhone = it; editError = null },
                        label = "Phone Number"
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Email Address (Read-only)",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                        )
                        Text(
                            text = resident?.email ?: "-",
                            style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, fontWeight = FontWeight.SemiBold)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Property Location (Read-only)",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                        )
                        Text(
                            text = if (resident?.propertyId.isNullOrEmpty()) "Maple Court · Building A · Apt 204" else "Green Valley Apartments · Building A · Apt A-101",
                            style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = if (isSaving) "Saving..." else "Save Changes",
                    onClick = {
                        coroutineScope.launch {
                            isSaving = true
                            val res = dashboardViewModel.updateResidentProfile(editableName, editablePhone)
                            isSaving = false
                            if (res.isSuccess) {
                                showEditDialog = false
                            } else {
                                editError = res.exceptionOrNull()?.message ?: "Failed to save changes."
                            }
                        }
                    },
                    enabled = !isSaving
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Cancel",
                    onClick = { showEditDialog = false }
                )
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = "My profile",
                style = MaterialTheme.typography.displayLarge.copy(
                    color = Espresso,
                    fontWeight = FontWeight.Bold
                )
            )

            Text(
                text = resident?.fullName ?: "Alex Morgan",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = DarkText,
                    fontWeight = FontWeight.Bold
                )
            )

            Text(
                text = "Resident · ${if (resident?.propertyId.isNullOrEmpty()) "Maple Court" else "Green Valley Apartments"}",
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
            )

            // Personal Information Card
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Personal information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )

                    ProfileItem(label = "Full name", value = resident?.fullName ?: "Alex Morgan")
                    ProfileItem(label = "Email", value = resident?.email ?: "alex.morgan@example.com")
                    ProfileItem(label = "Phone number", value = resident?.phoneNumber ?: "+1 (202) 555-0148")
                }
            }

            // Property Information Card
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Property information",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )

                    ProfileItem(
                        label = "Property",
                        value = if (resident?.propertyId.isNullOrEmpty()) "Maple Court" else "Green Valley Apartments"
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProfileItem(label = "Building", value = "A")
                        ProfileItem(label = "Floor", value = "2")
                        ProfileItem(label = "Apartment", value = "204")
                    }
                }
            }

            // Secondary Action: Edit Profile
            SecondaryButton(
                text = "Edit profile",
                onClick = { showEditDialog = true }
            )
        }

        // Primary Action: Log Out
        PrimaryButton(
            text = "Log out",
            onClick = {
                authViewModel.logout()
                onLogout()
            },
            modifier = Modifier.padding(top = 24.dp)
        )
    }
}

@Composable
private fun ProfileItem(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(color = DarkText, fontWeight = FontWeight.SemiBold)
        )
    }
}
