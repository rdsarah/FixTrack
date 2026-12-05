package com.example.fixtrack_final.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.fixtrack_final.ui.components.FixTrackCard
import com.example.fixtrack_final.ui.components.FixTrackDropdownField
import com.example.fixtrack_final.ui.components.FixTrackTextField
import com.example.fixtrack_final.ui.components.OutlinedPrimaryButton
import com.example.fixtrack_final.ui.components.PrimaryButton
import com.example.fixtrack_final.ui.theme.Beige
import com.example.fixtrack_final.ui.theme.DarkText
import com.example.fixtrack_final.ui.theme.Espresso
import com.example.fixtrack_final.ui.theme.Ivory
import com.example.fixtrack_final.ui.theme.Mocha
import com.example.fixtrack_final.ui.theme.MutedText
import com.example.fixtrack_final.ui.theme.Taupe
import com.example.fixtrack_final.ui.theme.White
import com.example.fixtrack_final.viewmodel.LocationType
import com.example.fixtrack_final.viewmodel.NewRequestViewModel

@Composable
fun CreateRequestScreen(
    viewModel: NewRequestViewModel,
    onNavigateBack: () -> Unit,
    onRequestSubmitted: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onPhotoSelected(uri?.toString())
    }

    // Display "Request Submitted" confirmation view when successfully submitted
    if (uiState.isSuccess) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ivory)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            FixTrackCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        color = Beige,
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "✅",
                                style = MaterialTheme.typography.displayLarge
                            )
                        }
                    }

                    Text(
                        text = "Request Submitted!",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Espresso,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    )

                    Text(
                        text = "Your maintenance request has been successfully recorded and sent to property management.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = DarkText,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    PrimaryButton(
                        text = "View My Requests",
                        onClick = {
                            viewModel.resetState()
                            onRequestSubmitted()
                        }
                    )
                }
            }
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Ivory)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header with Back Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onNavigateBack) {
                    Text(
                        text = "‹ New request",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Espresso,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            // Error Banner
            uiState.errorMessage?.let { errorMsg ->
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Issue Title
            FixTrackTextField(
                value = uiState.title,
                onValueChange = { viewModel.onTitleChange(it) },
                label = "Issue title",
                placeholder = "Kitchen sink leaking"
            )

            // Description
            FixTrackTextField(
                value = uiState.description,
                onValueChange = { viewModel.onDescriptionChange(it) },
                label = "Description",
                placeholder = "Water is dripping from the pipe under the kitchen sink. It leaks when the tap is on.",
                singleLine = false,
                modifier = Modifier.height(100.dp)
            )

            // Issue Category
            FixTrackDropdownField(
                value = uiState.category,
                onValueChange = { viewModel.onCategoryChange(it) },
                label = "Issue category",
                options = uiState.categoriesList,
                placeholder = "Select Category"
            )

            // Property Selection
            FixTrackDropdownField(
                value = uiState.selectedProperty?.name ?: "",
                onValueChange = { name ->
                    uiState.propertiesList.find { it.name == name }?.let {
                        viewModel.onPropertySelected(it)
                    }
                },
                label = "Property",
                options = uiState.propertiesList.map { it.name },
                placeholder = "Select Property"
            )

            // Location Type Toggle Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.locationType == LocationType.APARTMENT,
                    onClick = { viewModel.onLocationTypeChange(LocationType.APARTMENT) },
                    label = {
                        Text(
                            text = "Apartment Issue",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (uiState.locationType == LocationType.APARTMENT) FontWeight.Bold else FontWeight.Medium,
                                color = if (uiState.locationType == LocationType.APARTMENT) White else Espresso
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
                        selected = uiState.locationType == LocationType.APARTMENT,
                        borderColor = Taupe,
                        selectedBorderColor = Espresso
                    ),
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = uiState.locationType == LocationType.COMMON_AREA,
                    onClick = { viewModel.onLocationTypeChange(LocationType.COMMON_AREA) },
                    label = {
                        Text(
                            text = "Common Area Issue",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = if (uiState.locationType == LocationType.COMMON_AREA) FontWeight.Bold else FontWeight.Medium,
                                color = if (uiState.locationType == LocationType.COMMON_AREA) White else Espresso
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
                        selected = uiState.locationType == LocationType.COMMON_AREA,
                        borderColor = Taupe,
                        selectedBorderColor = Espresso
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            // Priority Selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Priority",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    uiState.prioritiesList.forEach { priority ->
                        val isSelected = uiState.priority.equals(priority, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.onPriorityChange(priority) },
                            label = {
                                Text(
                                    text = priority,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) White else Espresso
                                    )
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Mocha,
                                selectedLabelColor = White,
                                containerColor = Beige,
                                labelColor = Espresso
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = Taupe,
                                selectedBorderColor = Mocha
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Photos (optional) Section
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Photos (optional)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = DarkText
                    )
                )
                if (uiState.photoUri == null) {
                    OutlinedPrimaryButton(
                        text = "+ Add photo",
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Photo attached ✅",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Espresso,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "Remove",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.clickable { viewModel.onPhotoSelected(null) }
                        )
                    }
                }
            }

            // Emergency Notice
            Text(
                text = "For immediate danger, contact your property's emergency line.",
                style = MaterialTheme.typography.bodySmall.copy(color = MutedText)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Submit Request Button
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Espresso)
                }
            } else {
                PrimaryButton(
                    text = "Submit request",
                    onClick = { viewModel.submitRequest() }
                )
            }
        }
    }
}
