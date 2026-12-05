package com.example.fixtrack_final.repository

import com.example.fixtrack_final.model.MaintenanceRequest
import kotlinx.coroutines.flow.StateFlow

interface MaintenanceRepository {
    val requests: StateFlow<List<MaintenanceRequest>>
}
