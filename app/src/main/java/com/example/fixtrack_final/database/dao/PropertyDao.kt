package com.example.fixtrack_final.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PropertyDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperties(properties: List<PropertyEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBuildings(buildings: List<BuildingEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFloors(floors: List<FloorEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApartments(apartments: List<ApartmentEntity>): List<Long>

    @Query("SELECT * FROM properties")
    fun getAllProperties(): Flow<List<PropertyEntity>>

    @Query("SELECT * FROM buildings WHERE propertyId = :propertyId")
    fun getBuildingsForProperty(propertyId: String): Flow<List<BuildingEntity>>

    @Query("SELECT * FROM floors WHERE buildingId = :buildingId")
    fun getFloorsForBuilding(buildingId: String): Flow<List<FloorEntity>>

    @Query("SELECT * FROM apartments WHERE floorId = :floorId")
    fun getApartmentsForFloor(floorId: String): Flow<List<ApartmentEntity>>

    @Query("SELECT COUNT(*) FROM properties")
    suspend fun getPropertyCount(): Int
}
