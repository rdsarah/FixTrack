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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.OutlinedPrimaryButton
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.components.SecondaryButton
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.viewmodel.RequestDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RequestDetailScreen(
    requestId: String,
    viewModel: RequestDetailViewModel,
    onNavigateBack: () -> Unit,
    onTrackRequestClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(requestId) {
        viewModel.loadRequestById(requestId)
    }

    val request = uiState.request
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    var showCancelDialog by remember { mutableStateOf(false) }
    var showApprovalNoticeDialog by remember { mutableStateOf(false) }
    var cancelReason by remember { mutableStateOf("") }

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

    val statusUpper = request.status.uppercase(Locale.getDefault())
    val isCancelled = statusUpper == "CANCELLED"
    val isCompleted = statusUpper == "COMPLETED"
    val isActive = !isCancelled && !isCompleted

    val canDirectlyCancel = isActive && statusUpper in listOf("SUBMITTED", "PENDING", "UNDER REVIEW", "UNDER_REVIEW")
    val requiresApproval = isActive && statusUpper in listOf("ASSIGNED", "IN_PROGRESS", "IN PROGRESS", "ON_HOLD", "ON HOLD")

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            containerColor = Ivory,
            title = {
                Text(
                    text = "Cancel Request",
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
                    Text(
                        text = "Are you sure you want to cancel this maintenance request? The request status will be updated to Cancelled.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )

                    FixTrackTextField(
                        value = cancelReason,
                        onValueChange = { cancelReason = it },
                        label = "Reason for cancellation (optional)",
                        placeholder = "e.g., Issue resolved or reported by mistake"
                    )
                }
            },
            confirmButton = {
                PrimaryButton(
                    text = "Confirm Cancellation",
                    onClick = {
                        viewModel.cancelRequest(cancelReason) {
                            showCancelDialog = false
                        }
                    }
                )
            },
            dismissButton = {
                SecondaryButton(
                    text = "Keep Request",
                    onClick = { showCancelDialog = false }
                )
            }
        )
    }

    if (showApprovalNoticeDialog) {
        AlertDialog(
            onDismissRequest = { showApprovalNoticeDialog = false },
            containerColor = Ivory,
            title = {
                Text(
                    text = "Manager Approval Required",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                )
            },
            text = {
                Text(
                    text = "This repair has already been assigned to maintenance staff or is currently in progress. To request cancellation, please contact your property manager directly.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                )
            },
            confirmButton = {
                PrimaryButton(
                    text = "Got It",
                    onClick = { showApprovalNoticeDialog = false }
                )
            }
        )
    }

    val formattedDate = dateFormat.format(Date(request.createdAt))
    val formattedId = if (request.requestId.length > 8) "FT-${request.requestId.take(4).uppercase()}" else "FT-${request.requestId}"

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
                    text = "‹ Request details",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Text(
            text = "$formattedId · Submitted $formattedDate",
            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
        )

        Text(
            text = request.title,
            style = MaterialTheme.typography.displayLarge.copy(
                color = DarkText,
                fontWeight = FontWeight.Bold
            )
        )

        // Current Status Card
        FixTrackCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Current status",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )
                )
                StatusBadge(status = request.status)
            }
        }

        // Cancelled Notice Card if Cancelled
        if (isCancelled) {
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "🚫 Request Cancelled",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                    )
                    Text(
                        text = "This maintenance request was cancelled on ${dateFormat.format(Date(request.updatedAt))}. It remains saved in your request history for your records.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                }
            }
        }

        // Description Card
        FixTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Description",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                )
                Text(
                    text = request.description,
                    style = MaterialTheme.typography.bodyLarge.copy(color = DarkText)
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
                    Text(text = request.category, style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold))
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(text = "Priority", style = MaterialTheme.typography.labelLarge.copy(color = MutedText))
                    Text(text = request.priority, style = MaterialTheme.typography.titleMedium.copy(color = DarkText, fontWeight = FontWeight.Bold))
                }
            }
        }

        // Location Card
        FixTrackCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Location",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                )
                Text(
                    text = "${request.property} · ${request.building}",
                    style = MaterialTheme.typography.bodyLarge.copy(color = DarkText, fontWeight = FontWeight.Medium)
                )
                Text(
                    text = "${request.floor} · Apartment ${if (request.apartment.isBlank() || request.apartment == "Common Area") "Common Area" else request.apartment}",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }
        }

        // Photo Evidence
        if (!request.photoUri.isNullOrEmpty()) {
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Attached photos · 1",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )
                    Text(
                        text = "📷 [ Attached photo ] Pipe beneath kitchen sink",
                        style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
                    )
                }
            }
        }

        // Assigned Staff Card if assigned and not cancelled
        if (!request.assignedStaffId.isNullOrEmpty() && !isCancelled) {
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Assigned maintenance staff",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Espresso
                        )
                    )
                    Text(
                        text = "Jordan Lee",
                        style = MaterialTheme.typography.bodyLarge.copy(color = DarkText, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Maintenance technician",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                    )
                }
            }
        }

        // Actions
        if (isActive) {
            PrimaryButton(
                text = "Track request",
                onClick = { onTrackRequestClick(request.requestId) }
            )

            if (canDirectlyCancel) {
                SecondaryButton(
                    text = "Cancel Request",
                    onClick = { showCancelDialog = true }
                )
            } else if (requiresApproval) {
                SecondaryButton(
                    text = "Request Cancellation",
                    onClick = { showApprovalNoticeDialog = true }
                )
            }
        } else if (isCancelled) {
            OutlinedPrimaryButton(
                text = "Return to Requests List",
                onClick = onNavigateBack
            )
        }
    }
}
