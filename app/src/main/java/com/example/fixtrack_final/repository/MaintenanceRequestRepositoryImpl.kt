package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRequestRepositoryImpl @Inject constructor(
    private val dao: MaintenanceRequestDao
) : MaintenanceRequestRepository {

    override suspend fun createRequest(
        residentId: String,
        title: String,
        description: String,
        category: String,
        property: String,
        building: String,
        floor: String,
        apartment: String,
        priority: String,
        status: String,
        photoUri: String?
    ): Result<MaintenanceRequestEntity> {
        val now = System.currentTimeMillis()
        val request = MaintenanceRequestEntity(
            requestId = UUID.randomUUID().toString(),
            residentId = residentId,
            title = title.trim(),
            description = description.trim(),
            category = category.trim(),
            property = property.trim(),
            building = building.trim(),
            floor = floor.trim(),
            apartment = apartment.trim(),
            priority = priority.trim(),
            status = status.trim(),
            photoUri = photoUri,
            createdAt = now,
            updatedAt = now
        )

        return try {
            dao.insertRequest(request)
            Result.success(request)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRequestStatus(
        requestId: String,
        newStatus: String
    ): Result<Unit> {
        return try {
            val existing = dao.getRequestById(requestId).firstOrNull()
                ?: return Result.failure(IllegalArgumentException("Request not found"))

            val updated = existing.copy(
                status = newStatus,
                updatedAt = System.currentTimeMillis()
            )
            dao.updateRequest(updated)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateRequest(request: MaintenanceRequestEntity): Result<Unit> {
        return try {
            dao.updateRequest(request.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteRequest(request: MaintenanceRequestEntity): Result<Unit> {
        return try {
            dao.deleteRequest(request)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getRequestById(requestId: String): Flow<MaintenanceRequestEntity?> {
        return dao.getRequestById(requestId)
    }

    override fun getRequestsByResident(residentId: String): Flow<List<MaintenanceRequestEntity>> {
        return dao.getRequestsByResident(residentId)
    }

    override fun getAllRequests(): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllRequests()
    }
}
