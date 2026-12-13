package com.example.fixtrack_final.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MaintenanceRequestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: MaintenanceRequestEntity): Long

    @Update
    suspend fun updateRequest(request: MaintenanceRequestEntity): Int

    @Delete
    suspend fun deleteRequest(request: MaintenanceRequestEntity): Int

    @Query("SELECT * FROM maintenance_requests WHERE requestId = :requestId LIMIT 1")
    fun getRequestById(requestId: String): Flow<MaintenanceRequestEntity?>

    @Query("SELECT * FROM maintenance_requests WHERE residentId = :residentId ORDER BY updatedAt DESC")
    fun getRequestsByResident(residentId: String): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE assignedStaffId = :staffId ORDER BY updatedAt DESC")
    fun getRequestsByAssignedStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE assignedStaffId = :staffId AND status = 'Completed' ORDER BY updatedAt DESC")
    fun getCompletedRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE assignedStaffId = :staffId AND status NOT IN ('Completed', 'Cancelled') ORDER BY updatedAt DESC")
    fun getActiveRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE status NOT IN ('Completed', 'Cancelled') ORDER BY updatedAt DESC")
    fun getAllActiveRequests(): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE status = 'Completed' ORDER BY updatedAt DESC")
    fun getAllCompletedRequests(): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests ORDER BY updatedAt DESC")
    fun getAllRequests(): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE status = :status ORDER BY updatedAt DESC")
    fun getRequestsByStatus(status: String): Flow<List<MaintenanceRequestEntity>>

    @Query("UPDATE maintenance_requests SET status = :status, updatedAt = :updatedAt WHERE requestId = :requestId")
    suspend fun updateRequestStatus(requestId: String, status: String, updatedAt: Long = System.currentTimeMillis()): Int

    @Query("UPDATE maintenance_requests SET status = :status, completionNotes = :notes, repairSummary = :summary, completedAt = :completedAt, updatedAt = :updatedAt WHERE requestId = :requestId")
    suspend fun updateCompletionDetails(
        requestId: String,
        status: String,
        notes: String?,
        summary: String?,
        completedAt: Long,
        updatedAt: Long = System.currentTimeMillis()
    ): Int
}
