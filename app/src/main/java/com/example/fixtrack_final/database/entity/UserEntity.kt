package com.example.fixtrack_final.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @field:PrimaryKey
    val userId: String,
    val fullName: String,
    val email: String,
    val phoneNumber: String,
    val passwordHash: String,
    val role: String = ROLE_RESIDENT,
    val propertyId: String? = null,
    val buildingId: String? = null,
    val floorId: String? = null,
    val apartmentId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_RESIDENT = "RESIDENT"
        const val ROLE_STAFF = "STAFF"
    }
}
