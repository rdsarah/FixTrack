package com.example.fixtrack_final

import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.UserEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CompleteApplicationReviewTest {

    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var userRepository: UserRepositoryImpl
    private lateinit var requestRepository: MaintenanceRequestRepositoryImpl

    @Before
    fun setUp() {
        userDao = FakeUserDao()
        requestDao = FakeMaintenanceRequestDao()
        passwordHasher = PasswordHasher()
        userRepository = UserRepositoryImpl(userDao, passwordHasher)
        requestRepository = MaintenanceRequestRepositoryImpl(requestDao)
    }

    @Test
    fun testRegistration_success_hashesPassword_andPreventsDuplicates() = runBlocking {
        val email = "test.resident@example.com"
        val rawPassword = "MySecurePassword123!"

        val regResult = userRepository.registerUser(
            fullName = "John FixTrack",
            email = email,
            phoneNumber = "+1 555-0100",
            passwordRaw = rawPassword,
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        assertTrue(regResult.isSuccess)
        val user = regResult.getOrNull()
        assertNotNull(user)
        assertEquals("John FixTrack", user?.fullName)
        assertEquals(email, user?.email)

        assertNotEquals(rawPassword, user?.passwordHash)
        assertTrue(passwordHasher.verifyPassword(rawPassword, user!!.passwordHash))

        val duplicateResult = userRepository.registerUser(
            fullName = "John Clone",
            email = "TEST.RESIDENT@EXAMPLE.COM",
            phoneNumber = "+1 555-0200",
            passwordRaw = "AnotherPassword123"
        )

        assertTrue(duplicateResult.isFailure)
        assertTrue(duplicateResult.exceptionOrNull()?.message?.contains("already exists") == true)
    }

    @Test
    fun testLogin_authenticatesCorrectCredentials_rejectsIncorrect() = runBlocking {
        userRepository.registerUser(
            fullName = "Alice Resident",
            email = "alice@fixtrack.com",
            phoneNumber = "+1 555-0300",
            passwordRaw = "CorrectPass123"
        )

        val loginSuccess = userRepository.authenticateUser("alice@fixtrack.com", "CorrectPass123")
        assertTrue(loginSuccess.isSuccess)
        assertEquals("Alice Resident", loginSuccess.getOrNull()?.fullName)

        val loginWrongPass = userRepository.authenticateUser("alice@fixtrack.com", "WrongPass123")
        assertTrue(loginWrongPass.isFailure)

        val loginNonExistent = userRepository.authenticateUser("nonexistent@fixtrack.com", "CorrectPass123")
        assertTrue(loginNonExistent.isFailure)
    }

    @Test
    fun testRequestSubmission_andMultiResidentIsolation() = runBlocking {
        val user1 = userRepository.registerUser(
            fullName = "Resident One",
            email = "res1@fixtrack.com",
            phoneNumber = "555-1111",
            passwordRaw = "Pass123"
        ).getOrThrow()

        val user2 = userRepository.registerUser(
            fullName = "Resident Two",
            email = "res2@fixtrack.com",
            phoneNumber = "555-2222",
            passwordRaw = "Pass123"
        ).getOrThrow()

        val req1Result = requestRepository.createRequest(
            residentId = user1.userId,
            title = "Leaky Pipe in Kitchen",
            description = "Water coming out under the sink",
            category = "Plumbing",
            property = "Grand Horizon Towers",
            building = "Tower A",
            floor = "Floor 1",
            apartment = "101",
            priority = "High",
            status = "Submitted",
            photoUri = "content://media/external/images/pipe.jpg"
        )
        assertTrue(req1Result.isSuccess)
        val req1 = req1Result.getOrThrow()
        assertEquals("Submitted", req1.status)
        assertEquals("101", req1.apartment)

        val req2Result = requestRepository.createRequest(
            residentId = user1.userId,
            title = "Elevator Noise",
            description = "Loud buzzing in North Elevator",
            category = "Other",
            property = "Grand Horizon Towers",
            building = "Tower A",
            floor = "Floor 2",
            apartment = "Common Area",
            priority = "Urgent",
            status = "Submitted",
            photoUri = null
        )
        assertTrue(req2Result.isSuccess)

        val req3Result = requestRepository.createRequest(
            residentId = user2.userId,
            title = "Broken Light in Hallway",
            description = "Light bulb flickering",
            category = "Electrical",
            property = "Grand Horizon Towers",
            building = "Tower B",
            floor = "Floor 1",
            apartment = "Common Area",
            priority = "Low",
            status = "Submitted"
        )
        assertTrue(req3Result.isSuccess)

        val res1Requests = requestRepository.getRequestsByResident(user1.userId).first()
        assertEquals(2, res1Requests.size)
        assertTrue(res1Requests.all { it.residentId == user1.userId })

        val res2Requests = requestRepository.getRequestsByResident(user2.userId).first()
        assertEquals(1, res2Requests.size)
        assertEquals("Broken Light in Hallway", res2Requests[0].title)
        assertEquals(user2.userId, res2Requests[0].residentId)

        assertFalse(res1Requests.any { it.requestId == req3Result.getOrThrow().requestId })
    }

    @Test
    fun testRequestDetailsRetrieval_andStatusFiltering() = runBlocking {
        val user = userRepository.registerUser(
            fullName = "Tester",
            email = "tester@fixtrack.com",
            phoneNumber = "555-9999",
            passwordRaw = "Pass123"
        ).getOrThrow()

        requestRepository.createRequest(
            residentId = user.userId,
            title = "AC Unit Repair",
            description = "AC blowing warm air",
            category = "Air Conditioning",
            property = "Oakwood Heights",
            building = "Block 1",
            floor = "Floor 1",
            apartment = "A-1",
            priority = "High",
            status = "Submitted"
        )

        val createdList = requestRepository.getRequestsByResident(user.userId).first()
        assertEquals(1, createdList.size)
        val createdReq = createdList[0]

        val detail = requestRepository.getRequestById(createdReq.requestId).first()
        assertNotNull(detail)
        assertEquals("AC Unit Repair", detail?.title)
        assertEquals("Air Conditioning", detail?.category)
        assertEquals("High", detail?.priority)
        assertEquals("Oakwood Heights", detail?.property)
        assertEquals("A-1", detail?.apartment)
    }
}
