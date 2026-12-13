package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>>
    fun getUnreadCountForUser(userId: String): Flow<Int>
    suspend fun markAsRead(notificationId: String): Result<Unit>
    suspend fun markAllAsRead(userId: String): Result<Unit>
    suspend fun createCompletionNotification(
        recipientUserId: String,
        requestId: String,
        requestTitle: String
    ): Result<Unit>
}
