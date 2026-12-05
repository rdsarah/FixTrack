package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.example.fixtrack_final.ui.theme.EspressoBrown
import com.example.fixtrack_final.ui.theme.IvoryBackground
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.WarmMocha
import com.example.fixtrack_final.viewmodel.AuthViewModel

@Composable
fun ResidentDashboardScreen(
    authViewModel: AuthViewModel,
    onLogout: () -> Unit
) {
    val currentUserEmail by authViewModel.currentUserEmail.collectAsState()

    Scaffold(
        containerColor = IvoryBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Dashboard Header
                Text(
                    text = "FixTrack Dashboard",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = EspressoBrown,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "Welcome back, Resident!",
                    style = MaterialTheme.typography.titleLarge.copy(color = DarkText)
                )

                // Account Info Card
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Active Session Info",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EspressoBrown
                            )
                        )
                        Text(
                            text = "Logged in as: ${currentUserEmail ?: "Resident"}",
                            style = MaterialTheme.typography.bodyLarge.copy(color = DarkText)
                        )
                        Text(
                            text = "Status: Authenticated Session Active",
                            style = MaterialTheme.typography.bodyMedium.copy(color = WarmMocha)
                        )
                    }
                }

                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Maintenance Request Portal",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = EspressoBrown
                            )
                        )
                        Text(
                            text = "Local database active. Session verified via DataStore.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                        )
                    }
                }
            }

            // Logout Button
            PrimaryButton(
                text = "Sign Out",
                onClick = {
                    authViewModel.logout()
                    onLogout()
                }
            )
        }
    }
}
