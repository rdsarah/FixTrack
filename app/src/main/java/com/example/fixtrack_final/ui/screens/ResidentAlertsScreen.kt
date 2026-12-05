package com.example.fixtrack_final.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.EspressoBrown
import com.example.fixtrack_final.ui.theme.IvoryBackground
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.WarmBeige

@Composable
fun ResidentAlertsScreen(
    onRequestClick: (String) -> Unit
) {
    Scaffold(
        containerColor = IvoryBackground
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = EspressoBrown,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "Request updates · Stay informed about repairs in your home",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedText)
                    )
                }
            }

            item {
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
            }

            item {
                NotificationItemCard(
                    title = "Work has started",
                    requestInfo = "FT-1042 · Kitchen sink leaking",
                    message = "Jordan Lee has started repairing your sink.",
                    timestamp = "15 Nov 2026 · 9:00 AM",
                    isNew = true,
                    onClick = { onRequestClick("req_demo_001") }
                )
            }

            item {
                Text(
                    text = "Earlier",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                )
            }

            item {
                NotificationItemCard(
                    title = "Technician assigned",
                    requestInfo = "FT-1042 · Kitchen sink leaking",
                    message = "Jordan Lee has been assigned to your request.",
                    timestamp = "14 Nov 2026 · 11:30 AM",
                    isNew = true,
                    onClick = { onRequestClick("req_demo_001") }
                )
            }

            item {
                NotificationItemCard(
                    title = "Repair completed",
                    requestInfo = "FT-1035 · Bedroom door handle loose",
                    message = "The door handle has been secured. Your request is complete.",
                    timestamp = "09 Nov 2026 · 2:30 PM",
                    isNew = false,
                    onClick = { onRequestClick("req_demo_007") }
                )
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    title: String,
    requestInfo: String,
    message: String,
    timestamp: String,
    isNew: Boolean,
    onClick: () -> Unit
) {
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
                    text = "$title ›",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = EspressoBrown
                    )
                )
                if (isNew) {
                    Surface(
                        color = WarmBeige,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "New",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = EspressoBrown,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Text(
                text = requestInfo,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = DarkText
                )
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(color = DarkText)
            )

            Text(
                text = timestamp,
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
            )
        }
    }
}
