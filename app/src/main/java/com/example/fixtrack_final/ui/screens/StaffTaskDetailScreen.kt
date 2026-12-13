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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.Taupe
import com.example.fixtrack_final.viewmodel.RequestDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaffTaskDetailScreen(
    requestId: String,
    viewModel: RequestDetailViewModel,
    onNavigateBack: () -> Unit,
    onUpdateStatusClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(requestId) {
        viewModel.loadRequestById(requestId)
    }

    val task = uiState.request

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
        val isCompleted = task.status.equals("Completed", ignoreCase = true)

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
                        text = "‹ Task details",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Espresso,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$formattedId · ${task.title}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    ),
                    modifier = Modifier.weight(1f)
                )
                StaffStatusBadge(status = task.status)
            }

            // Issue Description Card
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Issue description",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyLarge.copy(color = DarkText)
                    )
                }
            }

            // Location & Resident Card
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Location & Resident",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )
                    Text(
                        text = "${task.property} · ${task.building} · Unit ${task.apartment}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Resident ID: ${task.residentId.take(8)}",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                    )
                }
            }

            // Category & Priority
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = "Category", style = MaterialTheme.typography.labelLarge.copy(color = MutedText))
                        Text(text = task.category, style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold))
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(text = "Priority", style = MaterialTheme.typography.labelLarge.copy(color = MutedText))
                        Text(text = task.priority, style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold))
                    }
                }
            }

            // If task is Completed, display completion details and read-only mode banner
            if (isCompleted) {
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Completion details",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                        )

                        task.completedAt?.let { timestamp ->
                            val formattedDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(timestamp))
                            Text(
                                text = "Completed on: $formattedDate",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                            )
                        }

                        if (!task.repairSummary.isNullOrBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = "Repair summary", style = MaterialTheme.typography.labelLarge.copy(color = MutedText))
                                Text(text = task.repairSummary, style = MaterialTheme.typography.bodyLarge.copy(color = DarkText))
                            }
                        }

                        if (!task.completionNotes.isNullOrBlank()) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = "Completion notes", style = MaterialTheme.typography.labelLarge.copy(color = MutedText))
                                Text(text = task.completionNotes, style = MaterialTheme.typography.bodyMedium.copy(color = DarkText))
                            }
                        }
                    }
                }

                Surface(
                    color = Taupe.copy(alpha = 0.4f),
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔒 Read-only · Completed Task Record",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = DarkText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            } else {
                PrimaryButton(
                    text = "Update task status",
                    onClick = { onUpdateStatusClick(task.requestId) }
                )
            }
        }
    }
}
