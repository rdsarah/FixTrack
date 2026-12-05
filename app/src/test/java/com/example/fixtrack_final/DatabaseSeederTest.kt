package com.example.fixtrack_final

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepositoryImpl
import com.example.fixtrack_final.repository.PropertyRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FakePropertyDao : PropertyDao {
    private val propertiesMap = mutableMapOf<String, PropertyEntity>()
    private val buildingsMap = mutableMapOf<String, BuildingEntity>()
    private val floorsMap = mutableMapOf<String, FloorEntity>()
    private val apartmentsMap = mutableMapOf<String, ApartmentEntity>()

    override suspend fun insertProperties(properties: List<PropertyEntity>): List<Long> {
        properties.forEach { propertiesMap[it.propertyId] = it }
        return properties.map { 1L }
    }

    override suspend fun insertBuildings(buildings: List<BuildingEntity>): List<Long> {
        buildings.forEach { buildingsMap[it.buildingId] = it }
        return buildings.map { 1L }
    }

    override suspend fun insertFloors(floors: List<FloorEntity>): List<Long> {
        floors.forEach { floorsMap[it.floorId] = it }
        return floors.map { 1L }
    }

    override suspend fun insertApartments(apartments: List<ApartmentEntity>): List<Long> {
        apartments.forEach { apartmentsMap[it.apartmentId] = it }
        return apartments.map { 1L }
    }

    override fun getAllProperties(): Flow<List<PropertyEntity>> = flowOf(propertiesMap.values.toList())

    override fun getBuildingsForProperty(propertyId: String): Flow<List<BuildingEntity>> =
        flowOf(buildingsMap.values.filter { it.propertyId == propertyId })

    override fun getFloorsForBuilding(buildingId: String): Flow<List<FloorEntity>> =
        flowOf(floorsMap.values.filter { it.buildingId == buildingId })

    override fun getApartmentsForFloor(floorId: String): Flow<List<ApartmentEntity>> =
        flowOf(apartmentsMap.values.filter { it.floorId == floorId })

    override suspend fun getPropertyCount(): Int = propertiesMap.size
}

class DatabaseSeederTest {

    private lateinit var propertyDao: FakePropertyDao
    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var databaseSeeder: DatabaseSeeder
    private lateinit var propertyRepository: PropertyRepositoryImpl
    private lateinit var userRepository: UserRepositoryImpl
    private lateinit var requestRepository: MaintenanceRequestRepositoryImpl

    @Before
    fun setUp() {
        propertyDao = FakePropertyDao()
        userDao = FakeUserDao()
        requestDao = FakeMaintenanceRequestDao()
        passwordHasher = PasswordHasher()

        databaseSeeder = DatabaseSeeder(
            propertyDao = propertyDao,
            userDao = userDao,
            maintenanceRequestDao = requestDao,
            passwordHasher = passwordHasher
        )

        propertyRepository = PropertyRepositoryImpl(propertyDao, databaseSeeder)
        userRepository = UserRepositoryImpl(userDao, passwordHasher)
        requestRepository = MaintenanceRequestRepositoryImpl(requestDao)
    }

    @Test
    fun seedDatabase_populatesPropertiesDemoUserAndSampleRequests() = runBlocking {
        databaseSeeder.seedDatabase()

        val properties = propertyRepository.getAllProperties().first()
        assertTrue(properties.size >= 3)
        assertTrue(properties.any { it.name == "Green Valley Apartments" })
        assertTrue(properties.any { it.name == "Sunrise Residency" })
        assertTrue(properties.any { it.name == "Maple Heights" })

        val demoUser = userRepository.getUserByEmail("demo.resident@fixtrack.com")
        assertNotNull(demoUser)
        assertEquals("Alex Morgan", demoUser?.fullName)

        val loginResult = userRepository.authenticateUser("demo.resident@fixtrack.com", "DemoPassword123!")
        assertTrue(loginResult.isSuccess)

        val requests = requestRepository.getRequestsByResident(demoUser!!.userId).first()
        assertEquals(8, requests.size)

        assertTrue(requests.any { it.category.contains("Plumbing", ignoreCase = true) })
        assertTrue(requests.any { it.category.contains("Electrical", ignoreCase = true) })
        assertTrue(requests.any { it.category.contains("Air", ignoreCase = true) })
        assertTrue(requests.any { it.category.contains("Cleaning", ignoreCase = true) })
        assertTrue(requests.any { it.category.contains("Structural", ignoreCase = true) })
    }
}
