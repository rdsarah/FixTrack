package com.example.fixtrack_final

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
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

class Stage1DatabaseAndEntityTest {

    private lateinit var propertyDao: FakePropertyDao
    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var databaseSeeder: DatabaseSeeder
    private lateinit var userRepository: UserRepositoryImpl
    private lateinit var requestRepository: MaintenanceRequestRepositoryImpl

    @Before
    fun setUp() {
        propertyDao = FakePropertyDao()
        userDao = FakeUserDao()
        requestDao = FakeMaintenanceRequestDao()
        passwordHasher = PasswordHasher()

        databaseSeeder = DatabaseSeeder(
            propertyDao = propertyDao,
            userDao = userDao,
            maintenanceRequestDao = requestDao,
            passwordHasher = passwordHasher
        )

        userRepository = UserRepositoryImpl(userDao, passwordHasher)
        requestRepository = MaintenanceRequestRepositoryImpl(requestDao)
    }

    @Test
    fun test1_newlyRegisteredUsers_defaultToResidentRole() = runBlocking {
        val result = userRepository.registerUser(
            fullName = "New Resident",
            email = "new.resident@example.com",
            phoneNumber = "555-0100",
            passwordRaw = "Password123!"
        )

        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals(UserEntity.ROLE_RESIDENT, user?.role)
    }

    @Test
    fun test2_and_3_databaseSeeder_setsCorrectRolesForResidentAndStaff() = runBlocking {
        databaseSeeder.seedDatabase()

        val resident = userRepository.getUserByEmail(DatabaseSeeder.DEMO_EMAIL)
        assertNotNull(resident)
        assertEquals(UserEntity.ROLE_RESIDENT, resident?.role)

        val staff1 = userRepository.getUserByEmail(DatabaseSeeder.STAFF_EMAIL)
        assertNotNull(staff1)
        assertEquals(UserEntity.ROLE_STAFF, staff1?.role)

        val staff2 = userRepository.getUserByEmail(DatabaseSeeder.STAFF_2_EMAIL)
        assertNotNull(staff2)
        assertEquals(UserEntity.ROLE_STAFF, staff2?.role)
    }

    @Test
    fun test4_5_and_9_requestsAssignedToStaff_retrievedCorrectlyInSharedStaffPortal() = runBlocking {
        databaseSeeder.seedDatabase()

        val staff1Tasks = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_USER_ID).first()
        assertTrue(staff1Tasks.isNotEmpty())

        // Shared staff portal: All staff members see all requests
        val staff2Tasks = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_2_USER_ID).first()
        assertEquals(staff1Tasks.size, staff2Tasks.size)
    }

    @Test
    fun test6_completedTaskQueries_returnOnlyCompletedRequestsForSharedStaffPortal() = runBlocking {
        databaseSeeder.seedDatabase()

        val completedTasks = requestRepository.getCompletedRequestsByStaff(DatabaseSeeder.STAFF_USER_ID).first()
        assertTrue(completedTasks.isNotEmpty())
        assertTrue(completedTasks.all { it.status == "Completed" })
    }

    @Test
    fun test7_and_8_updatingStatusAndCompletionDetails_persistsCorrectly() = runBlocking {
        val reqId = "test_req_100"
        requestDao.insertRequest(
            MaintenanceRequestEntity(
                requestId = reqId,
                residentId = "res_100",
                assignedStaffId = DatabaseSeeder.STAFF_USER_ID,
                title = "Leaky Pipe",
                description = "Pipe is leaking",
                category = "Plumbing",
                property = "Green Valley",
                building = "Building A",
                floor = "1",
                apartment = "101",
                priority = "High",
                status = "In Progress"
            )
        )

        // Update status
        val statusResult = requestRepository.updateRequestStatus(reqId, "On Hold")
        assertTrue(statusResult.isSuccess)

        val updatedReq = requestRepository.getRequestById(reqId).first()
        assertNotNull(updatedReq)
        assertEquals("On Hold", updatedReq?.status)

        // Save completion details
        val completionTime = System.currentTimeMillis()
        val saveResult = requestRepository.saveCompletionDetails(
            requestId = reqId,
            status = "Completed",
            notes = "Replaced seals",
            summary = "Pipe fixed",
            completedAt = completionTime
        )
        assertTrue(saveResult.isSuccess)

        val completedReq = requestRepository.getRequestById(reqId).first()
        assertNotNull(completedReq)
        assertEquals("Completed", completedReq?.status)
        assertEquals("Replaced seals", completedReq?.completionNotes)
        assertEquals("Pipe fixed", completedReq?.repairSummary)
        assertEquals(completionTime, completedReq?.completedAt)
    }

    @Test
    fun test10_databaseSeeder_isIdempotentAndDoesNotDuplicateData() = runBlocking {
        databaseSeeder.seedDatabase()
        val firstUsersCount = userDao.getAllUsers().first().size
        val firstRequestsCount = requestRepository.getAllRequests().first().size

        // Run seeder a second time
        databaseSeeder.seedDatabase()
        val secondUsersCount = userDao.getAllUsers().first().size
        val secondRequestsCount = requestRepository.getAllRequests().first().size

        assertEquals(firstUsersCount, secondUsersCount)
        assertEquals(firstRequestsCount, secondRequestsCount)
    }

    @Test
    fun test11_residentRegistrationAndRequestCreation_remainsIntact() = runBlocking {
        val regResult = userRepository.registerUser(
            fullName = "Alice Resident",
            email = "alice.res@example.com",
            phoneNumber = "555-0999",
            passwordRaw = "AlicePass123!"
        )
        assertTrue(regResult.isSuccess)
        val alice = regResult.getOrNull()!!

        val createResult = requestRepository.createRequest(
            residentId = alice.userId,
            title = "Broken Window",
            description = "Glass cracked",
            category = "Glass",
            property = "Green Valley",
            building = "B",
            floor = "2",
            apartment = "202",
            priority = "Normal"
        )

        assertTrue(createResult.isSuccess)
        val req = createResult.getOrNull()
        assertNotNull(req)
        assertEquals("Broken Window", req?.title)
        assertNotNull(req?.assignedStaffId)
    }
}
