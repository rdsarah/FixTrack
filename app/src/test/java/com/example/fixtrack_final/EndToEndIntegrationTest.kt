package com.example.fixtrack_final

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.database.dao.NotificationDao
import com.example.fixtrack_final.database.entity.NotificationEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.NotificationRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeNotificationDao : NotificationDao {
    private val notificationsList = mutableListOf<NotificationEntity>()

    override suspend fun insertNotification(notification: NotificationEntity): Long {
        notificationsList.add(notification)
        return notificationsList.size.toLong()
    }

    override fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> {
        return flowOf(notificationsList.filter { it.recipientUserId == userId })
    }

    override fun getUnreadCountForUser(userId: String): Flow<Int> {
        return flowOf(notificationsList.count { it.recipientUserId == userId && !it.isRead })
    }

    override suspend fun getCompletionNotificationForRequest(requestId: String): NotificationEntity? {
        return notificationsList.firstOrNull { it.requestId == requestId && it.type == "COMPLETION" }
    }

    override suspend fun markAsRead(notificationId: String): Int {
        val index = notificationsList.indexOfFirst { it.notificationId == notificationId }
        if (index != -1) {
            notificationsList[index] = notificationsList[index].copy(isRead = true)
            return 1
        }
        return 0
    }

    override suspend fun markAllAsRead(userId: String): Int {
        var count = 0
        notificationsList.indices.forEach { i ->
            if (notificationsList[i].recipientUserId == userId) {
                notificationsList[i] = notificationsList[i].copy(isRead = true)
                count++
            }
        }
        return count
    }
}

class EndToEndIntegrationTest {

    private lateinit var propertyDao: FakePropertyDao
    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var notificationDao: FakeNotificationDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var databaseSeeder: DatabaseSeeder
    private lateinit var userRepository: UserRepositoryImpl
    private lateinit var notificationRepository: NotificationRepositoryImpl
    private lateinit var requestRepository: MaintenanceRequestRepositoryImpl

    @Before
    fun setUp() {
        propertyDao = FakePropertyDao()
        userDao = FakeUserDao()
        requestDao = FakeMaintenanceRequestDao()
        notificationDao = FakeNotificationDao()
        passwordHasher = PasswordHasher()

        databaseSeeder = DatabaseSeeder(
            propertyDao = propertyDao,
            userDao = userDao,
            maintenanceRequestDao = requestDao,
            passwordHasher = passwordHasher
        )

        userRepository = UserRepositoryImpl(userDao, passwordHasher)
        notificationRepository = NotificationRepositoryImpl(notificationDao)
        requestRepository = MaintenanceRequestRepositoryImpl(
            dao = requestDao,
            userDao = userDao,
            notificationRepository = notificationRepository
        )
    }

    @Test
    fun testA_residentSubmission_appearsForBothStaffAccounts() = runBlocking {
        databaseSeeder.seedDatabase()

        // Submit request as demo resident
        val createResult = requestRepository.createRequest(
            residentId = DatabaseSeeder.DEMO_USER_ID,
            title = "Broken Radiator Shared Test",
            description = "Radiator leaking in hallway",
            category = "Heating",
            property = "Green Valley Apartments",
            building = "Building A",
            floor = "Floor 1",
            apartment = "A-101",
            priority = "High"
        )

        assertTrue(createResult.isSuccess)
        val createdReq = createResult.getOrNull()
        assertNotNull(createdReq)
        assertEquals(DatabaseSeeder.DEMO_USER_ID, createdReq?.residentId)

        // Confirm BOTH Staff 1 and Staff 2 see the newly submitted request
        val staff1Tasks = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_USER_ID).first()
        val staff2Tasks = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_2_USER_ID).first()

        assertTrue(staff1Tasks.any { it.requestId == createdReq?.requestId })
        assertTrue(staff2Tasks.any { it.requestId == createdReq?.requestId })
    }

    @Test
    fun testB_sharedTaskRetrieval_bothStaffAccountsRetrieveIdenticalSharedLists() = runBlocking {
        databaseSeeder.seedDatabase()

        val staff1All = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_USER_ID).first()
        val staff2All = requestRepository.getRequestsByAssignedStaff(DatabaseSeeder.STAFF_2_USER_ID).first()

        assertEquals(staff1All.size, staff2All.size)
        assertEquals(staff1All.map { it.requestId }, staff2All.map { it.requestId })
    }

    @Test
    fun testC_statusUpdateByStaffA_reflectedWhenStaffBRetrieves() = runBlocking {
        databaseSeeder.seedDatabase()

        val reqResult = requestRepository.createRequest(
            residentId = DatabaseSeeder.DEMO_USER_ID,
            title = "Shared Status Update Test",
            description = "Test issue",
            category = "Plumbing",
            property = "Green Valley",
            building = "A",
            floor = "1",
            apartment = "A-101",
            priority = "Urgent"
        )
        val req = reqResult.getOrNull()!!

        // Staff A updates status to In Progress
        requestRepository.updateRequestStatus(req.requestId, "In Progress")

        // Staff B retrieves the request -> status MUST be "In Progress"
        val staff2Active = requestRepository.getActiveRequestsByStaff(DatabaseSeeder.STAFF_2_USER_ID).first()
        val updatedReq = staff2Active.first { it.requestId == req.requestId }
        assertEquals("In Progress", updatedReq.status)
    }

    @Test
    fun testD_staffCompletion_triggersResidentNotificationOnlyToOriginatingResident() = runBlocking {
        databaseSeeder.seedDatabase()

        val reqResult = requestRepository.createRequest(
            residentId = DatabaseSeeder.DEMO_USER_ID,
            title = "Water Seepage Completion Test",
            description = "Seepage on wall",
            category = "Plumbing",
            property = "Green Valley",
            building = "A",
            floor = "1",
            apartment = "A-101",
            priority = "Urgent"
        )
        val req = reqResult.getOrNull()!!

        // Complete task as Staff 1
        val completionResult = requestRepository.saveCompletionDetails(
            requestId = req.requestId,
            status = "Completed",
            notes = "Replaced sealing strip",
            summary = "Leak fixed",
            completedAt = System.currentTimeMillis()
        )
        assertTrue(completionResult.isSuccess)

        // Check Completed appears in History for Staff 2 as well!
        val staff2History = requestRepository.getCompletedRequestsByStaff(DatabaseSeeder.STAFF_2_USER_ID).first()
        assertTrue(staff2History.any { it.requestId == req.requestId })

        // Originating resident receives notification
        val residentNotifications = notificationRepository.getNotificationsForUser(DatabaseSeeder.DEMO_USER_ID).first()
        assertTrue(residentNotifications.any { it.requestId == req.requestId && it.type == "COMPLETION" })

        // Register a different resident -> MUST NOT receive notification
        val otherResident = userRepository.registerUser(
            fullName = "Other Resident",
            email = "other.resident.test@example.com",
            phoneNumber = "555-0000",
            passwordRaw = "Password123!"
        ).getOrNull()!!

        val otherNotifications = notificationRepository.getNotificationsForUser(otherResident.userId).first()
        assertTrue(otherNotifications.none { it.requestId == req.requestId })
    }

    @Test
    fun testE_duplicatePrevention_completionNotificationCreatedOnlyOnce() = runBlocking {
        databaseSeeder.seedDatabase()

        val req = requestRepository.createRequest(
            residentId = DatabaseSeeder.DEMO_USER_ID,
            title = "Duplicate Prevention Test",
            description = "Testing single notification dispatch",
            category = "Plumbing",
            property = "Green Valley",
            building = "A",
            floor = "1",
            apartment = "101",
            priority = "Normal"
        ).getOrNull()!!

        // Complete task first time
        requestRepository.saveCompletionDetails(
            requestId = req.requestId,
            status = "Completed",
            notes = "First completion",
            summary = "Done",
            completedAt = System.currentTimeMillis()
        )

        // Complete task second time (re-trigger)
        requestRepository.saveCompletionDetails(
            requestId = req.requestId,
            status = "Completed",
            notes = "Second completion",
            summary = "Done again",
            completedAt = System.currentTimeMillis()
        )

        val notifications = notificationRepository.getNotificationsForUser(DatabaseSeeder.DEMO_USER_ID).first()
        val matchingNotifications = notifications.filter { it.requestId == req.requestId && it.type == "COMPLETION" }

        assertEquals(1, matchingNotifications.size)
    }
}
