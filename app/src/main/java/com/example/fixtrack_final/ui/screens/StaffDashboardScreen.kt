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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        // Welcome Header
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
                    text = "Here's your maintenance overview.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }
        }

        // Workload Statistics Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MetricBox(
                        count = uiState.totalAssignedCount,
                        label = "Total assigned",
                        modifier = Modifier.weight(1f)
                    )
                    MetricBox(
                        count = uiState.pendingTasksCount,
                        label = "Pending",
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
                        count = uiState.onHoldCount,
                        label = "On hold",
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

        // Recent Activity Previews (Max 3 records)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Recent activity",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    )
                    Text(
                        text = "Last 3 updated tasks",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                    )
                }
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

        if (uiState.recentActivity.isEmpty()) {
            item {
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No recent task activity",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                        )
                    }
                }
            }
        } else {
            items(uiState.recentActivity) { task ->
                RecentActivityPreviewItem(
                    task = task,
                    onClick = { onTaskClick(task.requestId) }
                )
            }
        }

        // Quick Access Button to view active tasks
        item {
            PrimaryButton(
                text = "View all active tasks",
                onClick = onViewAllTasksClick,
                modifier = Modifier.padding(top = 8.dp)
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
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Espresso,
                    fontSize = 24.sp
                )
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText, fontSize = 11.sp)
            )
        }
    }
}

@Composable
fun RecentActivityPreviewItem(
    task: MaintenanceRequestEntity,
    onClick: () -> Unit
) {
    val formattedId = if (task.requestId.length > 8) "FT-${task.requestId.take(4).uppercase()}" else "FT-${task.requestId}"
    val formattedDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(task.updatedAt))

    FixTrackCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formattedId,
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = Mocha,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "· $formattedDate",
                        style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                    )
                }

                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        fontSize = 15.sp
                    )
                )

                Text(
                    text = "${task.building} · Unit ${task.apartment}",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                )
            }

            StaffStatusBadge(status = task.status)
        }
    }
}

@Composable
fun StaffStatusBadge(status: String) {
    val (backgroundColor, textColor) = when (status.uppercase(Locale.getDefault())) {
        "PENDING ACKNOWLEDGMENT", "SUBMITTED", "PENDING" -> Beige to Espresso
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
