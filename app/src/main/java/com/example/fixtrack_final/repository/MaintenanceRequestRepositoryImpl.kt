package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.NotificationEntity
import com.example.fixtrack_final.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flowOf
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MaintenanceRequestRepositoryImpl @Inject constructor(
    private val dao: MaintenanceRequestDao,
    private val userDao: UserDao,
    private val notificationRepository: NotificationRepository
) : MaintenanceRequestRepository {

    constructor(dao: MaintenanceRequestDao) : this(
        dao = dao,
        userDao = object : UserDao {
            override suspend fun insertUser(user: UserEntity): Long = 0
            override suspend fun updateUser(user: UserEntity): Int = 0
            override fun getUserById(userId: String): Flow<UserEntity?> = flowOf(null)
            override suspend fun getUserByEmail(email: String): UserEntity? = null
            override fun observeUserByEmail(email: String): Flow<UserEntity?> = flowOf(null)
            override fun getAllUsers(): Flow<List<UserEntity>> = flowOf(emptyList())
            override fun getStaffUsers(): Flow<List<UserEntity>> = flowOf(emptyList())
        },
        notificationRepository = object : NotificationRepository {
            override fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> = flowOf(emptyList())
            override fun getUnreadCountForUser(userId: String): Flow<Int> = flowOf(0)
            override suspend fun markAsRead(notificationId: String): Result<Unit> = Result.success(Unit)
            override suspend fun markAllAsRead(userId: String): Result<Unit> = Result.success(Unit)
            override suspend fun createCompletionNotification(recipientUserId: String, requestId: String, requestTitle: String): Result<Unit> = Result.success(Unit)
        }
    )

    private fun logDebug(tag: String, message: String) {
        try {
            android.util.Log.d(tag, message)
        } catch (_: Throwable) {
            println("[$tag] $message")
        }
    }

    private fun logError(tag: String, message: String, throwable: Throwable? = null) {
        try {
            android.util.Log.e(tag, message, throwable)
        } catch (_: Throwable) {
            println("[$tag] ERROR: $message")
        }
    }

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

        val allUsers = userDao.getAllUsers().firstOrNull() ?: emptyList()
        logDebug(
            "FIXTRACK_DEBUG",
            "Room DB Users Count: ${allUsers.size} -> ${allUsers.map { "${it.email}(${it.userId}):${it.role}" }}"
        )

        val staffUsers = userDao.getStaffUsers().firstOrNull() ?: emptyList()
        var primaryStaff = staffUsers.find { it.email.equals(DatabaseSeeder.STAFF_EMAIL, ignoreCase = true) }
            ?: userDao.getUserByEmail(DatabaseSeeder.STAFF_EMAIL)

        if (primaryStaff == null) {
            val defaultStaffUser = UserEntity(
                userId = DatabaseSeeder.STAFF_USER_ID,
                fullName = "Alex Morgan",
                email = DatabaseSeeder.STAFF_EMAIL,
                phoneNumber = "+1 555 010 014",
                passwordHash = com.example.fixtrack_final.security.PasswordHasher().hashPassword(DatabaseSeeder.STAFF_PASSWORD_RAW),
                role = UserEntity.ROLE_STAFF,
                propertyId = "prop_green_valley",
                buildingId = "bldg_gv_a",
                floorId = "floor_bldg_gv_a_1",
                apartmentId = "apt_floor_bldg_gv_a_1_1",
                createdAt = System.currentTimeMillis()
            )
            try {
                userDao.insertUser(defaultStaffUser)
                primaryStaff = defaultStaffUser
                logDebug("FIXTRACK_DEBUG", "Ensured primary staff user inserted: ${defaultStaffUser.userId}")
            } catch (e: Exception) {
                logDebug("FIXTRACK_DEBUG", "Primary staff user insert note: ${e.message}")
            }
        }

        val assignedStaffId = primaryStaff?.userId
            ?: staffUsers.firstOrNull()?.userId
            ?: DatabaseSeeder.STAFF_USER_ID

        logDebug(
            "FIXTRACK_DEBUG",
            "Staff Assignment Decision: Shared Staff Portal active. Assigned staffId: $assignedStaffId"
        )

        val request = MaintenanceRequestEntity(
            requestId = UUID.randomUUID().toString(),
            residentId = residentId,
            assignedStaffId = assignedStaffId,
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
            logDebug(
                "FIXTRACK_DEBUG",
                "Resident Request Inserted SUCCESSFULLY: requestId=${request.requestId}, residentId=${request.residentId}, assignedStaffId=${request.assignedStaffId}, status=${request.status}, title='${request.title}'"
            )

            val allRequestsInDb = dao.getAllRequests().firstOrNull() ?: emptyList()
            logDebug("FIXTRACK_DEBUG", "Total Shared Requests in Room DB: ${allRequestsInDb.size}")
            allRequestsInDb.forEach { req ->
                logDebug(
                    "FIXTRACK_DEBUG",
                    "ROOM RECORD: requestId=${req.requestId}, title='${req.title}', residentId=${req.residentId}, assignedStaffId=${req.assignedStaffId}, status=${req.status}, createdAt=${req.createdAt}"
                )
            }

            Result.success(request)
        } catch (e: Exception) {
            logError("FIXTRACK_DEBUG", "Failed to insert resident request: ${e.message}", e)
            Result.failure(e)
        }
    }

    override suspend fun updateRequestStatus(
        requestId: String,
        newStatus: String
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val rows = dao.updateRequestStatus(requestId, newStatus, now)
            if (rows > 0) {
                Result.success(Unit)
            } else {
                val existing = dao.getRequestById(requestId).firstOrNull()
                    ?: return Result.failure(IllegalArgumentException("Request not found"))

                val updated = existing.copy(
                    status = newStatus,
                    updatedAt = now
                )
                dao.updateRequest(updated)
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveCompletionDetails(
        requestId: String,
        status: String,
        notes: String?,
        summary: String?,
        completedAt: Long
    ): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val existing = dao.getRequestById(requestId).firstOrNull()
                ?: return Result.failure(IllegalArgumentException("Request not found"))

            val rows = dao.updateCompletionDetails(requestId, status, notes, summary, completedAt, now)
            val updatedSuccess = rows > 0 || existing.status != status

            if (updatedSuccess) {
                notificationRepository.createCompletionNotification(
                    recipientUserId = existing.residentId,
                    requestId = existing.requestId,
                    requestTitle = existing.title
                )
            }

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

    // Staff portal:Shared maintenance request visibility across ALL staff accounts
    override fun getRequestsByAssignedStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllRequests()
    }

    override fun getCompletedRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllCompletedRequests()
    }

    override fun getActiveRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllActiveRequests()
    }

    override fun getAllActiveRequests(): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllActiveRequests()
    }

    override fun getAllCompletedRequests(): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllCompletedRequests()
    }

    override fun getAllRequests(): Flow<List<MaintenanceRequestEntity>> {
        return dao.getAllRequests()
    }
}
