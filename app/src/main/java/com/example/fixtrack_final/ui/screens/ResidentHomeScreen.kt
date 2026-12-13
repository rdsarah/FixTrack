package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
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
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.Mocha
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.Taupe
import com.example.fixtrack_final.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResidentHomeScreen(
    viewModel: DashboardViewModel,
    onSubmitNewRequestClick: () -> Unit,
    onRequestClick: (String) -> Unit,
    onViewAllClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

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

    val resident = uiState.resident
    val propertyInfo = if (resident != null) {
        val prop = if (resident.propertyId.isNullOrEmpty()) "Maple Court" else "Green Valley Apartments"
        val bldg = if (resident.buildingId.isNullOrEmpty()) "Building A" else "Building A"
        "$prop · $bldg · Apt ${resident.apartmentId ?: "204"}"
    } else {
        "Maple Court · Building A · Apt 204"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // App Title & Welcome Header Section
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "FixTrack",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Hello, ${uiState.residentName}",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = DarkText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = propertyInfo,
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }
        }

        // Summary Counts Row (3 Box Stats)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    count = uiState.pendingCount,
                    label = "Submitted",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    count = uiState.inProgressCount,
                    label = "In progress",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    count = uiState.completedCount,
                    label = "Completed",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Prominent Submit Maintenance Request Button
        item {
            PrimaryButton(
                text = "+ Submit maintenance request",
                onClick = onSubmitNewRequestClick,
                backgroundColor = Espresso
            )
        }

        // Recent Requests Header with View All
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent requests",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
                TextButton(onClick = onViewAllClick) {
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

        // Recent Requests List or Empty State
        if (uiState.recentRequests.isEmpty()) {
            item {
                FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "📋",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            text = "No Maintenance Requests Yet",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        )
                        Text(
                            text = "Tap '+ Submit maintenance request' above to report any property maintenance issue.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedText),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(uiState.recentRequests) { request ->
                RequestCardItem(
                    request = request,
                    onClick = { onRequestClick(request.requestId) }
                )
            }
        }
    }
}

@Composable
private fun StatCard(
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
fun RequestCardItem(
    request: MaintenanceRequestEntity,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val formattedDate = dateFormat.format(Date(request.createdAt))
    val formattedId = if (request.requestId.length > 8) "FT-${request.requestId.take(4).uppercase()}" else "FT-${request.requestId}"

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
                    text = "${request.title} ›",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$formattedId · $formattedDate",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                )
                StatusBadge(status = request.status)
            }
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (backgroundColor, textColor) = when (status.uppercase(Locale.getDefault())) {
        "SUBMITTED", "PENDING", "PENDING ACKNOWLEDGMENT" -> Beige to Espresso
        "IN_PROGRESS", "IN PROGRESS", "ASSIGNED" -> Taupe to DarkText
        "UNDER_REVIEW", "UNDER REVIEW", "ON_HOLD", "ON HOLD" -> Color(0xFFFFF3E0) to Color(0xFFE65100)
        "COMPLETED" -> Color(0xFFE8F5E9) to Color(0xFF2E7D32)
        "CANCELLED" -> Color(0xFFFFEBEE) to Color(0xFFC62828)
        else -> Taupe to DarkText
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = status.replace("_", " "),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                color = textColor,
                fontSize = 12.sp
            )
        )
    }
}
