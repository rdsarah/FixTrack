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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.Beige
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Mocha
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.Taupe
import com.example.fixtrack_final.viewmodel.StaffDashboardViewModel

@Composable
fun StaffDashboardScreen(
    viewModel: StaffDashboardViewModel,
    onViewAllTasksClick: () -> Unit,
    onTaskClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Espresso)
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Dashboard",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Hello, ${uiState.staffName}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = DarkText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "${uiState.propertyName} · 02 Dec 2026",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        count = uiState.assignedTasksCount,
                        label = "Assigned tasks",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = uiState.pendingTasksCount,
                        label = "Pending tasks",
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        count = uiState.inProgressCount,
                        label = "In progress",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = uiState.completedCount,
                        label = "Completed",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent assignments",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
                TextButton(onClick = onViewAllTasksClick) {
                    Text(
                        text = "View all",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Mocha,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }

        items(uiState.recentTasks) { task ->
            StaffTaskCardItem(
                task = task,
                onClick = { onTaskClick(task.requestId) }
            )
        }

        item {
            PrimaryButton(
                text = "View all assigned tasks",
                onClick = onViewAllTasksClick
            )
        }
    }
}

@Composable
private fun MetricBox(
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    FixTrackCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Espresso,
                    fontSize = 26.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
            )
        }
    }
}

@Composable
fun StaffTaskCardItem(
    task: MaintenanceRequestEntity,
    onClick: () -> Unit
) {
    val formattedId = if (task.requestId.length > 8) "FT-${task.requestId.take(4).uppercase()}" else "FT-${task.requestId}"

    FixTrackCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$formattedId · ${task.priority} priority",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Mocha,
                        fontWeight = FontWeight.Bold
                    )
                )
                StaffStatusBadge(status = task.status)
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
                style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
            )
        }
    }
}

@Composable
fun StaffStatusBadge(status: String) {
    val (backgroundColor, textColor) = when (status.uppercase(java.util.Locale.getDefault())) {
        "PENDING ACKNOWLEDGMENT", "SUBMITTED" -> Beige to Espresso
        "IN_PROGRESS", "IN PROGRESS", "ASSIGNED" -> Taupe to DarkText
        "ON_HOLD", "ON HOLD" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        "COMPLETED" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        else -> Taupe to DarkText
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                color = textColor,
                fontSize = 11.sp
            )
        )
    }
}
