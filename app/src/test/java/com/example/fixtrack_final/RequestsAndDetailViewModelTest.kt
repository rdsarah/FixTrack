package com.example.fixtrack_final

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RequestsAndDetailViewModelTest {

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
    fun requestsFiltering_correctlyFiltersByStatus() = runBlocking {
        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_1",
                residentId = "resident_1",
                title = "Leaky Sink",
                description = "Sink leak",
                category = "Plumbing",
                property = "Grand Horizon",
                building = "A",
                floor = "1",
                apartment = "101",
                priority = "High",
                status = "Submitted"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_2",
                residentId = "resident_1",
                title = "AC Unit Repair",
                description = "AC broken",
                category = "HVAC",
                property = "Grand Horizon",
                building = "A",
                floor = "1",
                apartment = "101",
                priority = "Medium",
                status = "In Progress"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_3",
                residentId = "resident_1",
                title = "Door Handle Fixed",
                description = "Loose handle",
                category = "Structural",
                property = "Grand Horizon",
                building = "A",
                floor = "1",
                apartment = "101",
                priority = "Low",
                status = "Completed"
            )
        )

        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_4",
                residentId = "resident_1",
                title = "Cancelled Tap Repair",
                description = "Fixed by resident",
                category = "Plumbing",
                property = "Grand Horizon",
                building = "A",
                floor = "1",
                apartment = "101",
                priority = "Low",
                status = "Cancelled"
            )
        )

        val allRequests = requestDao.getRequestsByResident("resident_1").first()
        assertEquals(4, allRequests.size)

        val submittedRequests = allRequests.filter { it.status.equals("Submitted", ignoreCase = true) }
        assertEquals(1, submittedRequests.size)
        assertEquals("Leaky Sink", submittedRequests[0].title)

        val inProgressRequests = allRequests.filter { it.status.equals("In Progress", ignoreCase = true) }
        assertEquals(1, inProgressRequests.size)
        assertEquals("AC Unit Repair", inProgressRequests[0].title)

        val completedRequests = allRequests.filter { it.status.equals("Completed", ignoreCase = true) }
        assertEquals(1, completedRequests.size)
        assertEquals("Door Handle Fixed", completedRequests[0].title)

        val cancelledRequests = allRequests.filter { it.status.equals("Cancelled", ignoreCase = true) }
        assertEquals(1, cancelledRequests.size)
        assertEquals("Cancelled Tap Repair", cancelledRequests[0].title)
    }

    @Test
    fun requestDetail_retrievesExactRequestById() = runBlocking {
        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_unique_999",
                residentId = "resident_1",
                title = "Elevator Noise",
                description = "Loud noise",
                category = "Other",
                property = "Grand Horizon",
                building = "B",
                floor = "2",
                apartment = "Common Area",
                priority = "Urgent",
                status = "Submitted",
                photoUri = "content://media/123"
            )
        )

        val detail = requestRepository.getRequestById("req_unique_999").first()
        assertNotNull(detail)
        assertEquals("Elevator Noise", detail?.title)
        assertEquals("Common Area", detail?.apartment)
        assertEquals("content://media/123", detail?.photoUri)
    }

    @Test
    fun cancelRequest_updatesStatusToCancelledAndPersistsReason() = runBlocking {
        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = "req_to_cancel_100",
                residentId = "resident_1",
                title = "Accidental Request",
                description = "Reported by mistake",
                category = "Plumbing",
                property = "Grand Horizon",
                building = "A",
                floor = "1",
                apartment = "101",
                priority = "Low",
                status = "Submitted"
            )
        )

        val existingReq = requestRepository.getRequestById("req_to_cancel_100").first()
        assertNotNull(existingReq)
        assertEquals("Submitted", existingReq?.status)

        val updatedReq = existingReq!!.copy(
            status = "Cancelled",
            description = "${existingReq.description}\n\n[Cancellation Reason: Duplicate request]"
        )

        val updateResult = requestRepository.updateRequest(updatedReq)
        assertTrue(updateResult.isSuccess)

        val cancelledReq = requestRepository.getRequestById("req_to_cancel_100").first()
        assertNotNull(cancelledReq)
        assertEquals("Cancelled", cancelledReq?.status)
        assertTrue(cancelledReq!!.description.contains("[Cancellation Reason: Duplicate request]"))
    }
}
