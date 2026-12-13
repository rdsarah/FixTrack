package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.Mocha
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.StaffHistoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StaffTaskHistoryScreen(
    viewModel: StaffHistoryViewModel,
    onTaskClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = Ivory
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Completed work records",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "History of completed repairs · newest first",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }

            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Espresso)
                }
            } else if (uiState.completedTasks.isEmpty()) {
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📜",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "No Completed Tasks Yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        )
                        Text(
                            text = "Tasks you finish will appear here.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.completedTasks) { task ->
                        StaffCompletedTaskCardItem(
                            task = task,
                            onClick = { onTaskClick(task.requestId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StaffCompletedTaskCardItem(
    task: MaintenanceRequestEntity,
    onClick: () -> Unit
) {
    val formattedId = if (task.requestId.length > 8) "FT-${task.requestId.take(4).uppercase()}" else "FT-${task.requestId}"
    val completionTimestamp = task.completedAt ?: task.updatedAt
    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(completionTimestamp))

    FixTrackCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$formattedId · Completed",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Mocha,
                        fontWeight = FontWeight.Bold
                    )
                )
                StaffStatusBadge(status = "Completed")
            }

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            )

            Text(
                text = "${task.building} · Unit ${task.apartment} · ${task.category}",
                style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
            )

            Text(
                text = "Completed on: $formattedDate",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
            )

            if (!task.repairSummary.isNullOrBlank()) {
                Text(
                    text = "Summary: ${task.repairSummary}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Espresso, fontWeight = FontWeight.Medium)
                )
            } else if (!task.completionNotes.isNullOrBlank()) {
                Text(
                    text = "Notes: ${task.completionNotes}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = Espresso, fontWeight = FontWeight.Medium)
                )
            }
        }
    }
}
