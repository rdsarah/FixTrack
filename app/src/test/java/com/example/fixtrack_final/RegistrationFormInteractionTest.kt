package com.example.fixtrack_final

import com.example.fixtrack_final.database.DatabaseSeeder
import com.example.fixtrack_final.repository.PropertyRepositoryImpl
import com.example.fixtrack_final.repository.UserRepositoryImpl
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class RegistrationFormInteractionTest {

    private lateinit var propertyDao: FakePropertyDao
    private lateinit var userDao: FakeUserDao
    private lateinit var requestDao: FakeMaintenanceRequestDao
    private lateinit var passwordHasher: PasswordHasher
    private lateinit var databaseSeeder: DatabaseSeeder
    private lateinit var propertyRepository: PropertyRepositoryImpl
    private lateinit var userRepository: UserRepositoryImpl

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
    }

    @Test
    fun propertySeeding_andLocationCascades_workCorrectly() = runBlocking {
        databaseSeeder.seedDatabase()

        val initialProperties = propertyRepository.getAllProperties().first()
        assertTrue(initialProperties.size >= 3)
        assertTrue(initialProperties.any { it.name == "Green Valley Apartments" })
        assertTrue(initialProperties.any { it.name == "Sunrise Residency" })
        assertTrue(initialProperties.any { it.name == "Maple Heights" })

        val greenValleyProp = initialProperties.first { it.name == "Green Valley Apartments" }
        val buildings = propertyRepository.getBuildingsForProperty(greenValleyProp.propertyId).first()
        assertTrue(buildings.isNotEmpty())
        assertTrue(buildings.any { it.name == "Building A" })

        val selectedBldg = buildings.first { it.name == "Building A" }
        val floors = propertyRepository.getFloorsForBuilding(selectedBldg.buildingId).first()
        assertTrue(floors.isNotEmpty())

        val selectedFloor = floors.first()
        val apartments = propertyRepository.getApartmentsForFloor(selectedFloor.floorId).first()
        assertTrue(apartments.isNotEmpty())

        val regResult = userRepository.registerUser(
            fullName = "New Resident",
            email = "new.resident@example.com",
            phoneNumber = "555-0011",
            passwordRaw = "SecurePassword123",
            propertyId = greenValleyProp.propertyId,
            buildingId = selectedBldg.buildingId,
            floorId = selectedFloor.floorId,
            apartmentId = apartments[0].apartmentId
        )

        assertTrue(regResult.isSuccess)
        val savedUser = userRepository.getUserByEmail("new.resident@example.com")
        assertNotNull(savedUser)
        assertEquals("New Resident", savedUser?.fullName)
        assertEquals(greenValleyProp.propertyId, savedUser?.propertyId)
        assertEquals(selectedBldg.buildingId, savedUser?.buildingId)
        assertEquals(selectedFloor.floorId, savedUser?.floorId)
        assertEquals(apartments[0].apartmentId, savedUser?.apartmentId)
    }
}
