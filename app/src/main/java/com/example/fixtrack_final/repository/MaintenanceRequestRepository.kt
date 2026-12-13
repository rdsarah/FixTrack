package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import kotlinx.coroutines.flow.Flow

interface MaintenanceRequestRepository {
    suspend fun createRequest(
        residentId: String,
        title: String,
        description: String,
        category: String,
        property: String,
        building: String,
        floor: String,
        apartment: String,
        priority: String,
        status: String = "PENDING",
        photoUri: String? = null
    ): Result<MaintenanceRequestEntity>

    suspend fun updateRequestStatus(
        requestId: String,
        newStatus: String
    ): Result<Unit>

    suspend fun saveCompletionDetails(
        requestId: String,
        status: String = "Completed",
        notes: String?,
        summary: String?,
        completedAt: Long = System.currentTimeMillis()
    ): Result<Unit>

    suspend fun updateRequest(request: MaintenanceRequestEntity): Result<Unit>
    suspend fun deleteRequest(request: MaintenanceRequestEntity): Result<Unit>

    fun getRequestById(requestId: String): Flow<MaintenanceRequestEntity?>
    fun getRequestsByResident(residentId: String): Flow<List<MaintenanceRequestEntity>>
    fun getRequestsByAssignedStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>
    fun getCompletedRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>
    fun getActiveRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>
    fun getAllActiveRequests(): Flow<List<MaintenanceRequestEntity>>
    fun getAllCompletedRequests(): Flow<List<MaintenanceRequestEntity>>
    fun getAllRequests(): Flow<List<MaintenanceRequestEntity>>
}
