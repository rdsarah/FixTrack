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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.Beige
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.Taupe
import com.example.fixtrack_final.ui.theme.White
import com.example.fixtrack_final.viewmodel.RequestFilter
import com.example.fixtrack_final.viewmodel.RequestsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ResidentRequestsScreen(
    viewModel: RequestsViewModel,
    onSubmitNewRequestClick: () -> Unit,
    onRequestClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Column with Title, Subtitle, and "+ New Request" Primary Button
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Request history",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Espresso,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "Your requests · ${uiState.allRequests.size} submitted",
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                )
            }

            PrimaryButton(
                text = "+ New Request",
                onClick = onSubmitNewRequestClick
            )
        }

        // Horizontally Scrollable Filter Chips Row
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val filterOptions = listOf(
                RequestFilter.ALL to "All (${uiState.allRequests.size})",
                RequestFilter.SUBMITTED to "Submitted",
                RequestFilter.IN_PROGRESS to "In Progress",
                RequestFilter.COMPLETED to "Completed",
                RequestFilter.CANCELLED to "Cancelled"
            )

            items(filterOptions) { (filter, label) ->
                val isSelected = uiState.selectedFilter == filter
                FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.onFilterSelected(filter) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) White else Espresso
                            )
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Espresso,
                        selectedLabelColor = White,
                        containerColor = Beige,
                        labelColor = Espresso
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = Taupe,
                        selectedBorderColor = Espresso
                    ),
                    shape = RoundedCornerShape(20.dp)
                )
            }
        }

        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Espresso)
            }
        } else if (uiState.filteredRequests.isEmpty()) {
            FixTrackCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "📋",
                        style = MaterialTheme.typography.displayLarge
                    )
                    Text(
                        text = "No Requests Found",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    )
                    Text(
                        text = if (uiState.allRequests.isEmpty()) {
                            "You haven't submitted any maintenance requests yet."
                        } else {
                            "No requests match the selected filter."
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.filteredRequests) { request ->
                    DetailedRequestCardItem(
                        request = request,
                        onClick = { onRequestClick(request.requestId) }
                    )
                }
            }
        }
    }
}

@Composable
fun DetailedRequestCardItem(
    request: MaintenanceRequestEntity,
    onClick: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()) }
    val formattedDate = dateFormat.format(Date(request.createdAt))
    val shortId = if (request.requestId.length > 8) "FT-${request.requestId.take(4).uppercase()}" else "FT-${request.requestId}"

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
                    text = "${request.title} ›",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
                StatusBadge(status = request.status)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$shortId · Submitted $formattedDate",
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
                )
            }
        }
    }
}
