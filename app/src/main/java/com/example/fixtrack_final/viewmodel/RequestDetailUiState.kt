package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity

data class RequestDetailUiState(
    val request: MaintenanceRequestEntity? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)
