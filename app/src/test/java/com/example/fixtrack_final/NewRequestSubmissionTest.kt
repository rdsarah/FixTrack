package com.example.fixtrack_final

import com.example.fixtrack_final.database.entity.UserEntity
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

class NewRequestSubmissionTest {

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
    fun createRequest_apartmentIssue_savesSuccessfullyWithInitialStatusSubmitted() = runBlocking {
        val userResult = userRepository.registerUser(
            fullName = "John Resident",
            email = "john@example.com",
            phoneNumber = "555-0100",
            passwordRaw = "Password123",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )
        val user = userResult.getOrThrow()

        val requestResult = requestRepository.createRequest(
            residentId = user.userId,
            title = "Water Leakage",
            description = "Pipe leaking under bathroom sink",
            category = "Plumbing",
            property = "Grand Horizon Towers",
            building = "Tower A",
            floor = "Floor 1",
            apartment = "101",
            priority = "High",
            status = "Submitted",
            photoUri = "content://media/external/images/123"
        )

        assertTrue(requestResult.isSuccess)
        val request = requestResult.getOrThrow()
        assertNotNull(request.requestId)
        assertEquals("Water Leakage", request.title)
        assertEquals("Submitted", request.status)
        assertEquals("101", request.apartment)
        assertEquals("content://media/external/images/123", request.photoUri)

        val residentRequests = requestRepository.getRequestsByResident(user.userId).first()
        assertEquals(1, residentRequests.size)
        assertEquals("Water Leakage", residentRequests[0].title)
    }

    @Test
    fun createRequest_commonAreaIssue_savesWithoutRequiringApartmentNumber() = runBlocking {
        val userResult = userRepository.registerUser(
            fullName = "Sarah Resident",
            email = "sarah@example.com",
            phoneNumber = "555-0200",
            passwordRaw = "Password123"
        )
        val user = userResult.getOrThrow()

        val requestResult = requestRepository.createRequest(
            residentId = user.userId,
            title = "Elevator Noise",
            description = "Loud clanking noise in North Elevator",
            category = "Other",
            property = "Grand Horizon Towers",
            building = "Tower A",
            floor = "Floor 2",
            apartment = "Common Area",
            priority = "Urgent",
            status = "Submitted",
            photoUri = null
        )

        assertTrue(requestResult.isSuccess)
        val request = requestResult.getOrThrow()
        assertEquals("Common Area", request.apartment)
        assertEquals("Submitted", request.status)
        assertEquals("Urgent", request.priority)
    }
}
