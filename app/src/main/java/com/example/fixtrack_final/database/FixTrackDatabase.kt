package com.example.fixtrack_final.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.dao.NotificationDao
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.NotificationEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.database.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        MaintenanceRequestEntity::class,
        PropertyEntity::class,
        BuildingEntity::class,
        FloorEntity::class,
        ApartmentEntity::class,
        NotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class FixTrackDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun maintenanceRequestDao(): MaintenanceRequestDao
    abstract fun propertyDao(): PropertyDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // 1. Add role column to users table with default 'RESIDENT'
                db.execSQL("ALTER TABLE `users` ADD COLUMN `role` TEXT NOT NULL DEFAULT 'RESIDENT'")

                // 2. Mark existing staff accounts as 'STAFF'
                db.execSQL("UPDATE `users` SET `role` = 'STAFF' WHERE `email` = 'staff@fixtrack.com' OR (`email` LIKE '%@fixtrack.com' AND `email` NOT LIKE 'demo.resident%')")

                // 3. Add columns to maintenance_requests table
                db.execSQL("ALTER TABLE `maintenance_requests` ADD COLUMN `assignedStaffId` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `maintenance_requests` ADD COLUMN `completionNotes` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `maintenance_requests` ADD COLUMN `repairSummary` TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE `maintenance_requests` ADD COLUMN `completedAt` INTEGER DEFAULT NULL")

                // 4. Create index on assignedStaffId
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_maintenance_requests_assignedStaffId` ON `maintenance_requests` (`assignedStaffId`)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `notifications` (
                        `notificationId` TEXT NOT NULL,
                        `recipientUserId` TEXT NOT NULL,
                        `requestId` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `message` TEXT NOT NULL,
                        `type` TEXT NOT NULL DEFAULT 'COMPLETION',
                        `isRead` INTEGER NOT NULL DEFAULT 0,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`notificationId`),
                        FOREIGN KEY(`recipientUserId`) REFERENCES `users`(`userId`) ON DELETE CASCADE,
                        FOREIGN KEY(`requestId`) REFERENCES `maintenance_requests`(`requestId`) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_recipientUserId` ON `notifications` (`recipientUserId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_notifications_requestId` ON `notifications` (`requestId`)")
            }
        }
    }
}
