package com.example.fixtrack_final.database

import com.example.fixtrack_final.database.dao.MaintenanceRequestDao
import com.example.fixtrack_final.database.dao.PropertyDao
import com.example.fixtrack_final.database.dao.UserDao
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.database.entity.UserEntity
import com.example.fixtrack_final.security.PasswordHasher
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val propertyDao: PropertyDao,
    private val userDao: UserDao,
    private val maintenanceRequestDao: MaintenanceRequestDao,
    private val passwordHasher: PasswordHasher
) {

    companion object {
        const val DEMO_EMAIL = "demo.resident@fixtrack.com"
        const val DEMO_PASSWORD_RAW = "DemoPassword123!"
        const val DEMO_USER_ID = "demo_resident_id_001"

        const val STAFF_EMAIL = "staff@fixtrack.com"
        const val STAFF_PASSWORD_RAW = "StaffPassword123!"
        const val STAFF_USER_ID = "staff_user_id_001"

        const val STAFF_2_EMAIL = "john.staff@fixtrack.com"
        const val STAFF_2_PASSWORD_RAW = "StaffPassword123!"
        const val STAFF_2_USER_ID = "staff_user_id_002"
    }

    suspend fun seedDatabase() {
        val gvPropId = "prop_green_valley"

        // 1. Seed properties if empty
        if (propertyDao.getPropertyCount() == 0) {
            val propertiesList = mutableListOf<PropertyEntity>()
            val buildingsList = mutableListOf<BuildingEntity>()
            val floorsList = mutableListOf<FloorEntity>()
            val apartmentsList = mutableListOf<ApartmentEntity>()

            // Green Valley Apartments (2 buildings, 5 floors each, 4 apartments per floor)
            propertiesList.add(PropertyEntity(gvPropId, "Green Valley Apartments", "124 Valley Road, Suite 100"))

            val gvBuildings = listOf("bldg_gv_a" to "Building A", "bldg_gv_b" to "Building B")
            gvBuildings.forEach { (bldgId, bldgName) ->
                buildingsList.add(BuildingEntity(bldgId, gvPropId, bldgName))
                val prefix = if (bldgName.contains("A")) "A" else "B"
                for (f in 1..5) {
                    val floorId = "floor_${bldgId}_$f"
                    floorsList.add(FloorEntity(floorId, bldgId, "Floor $f"))
                    for (a in 1..4) {
                        val aptId = "apt_${floorId}_$a"
                        val unitNum = "$prefix-${f}0$a"
                        apartmentsList.add(ApartmentEntity(aptId, floorId, unitNum))
                    }
                }
            }

            // Sunrise Residency (2 buildings, 6 floors each, 4 apartments per floor)
            val srPropId = "prop_sunrise"
            propertiesList.add(PropertyEntity(srPropId, "Sunrise Residency", "550 Sunrise Boulevard"))

            val srBuildings = listOf("bldg_sr_1" to "Block 1", "bldg_sr_2" to "Block 2")
            srBuildings.forEach { (bldgId, bldgName) ->
                buildingsList.add(BuildingEntity(bldgId, srPropId, bldgName))
                val prefix = if (bldgName.contains("1")) "SR1" else "SR2"
                for (f in 1..6) {
                    val floorId = "floor_${bldgId}_$f"
                    floorsList.add(FloorEntity(floorId, bldgId, "Floor $f"))
                    for (a in 1..4) {
                        val aptId = "apt_${floorId}_$a"
                        val unitNum = "$prefix-${f}0$a"
                        apartmentsList.add(ApartmentEntity(aptId, floorId, unitNum))
                    }
                }
            }

            // Maple Heights (1 building, 8 floors, 4 apartments per floor)
            val mhPropId = "prop_maple"
            propertiesList.add(PropertyEntity(mhPropId, "Maple Heights", "880 Maple Avenue"))

            val mhBldgId = "bldg_mh_main"
            buildingsList.add(BuildingEntity(mhBldgId, mhPropId, "Main Tower"))
            for (f in 1..8) {
                val floorId = "floor_${mhBldgId}_$f"
                floorsList.add(FloorEntity(floorId, mhBldgId, "Floor $f"))
                for (a in 1..4) {
                    val aptId = "apt_${floorId}_$a"
                    val unitNum = "MH-${f}0$a"
                    apartmentsList.add(ApartmentEntity(aptId, floorId, unitNum))
                }
            }

            propertyDao.insertProperties(propertiesList)
            propertyDao.insertBuildings(buildingsList)
            propertyDao.insertFloors(floorsList)
            propertyDao.insertApartments(apartmentsList)
        }

        // 2. Seed Demo Resident Account if not existing
        if (userDao.getUserByEmail(DEMO_EMAIL) == null) {
            val demoUser = UserEntity(
                userId = DEMO_USER_ID,
                fullName = "Alex Morgan",
                email = DEMO_EMAIL,
                phoneNumber = "+1 555-0199",
                passwordHash = passwordHasher.hashPassword(DEMO_PASSWORD_RAW),
                role = UserEntity.ROLE_RESIDENT,
                propertyId = gvPropId,
                buildingId = "bldg_gv_a",
                floorId = "floor_bldg_gv_a_1",
                apartmentId = "apt_floor_bldg_gv_a_1_1",
                createdAt = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            )
            userDao.insertUser(demoUser)
        }

        // 3. Seed Primary Staff Account if not existing
        if (userDao.getUserByEmail(STAFF_EMAIL) == null) {
            val staffUser1 = UserEntity(
                userId = STAFF_USER_ID,
                fullName = "Alex Morgan",
                email = STAFF_EMAIL,
                phoneNumber = "+1 555 010 014",
                passwordHash = passwordHasher.hashPassword(STAFF_PASSWORD_RAW),
                role = UserEntity.ROLE_STAFF,
                propertyId = gvPropId,
                buildingId = "bldg_gv_a",
                floorId = "floor_bldg_gv_a_1",
                apartmentId = "apt_floor_bldg_gv_a_1_1",
                createdAt = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            )
            userDao.insertUser(staffUser1)
        }

        // 4. Seed Secondary Staff Account if not existing
        if (userDao.getUserByEmail(STAFF_2_EMAIL) == null) {
            val staffUser2 = UserEntity(
                userId = STAFF_2_USER_ID,
                fullName = "John Doe",
                email = STAFF_2_EMAIL,
                phoneNumber = "+1 555 010 015",
                passwordHash = passwordHasher.hashPassword(STAFF_2_PASSWORD_RAW),
                role = UserEntity.ROLE_STAFF,
                propertyId = gvPropId,
                buildingId = "bldg_gv_a",
                floorId = "floor_bldg_gv_a_1",
                apartmentId = "apt_floor_bldg_gv_a_1_1",
                createdAt = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
            )
            userDao.insertUser(staffUser2)
        }

        // 5. Seed Sample Maintenance Requests for Demo Resident & Staff Tasks if empty
        val existingRequests = maintenanceRequestDao.getAllRequests().firstOrNull()
        if (existingRequests.isNullOrEmpty()) {
            val now = System.currentTimeMillis()
            val oneDayMillis = 24L * 60 * 60 * 1000

            val sampleRequests = listOf(
                MaintenanceRequestEntity(
                    requestId = "req_demo_001",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_USER_ID,
                    title = "Leaking kitchen tap",
                    description = "Tap leaks continuously, even when closed. Water is collecting under the kitchen sink.",
                    category = "Plumbing",
                    property = "Oakwood Apartments",
                    building = "Block A",
                    floor = "Floor 2",
                    apartment = "Unit 204",
                    priority = "High",
                    status = "Pending acknowledgment",
                    createdAt = now - (1 * oneDayMillis),
                    updatedAt = now - (1 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_002",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_USER_ID,
                    title = "Hallway light not working",
                    description = "Main hallway lights on Floor 1 between units A-101 and A-104 flickering and turning off.",
                    category = "Electrical",
                    property = "Oakwood Apartments",
                    building = "Block B",
                    floor = "Floor 1",
                    apartment = "Corridor",
                    priority = "Normal",
                    status = "In Progress",
                    createdAt = now - (2 * oneDayMillis),
                    updatedAt = now - (1 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_003",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_USER_ID,
                    title = "Air conditioner not cooling",
                    description = "Master bedroom split AC unit is running but blowing room temperature air.",
                    category = "Air Conditioning",
                    property = "Oakwood Apartments",
                    building = "Block A",
                    floor = "Floor 1",
                    apartment = "Unit 108",
                    priority = "High",
                    status = "On Hold",
                    createdAt = now - (3 * oneDayMillis),
                    updatedAt = now - (2 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_004",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = null,
                    title = "Bathroom water leakage",
                    description = "Water seepage detected on wall adjacent to shower stall.",
                    category = "Plumbing",
                    property = "Green Valley Apartments",
                    building = "Building A",
                    floor = "Floor 1",
                    apartment = "A-101",
                    priority = "Urgent",
                    status = "Pending",
                    createdAt = now - (4 * oneDayMillis),
                    updatedAt = now - (3 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_005",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_USER_ID,
                    title = "Staircase cleaning",
                    description = "Requesting deep cleaning for primary stairwell between Floor 1 and Floor 2.",
                    category = "Cleaning",
                    property = "Green Valley Apartments",
                    building = "Building A",
                    floor = "Floor 1",
                    apartment = "Common Area",
                    priority = "Low",
                    status = "Completed",
                    completionNotes = "Cleaned stairwell and disinfected handrails.",
                    repairSummary = "Deep cleaning completed.",
                    completedAt = now - (4 * oneDayMillis),
                    createdAt = now - (5 * oneDayMillis),
                    updatedAt = now - (4 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_006",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_2_USER_ID,
                    title = "Loose bathroom door handle",
                    description = "Door handle on master bathroom door is loose and coming off the spindle.",
                    category = "Structural",
                    property = "Oakwood Apartments",
                    building = "Block C",
                    floor = "Floor 3",
                    apartment = "Unit 302",
                    priority = "Normal",
                    status = "Completed",
                    completionNotes = "Tightened spindle and replaced screw.",
                    repairSummary = "Door handle fixed.",
                    completedAt = now - (5 * oneDayMillis),
                    createdAt = now - (6 * oneDayMillis),
                    updatedAt = now - (5 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_007",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = STAFF_USER_ID,
                    title = "Kitchen power socket fault",
                    description = "Wall socket near microwave tripping circuit breaker.",
                    category = "Electrical",
                    property = "Oakwood Apartments",
                    building = "Block A",
                    floor = "Floor 1",
                    apartment = "Unit 110",
                    priority = "High",
                    status = "Completed",
                    completionNotes = "Replaced faulty socket.",
                    repairSummary = "Socket replaced.",
                    completedAt = now - (6 * oneDayMillis),
                    createdAt = now - (7 * oneDayMillis),
                    updatedAt = now - (6 * oneDayMillis)
                ),
                MaintenanceRequestEntity(
                    requestId = "req_demo_008",
                    residentId = DEMO_USER_ID,
                    assignedStaffId = null,
                    title = "Low water pressure",
                    description = "Water pressure in kitchen tap dropped significantly.",
                    category = "Plumbing",
                    property = "Oakwood Apartments",
                    building = "Block B",
                    floor = "Floor 2",
                    apartment = "Unit 205",
                    priority = "Normal",
                    status = "Pending",
                    createdAt = now - (8 * oneDayMillis),
                    updatedAt = now - (7 * oneDayMillis)
                )
            )

            sampleRequests.forEach { req ->
                maintenanceRequestDao.insertRequest(req)
            }
        }
    }
}
