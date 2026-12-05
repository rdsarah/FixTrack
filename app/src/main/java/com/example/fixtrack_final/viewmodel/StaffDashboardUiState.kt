package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity

data class StaffDashboardUiState(
    val staffName: String = "Alex Morgan",
    val propertyName: String = "Oakwood Apartments",
    val assignedTasksCount: Int = 0,
    val pendingTasksCount: Int = 0,
    val inProgressCount: Int = 0,
    val completedCount: Int = 0,
    val recentTasks: List<MaintenanceRequestEntity> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
