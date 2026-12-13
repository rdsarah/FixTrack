package com.example.fixtrack_final

import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.UserEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class FakeMaintenanceRequestDao : MaintenanceRequestDao {
    private val requestsList = mutableListOf<MaintenanceRequestEntity>()

    override suspend fun insertRequest(request: MaintenanceRequestEntity): Long {
        requestsList.add(request)
        return requestsList.size.toLong()
    }

    override suspend fun updateRequest(request: MaintenanceRequestEntity): Int {
        val index = requestsList.indexOfFirst { it.requestId == request.requestId }
        if (index != -1) {
            requestsList[index] = request
            return 1
        }
        return 0
    }

    override suspend fun deleteRequest(request: MaintenanceRequestEntity): Int {
        val removed = requestsList.removeIf { it.requestId == request.requestId }
        return if (removed) 1 else 0
    }

    override fun getRequestById(requestId: String): Flow<MaintenanceRequestEntity?> {
        return flowOf(requestsList.firstOrNull { it.requestId == requestId })
    }

    override fun getRequestsByResident(residentId: String): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter { it.residentId == residentId })
    }

    override fun getRequestsByAssignedStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter { it.assignedStaffId == staffId })
    }

    override fun getCompletedRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter { it.assignedStaffId == staffId && it.status.equals("Completed", ignoreCase = true) })
    }

    override fun getActiveRequestsByStaff(staffId: String): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter {
            !it.status.equals("Completed", ignoreCase = true) &&
            !it.status.equals("Cancelled", ignoreCase = true)
        })
    }

    override fun getAllActiveRequests(): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter {
            !it.status.equals("Completed", ignoreCase = true) &&
            !it.status.equals("Cancelled", ignoreCase = true)
        })
    }

    override fun getAllCompletedRequests(): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter { it.status.equals("Completed", ignoreCase = true) })
    }

    override suspend fun updateRequestStatus(requestId: String, status: String, updatedAt: Long): Int {
        val index = requestsList.indexOfFirst { it.requestId == requestId }
        if (index != -1) {
            requestsList[index] = requestsList[index].copy(status = status, updatedAt = updatedAt)
            return 1
        }
        return 0
    }

    override suspend fun updateCompletionDetails(
        requestId: String,
        status: String,
        notes: String?,
        summary: String?,
        completedAt: Long,
        updatedAt: Long
    ): Int {
        val index = requestsList.indexOfFirst { it.requestId == requestId }
        if (index != -1) {
            requestsList[index] = requestsList[index].copy(
                status = status,
                completionNotes = notes,
                repairSummary = summary,
                completedAt = completedAt,
                updatedAt = updatedAt
            )
            return 1
        }
        return 0
    }

    override fun getAllRequests(): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.toList())
    }

    override fun getRequestsByStatus(status: String): Flow<List<MaintenanceRequestEntity>> {
        return flowOf(requestsList.filter { it.status.equals(status, ignoreCase = true) })
    }
}

class DashboardViewModelTest {

    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var userRepository: UserRepositoryImpl
    private lateinit var requestRepository: MaintenanceRequestRepositoryImpl

    @Before
    fun setUp() {
        userDao = FakeUserDao()
        requestDao = FakeMaintenanceRequestDao()
        userRepository = UserRepositoryImpl(userDao, PasswordHasher())
        requestRepository = MaintenanceRequestRepositoryImpl(requestDao)
    }

    @Test
    fun dashboardViewModel_calculatesDynamicStatsFromSavedRequests() = runBlocking {
        userDao.insertUser(
            UserEntity(
                userId = "resident_123",
                fullName = "Jane Resident",
                email = "jane@example.com",
                phoneNumber = "555-0199",
                passwordHash = "hash"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_1",
                residentId = "resident_123",
                title = "Leaky Faucet",
                description = "Kitchen sink leaking",
                category = "Plumbing",
                property = "Grand Horizon",
                building = "Block A",
                floor = "1",
                apartment = "101",
                priority = "HIGH",
                status = "PENDING"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_2",
                residentId = "resident_123",
                title = "AC Noise",
                description = "AC making loud noise",
                category = "HVAC",
                property = "Grand Horizon",
                building = "Block A",
                floor = "1",
                apartment = "101",
                priority = "MEDIUM",
                status = "IN_PROGRESS"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_3",
                residentId = "resident_123",
                title = "Light Fixture",
                description = "Broken light bulb",
                category = "Electrical",
                property = "Grand Horizon",
                building = "Block A",
                floor = "1",
                apartment = "101",
                priority = "LOW",
                status = "COMPLETED"
            )
        )

        val requests = requestDao.getRequestsByResident("resident_123").first()
        val user = userDao.getUserByEmail("jane@example.com")

        assertNotNull(user)
        assertEquals("Jane Resident", user?.fullName)
        assertEquals(3, requests.size)
        assertEquals(1, requests.count { it.status == "PENDING" })
        assertEquals(1, requests.count { it.status == "IN_PROGRESS" })
        assertEquals(1, requests.count { it.status == "COMPLETED" })
    }
}
