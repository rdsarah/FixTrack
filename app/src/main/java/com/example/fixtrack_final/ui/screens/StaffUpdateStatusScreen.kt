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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.viewmodel.RequestDetailViewModel

@Composable
fun StaffUpdateStatusScreen(
    requestId: String,
    viewModel: RequestDetailViewModel,
    onNavigateBack: () -> Unit,
    onProceedToComplete: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(requestId) {
        viewModel.loadRequestById(requestId)
    }

    val task = uiState.request
    var onHoldReason by remember { mutableStateOf("Awaiting replacement tap cartridge") }
    var nextActionDate by remember { mutableStateOf("03 Dec 2026") }

    Scaffold(
        containerColor = Ivory
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Espresso)
            }
            return@Scaffold
        }

        if (task == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Task Not Found",
                    style = MaterialTheme.typography.titleLarge.copy(color = Espresso)
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
            return@Scaffold
        }

        val formattedId = if (task.requestId.length > 8) "FT-${task.requestId.take(4).uppercase()}" else "FT-${task.requestId}"

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onNavigateBack) {
                    Text(
                        text = "‹ Update task status",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Espresso,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Text(
                text = "$formattedId · ${task.title}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = DarkText)
            )

            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "1. Acknowledge assignment",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Espresso)
                    )
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Acknowledge assignment", color = Espresso)
                    }
                }
            }

            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "2. Start work",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Espresso)
                    )
                    OutlinedButton(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Start work", color = Espresso)
                    }
                }
            }

            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "3. Pause only if needed (On Hold)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Espresso)
                    )

                    FixTrackTextField(
                        value = onHoldReason,
                        onValueChange = { onHoldReason = it },
                        label = "On Hold reason",
                        placeholder = "e.g., Awaiting replacement parts"
                    )

                    FixTrackTextField(
                        value = nextActionDate,
                        onValueChange = { nextActionDate = it },
                        label = "Next-action date",
                        placeholder = "DD MMM YYYY"
                    )

                    PrimaryButton(
                        text = "Save On Hold reason & date",
                        onClick = {}
                    )
                }
            }

            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "4. Complete task",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Espresso)
                    )
                    PrimaryButton(
                        text = "Proceed to Complete Task",
                        onClick = { onProceedToComplete(task.requestId) }
                    )
                }
            }
        }
    }
}
