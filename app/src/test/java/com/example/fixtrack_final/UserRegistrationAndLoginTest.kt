package com.example.fixtrack_final

import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.UserEntity
import com.example.fixtrack_final.repository.UserRepository
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakeUserDao : UserDao {
    private val usersMap = mutableMapOf<String, UserEntity>()

    override suspend fun insertUser(user: UserEntity): Long {
        if (usersMap.values.any { it.email.equals(user.email, ignoreCase = true) }) {
            throw IllegalArgumentException("Duplicate email")
        }
        usersMap[user.userId] = user
        return usersMap.size.toLong()
    }

    override suspend fun updateUser(user: UserEntity): Int {
        usersMap[user.userId] = user
        return 1
    }

    override fun getUserById(userId: String): Flow<UserEntity?> {
        return flowOf(usersMap[userId])
    }

    override suspend fun getUserByEmail(email: String): UserEntity? {
        return usersMap.values.firstOrNull { it.email.equals(email, ignoreCase = true) }
    }

    override fun observeUserByEmail(email: String): Flow<UserEntity?> {
        return flowOf(usersMap.values.firstOrNull { it.email.equals(email, ignoreCase = true) })
    }

    override fun getAllUsers(): Flow<List<UserEntity>> {
        return flowOf(usersMap.values.toList())
    }

    override fun getStaffUsers(): Flow<List<UserEntity>> {
        return flowOf(usersMap.values.filter { it.role.equals("STAFF", ignoreCase = true) })
    }
}

class UserRegistrationAndLoginTest {

    private lateinit var userDao: FakeUserDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var userRepository: UserRepository

    @Before
    fun setUp() {
        userDao = FakeUserDao()
        passwordHasher = PasswordHasher()
        userRepository = UserRepositoryImpl(userDao, passwordHasher)
    }

    @Test
    fun registerUser_successfulRegistration() = runBlocking {
        val result = userRepository.registerUser(
            fullName = "John Resident",
            email = "john.resident@example.com",
            phoneNumber = "+1 555-0199",
            passwordRaw = "SecretPassword123!",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals("John Resident", user?.fullName)
        assertEquals("john.resident@example.com", user?.email)
        assertNotNull(user?.passwordHash)
        assertTrue(user?.passwordHash != "SecretPassword123!")
    }

    @Test
    fun registerUser_duplicateEmail_fails() = runBlocking {
        userRepository.registerUser(
            fullName = "First Resident",
            email = "duplicate@example.com",
            phoneNumber = "+1 555-0100",
            passwordRaw = "Password123",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        val duplicateResult = userRepository.registerUser(
            fullName = "Second Resident",
            email = "DUPLICATE@example.com",
            phoneNumber = "+1 555-0200",
            passwordRaw = "Password456",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_102"
        )

        assertTrue(duplicateResult.isFailure)
        assertTrue(duplicateResult.exceptionOrNull()?.message?.contains("already exists") == true)
    }

    @Test
    fun authenticateUser_validCredentials_succeeds() = runBlocking {
        userRepository.registerUser(
            fullName = "Alice Smith",
            email = "alice@example.com",
            phoneNumber = "+1 555-0300",
            passwordRaw = "CorrectPassword123",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        val authResult = userRepository.authenticateUser("alice@example.com", "CorrectPassword123")
        assertTrue(authResult.isSuccess)
        assertEquals("Alice Smith", authResult.getOrNull()?.fullName)
    }

    @Test
    fun authenticateUser_incorrectPassword_fails() = runBlocking {
        userRepository.registerUser(
            fullName = "Bob Johnson",
            email = "bob@example.com",
            phoneNumber = "+1 555-0400",
            passwordRaw = "SecurePass123",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        val authResult = userRepository.authenticateUser("bob@example.com", "WrongPassword")
        assertTrue(authResult.isFailure)
    }

    @Test
    fun authenticateUser_staffCredentialsWithStaffRole_succeeds() = runBlocking {
        userDao.insertUser(
            UserEntity(
                userId = "staff_001",
                fullName = "Staff Tech",
                email = "staff.tech@example.com",
                phoneNumber = "+1 555-0999",
                passwordHash = passwordHasher.hashPassword("StaffPass123!"),
                role = "STAFF"
            )
        )

        val authResult = userRepository.authenticateUser("staff.tech@example.com", "StaffPass123!", requiredRole = "STAFF")
        assertTrue(authResult.isSuccess)
        assertEquals("Staff Tech", authResult.getOrNull()?.fullName)
        assertEquals("STAFF", authResult.getOrNull()?.role)
    }

    @Test
    fun authenticateUser_residentAttemptingStaffLogin_failsWithRoleError() = runBlocking {
        userRepository.registerUser(
            fullName = "Resident User",
            email = "resident.user@example.com",
            phoneNumber = "+1 555-0888",
            passwordRaw = "ResidentPass123!",
            propertyId = "prop_1",
            buildingId = "bldg_1a",
            floorId = "floor_1a_1",
            apartmentId = "apt_101"
        )

        val authResult = userRepository.authenticateUser("resident.user@example.com", "ResidentPass123!", requiredRole = "STAFF")
        assertTrue(authResult.isFailure)
        assertTrue(authResult.exceptionOrNull()?.message?.contains("Access denied") == true)
    }
}
