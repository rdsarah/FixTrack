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

    @Query("SELECT * FROM maintenance_requests ORDER BY updatedAt DESC")
    fun getAllRequests(): Flow<List<MaintenanceRequestEntity>>

    @Query("SELECT * FROM maintenance_requests WHERE status = :status ORDER BY updatedAt DESC")
    fun getRequestsByStatus(status: String): Flow<List<MaintenanceRequestEntity>>
}
