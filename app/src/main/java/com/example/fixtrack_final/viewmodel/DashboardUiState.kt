package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.UserEntity

data class DashboardUiState(
    val resident: UserEntity? = null,
    val residentName: String = "Resident",
    val totalRequestsCount: Int = 0,
    val pendingCount: Int = 0,
    val inProgressCount: Int = 0,
    val completedCount: Int = 0,
    val recentRequests: List<MaintenanceRequestEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
