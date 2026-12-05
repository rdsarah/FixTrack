package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity

enum class RequestFilter {
    ALL,
    SUBMITTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}

data class RequestsUiState(
    val selectedFilter: RequestFilter = RequestFilter.ALL,
    val allRequests: List<MaintenanceRequestEntity> = emptyList(),
    val filteredRequests: List<MaintenanceRequestEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
