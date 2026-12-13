package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.AuthViewModel

@Composable
fun StaffProfileScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val currentUserId by authViewModel.currentUserId.collectAsState()
    val currentUserEmail by authViewModel.currentUserEmail.collectAsState()

    Scaffold(
        containerColor = Ivory
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Staff profile",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "Alex Morgan",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = DarkText,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "Maintenance technician · Staff ID ${currentUserId?.take(8) ?: "ST-014"}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )

                // Personal Info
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

                        ProfileItem(label = "Full name", value = "Alex Morgan")
                        ProfileItem(label = "Email", value = currentUserEmail ?: "staff@fixtrack.com")
                        ProfileItem(label = "Role", value = "Maintenance Staff")
                    }
                }

                // Assigned Property
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Assigned property",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                        )

                        ProfileItem(label = "Property", value = "Oakwood Apartments")
                        ProfileItem(label = "Assigned zones", value = "Blocks A, B and C")
                    }
                }
            }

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
