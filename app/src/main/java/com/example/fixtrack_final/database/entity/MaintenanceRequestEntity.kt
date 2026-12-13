package com.example.fixtrack_final.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "maintenance_requests",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["residentId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["assignedStaffId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["residentId"]),
        Index(value = ["assignedStaffId"])
    ]
)
data class MaintenanceRequestEntity(
    @field:PrimaryKey
    val requestId: String,
    val residentId: String,
    val assignedStaffId: String? = null,
    val title: String,
    val description: String,
    val category: String,
    val property: String,
    val building: String,
    val floor: String,
    val apartment: String,
    val priority: String,
    val status: String,
    val photoUri: String? = null,
    val completionNotes: String? = null,
    val repairSummary: String? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
