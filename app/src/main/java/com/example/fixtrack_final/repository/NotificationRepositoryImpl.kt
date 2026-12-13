package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.dao.NotificationDao
import com.example.fixtrack_final.database.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao
) : NotificationRepository {

    override fun getNotificationsForUser(userId: String): Flow<List<NotificationEntity>> {
        return notificationDao.getNotificationsForUser(userId)
    }

    override fun getUnreadCountForUser(userId: String): Flow<Int> {
        return notificationDao.getUnreadCountForUser(userId)
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            notificationDao.markAsRead(notificationId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAllAsRead(userId: String): Result<Unit> {
        return try {
            notificationDao.markAllAsRead(userId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createCompletionNotification(
        recipientUserId: String,
        requestId: String,
        requestTitle: String
    ): Result<Unit> {
        return try {
            // Requirement 7: Prevent duplicate completion notifications!
            val existing = notificationDao.getCompletionNotificationForRequest(requestId)
            if (existing != null) {
                return Result.success(Unit) // Already created, idempotent
            }

            val notification = NotificationEntity(
                recipientUserId = recipientUserId,
                requestId = requestId,
                title = "Maintenance Request Completed",
                message = "Your maintenance request \"$requestTitle\" has been completed by the maintenance team.",
                type = "COMPLETION",
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
            notificationDao.insertNotification(notification)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
