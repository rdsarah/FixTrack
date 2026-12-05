package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import kotlinx.coroutines.flow.Flow

interface PropertyRepository {
    fun getAllProperties(): Flow<List<PropertyEntity>>
    fun getBuildingsForProperty(propertyId: String): Flow<List<BuildingEntity>>
    fun getFloorsForBuilding(buildingId: String): Flow<List<FloorEntity>>
    fun getApartmentsForFloor(floorId: String): Flow<List<ApartmentEntity>>
    suspend fun seedSampleDataIfEmpty()
}
