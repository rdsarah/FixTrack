package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.UserEntity
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val passwordHasher: PasswordHasher
) : UserRepository {

    override suspend fun registerUser(
        fullName: String,
        email: String,
        phoneNumber: String,
        passwordRaw: String,
        propertyId: String?,
        buildingId: String?,
        floorId: String?,
        apartmentId: String?
    ): Result<UserEntity> {
        val normalizedEmail = email.trim().lowercase()

        // Prevent duplicate email registration
        val existingUser = userDao.getUserByEmail(normalizedEmail)
        if (existingUser != null) {
            return Result.failure(IllegalArgumentException("User with email '$email' already exists."))
        }

        val hashedPassword = passwordHasher.hashPassword(passwordRaw)
        val user = UserEntity(
            userId = UUID.randomUUID().toString(),
            fullName = fullName.trim(),
            email = normalizedEmail,
            phoneNumber = phoneNumber.trim(),
            passwordHash = hashedPassword,
            propertyId = propertyId,
            buildingId = buildingId,
            floorId = floorId,
            apartmentId = apartmentId,
            createdAt = System.currentTimeMillis()
        )

        return try {
            userDao.insertUser(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun authenticateUser(
        email: String,
        passwordRaw: String,
        requiredRole: String?
    ): Result<UserEntity> {
        val normalizedEmail = email.trim().lowercase()
        val user = userDao.getUserByEmail(normalizedEmail)
            ?: return Result.failure(IllegalArgumentException("Invalid email or password."))

        if (requiredRole != null && !user.role.equals(requiredRole, ignoreCase = true)) {
            val roleLabel = if (requiredRole.equals("STAFF", ignoreCase = true)) "Maintenance staff" else "Resident"
            return Result.failure(IllegalArgumentException("Access denied. $roleLabel account required."))
        }

        val isPasswordValid = passwordHasher.verifyPassword(passwordRaw, user.passwordHash)
        return if (isPasswordValid) {
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Invalid email or password."))
        }
    }

    override suspend fun updateUser(user: UserEntity): Result<Unit> {
        return try {
            userDao.updateUser(user)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getUserById(userId: String): Flow<UserEntity?> {
        return userDao.getUserById(userId)
    }

    override suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email.trim().lowercase())
    }

    override fun getAllUsers(): Flow<List<UserEntity>> {
        return userDao.getAllUsers()
    }
}
