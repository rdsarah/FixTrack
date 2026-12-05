package com.example.fixtrack_final.repository

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PropertyRepositoryImpl @Inject constructor(
    private val propertyDao: PropertyDao,
    private val databaseSeeder: DatabaseSeeder
) : PropertyRepository {

    override fun getAllProperties(): Flow<List<PropertyEntity>> = propertyDao.getAllProperties()

    override fun getBuildingsForProperty(propertyId: String): Flow<List<BuildingEntity>> =
        propertyDao.getBuildingsForProperty(propertyId)

    override fun getFloorsForBuilding(buildingId: String): Flow<List<FloorEntity>> =
        propertyDao.getFloorsForBuilding(buildingId)

    override fun getApartmentsForFloor(floorId: String): Flow<List<ApartmentEntity>> =
        propertyDao.getApartmentsForFloor(floorId)

    override suspend fun seedSampleDataIfEmpty() {
        databaseSeeder.seedDatabase()
    }
}
