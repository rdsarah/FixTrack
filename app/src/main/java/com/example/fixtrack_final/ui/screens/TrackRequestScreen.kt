package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.OutlinedPrimaryButton
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.components.SecondaryButton
import com.example.fixtrack_final.ui.theme.Beige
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
fun TrackRequestScreen(
    requestId: String,
    viewModel: RequestDetailViewModel,
    onNavigateBack: () -> Unit,
    onViewDetailsClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(requestId) {
        viewModel.loadRequestById(requestId)
    }

    val request = uiState.request

    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ivory),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = Espresso)
        }
        return
    }

    if (request == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Ivory)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Request Not Found",
                style = MaterialTheme.typography.titleLarge.copy(color = Espresso)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedPrimaryButton(
                text = "Go Back",
                onClick = onNavigateBack
            )
        }
        return
    }

    val formattedId = if (request.requestId.length > 8) "FT-${request.requestId.take(4).uppercase()}" else "FT-${request.requestId}"
    val isCancelled = request.status.equals("Cancelled", ignoreCase = true)

    if (isCancelled) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Ivory)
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
                        text = "‹ Track request",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Espresso,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Text(
                text = "$formattedId · ${request.title}",
                style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
            )

            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatusBadge(status = "Cancelled")

                    Text(
                        text = "This maintenance request has been cancelled.",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    )

                    val formattedDate = SimpleDateFormat("dd MMM yyyy • hh:mm a", Locale.getDefault()).format(Date(request.updatedAt))
                    Text(
                        text = "Cancellation Date: $formattedDate",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                    )

                    Text(
                        text = "No further work will be performed on this issue. You can view the full details in read-only mode.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                }
            }

            PrimaryButton(
                text = "View request details",
                onClick = { onViewDetailsClick(request.requestId) }
            )

            SecondaryButton(
                text = "Return to requests list",
                onClick = onNavigateBack
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Top Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) {
                Text(
                    text = "‹ Track request",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Text(
            text = "$formattedId · ${request.title}",
            style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold)
        )

        Text(
            text = "${request.status} · Updated 15 Nov, 9:00 AM",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
        )

        FixTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TimelineStepItem(
                    stepNumber = "1",
                    stepTitle = "Submitted",
                    stepTime = "14 Nov 2026 · 9:10 AM",
                    stepDesc = "Request received.",
                    isCompleted = true,
                    isCurrent = false
                )

                TimelineStepItem(
                    stepNumber = "2",
                    stepTitle = "Reviewed",
                    stepTime = "14 Nov 2026 · 10:00 AM",
                    stepDesc = "Approved by the property manager.",
                    isCompleted = true,
                    isCurrent = false
                )

                TimelineStepItem(
                    stepNumber = "3",
                    stepTitle = "Assigned",
                    stepTime = "14 Nov 2026 · 11:30 AM",
                    stepDesc = "Jordan Lee assigned to your request.",
                    isCompleted = true,
                    isCurrent = false
                )

                TimelineStepItem(
                    stepNumber = "4",
                    stepTitle = "Work in progress",
                    stepTime = "15 Nov 2026 · 9:00 AM",
                    stepDesc = "Technician is repairing the sink pipe.",
                    isCompleted = false,
                    isCurrent = true
                )

                TimelineStepItem(
                    stepNumber = "5",
                    stepTitle = "Completion",
                    stepTime = "Pending",
                    stepDesc = "Completion date and repair summary will appear here when work is finished.",
                    isCompleted = false,
                    isCurrent = false
                )
            }
        }

        SecondaryButton(
            text = "View request details",
            onClick = { onViewDetailsClick(request.requestId) }
        )
    }
}

@Composable
private fun TimelineStepItem(
    stepNumber: String,
    stepTitle: String,
    stepTime: String,
    stepDesc: String,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        val badgeColor = when {
            isCompleted -> Espresso
            isCurrent -> Beige
            else -> Taupe.copy(alpha = 0.4f)
        }
        val badgeTextColor = when {
            isCompleted -> Color.White
            isCurrent -> Espresso
            else -> DarkText
        }

        Surface(
            color = badgeColor,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = stepNumber,
                color = badgeTextColor,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isCurrent) "$stepTitle · Current" else stepTitle,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                        color = DarkText
                    )
                )
            }

            Text(
                text = stepTime,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
            )

            Text(
                text = stepDesc,
                style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
            )
        }
    }
}
