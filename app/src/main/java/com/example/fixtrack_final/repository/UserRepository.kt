package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    suspend fun registerUser(
        fullName: String,
        email: String,
        phoneNumber: String,
        passwordRaw: String,
        propertyId: String? = null,
        buildingId: String? = null,
        floorId: String? = null,
        apartmentId: String? = null
    ): Result<UserEntity>

    suspend fun authenticateUser(
        email: String,
        passwordRaw: String,
        requiredRole: String? = null
    ): Result<UserEntity>

    suspend fun updateUser(user: UserEntity): Result<Unit>

    fun getUserById(userId: String): Flow<UserEntity?>
    suspend fun getUserByEmail(email: String): UserEntity?
    fun getAllUsers(): Flow<List<UserEntity>>
}
