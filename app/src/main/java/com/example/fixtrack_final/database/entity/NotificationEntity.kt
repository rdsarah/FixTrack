package com.example.fixtrack_final.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["recipientUserId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = MaintenanceRequestEntity::class,
            parentColumns = ["requestId"],
            childColumns = ["requestId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["recipientUserId"]),
        Index(value = ["requestId"])
    ]
)
data class NotificationEntity(
    @field:PrimaryKey
    val notificationId: String = UUID.randomUUID().toString(),
    val recipientUserId: String,
    val requestId: String,
    val title: String,
    val message: String,
    val type: String = "COMPLETION",
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
