package com.example.fixtrack_final.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.database.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        MaintenanceRequestEntity::class,
        PropertyEntity::class,
        BuildingEntity::class,
        FloorEntity::class,
        ApartmentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FixTrackDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun maintenanceRequestDao(): MaintenanceRequestDao
    abstract fun propertyDao(): PropertyDao
}
