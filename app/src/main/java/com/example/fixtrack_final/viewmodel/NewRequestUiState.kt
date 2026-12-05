package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity

enum class LocationType {
    APARTMENT,
    COMMON_AREA
}

data class NewRequestUiState(
    val title: String = "",
    val description: String = "",
    val category: String = "Plumbing",
    val priority: String = "Medium",
    val locationType: LocationType = LocationType.APARTMENT,
    val selectedProperty: PropertyEntity? = null,
    val selectedBuilding: BuildingEntity? = null,
    val selectedFloor: FloorEntity? = null,
    val selectedApartment: ApartmentEntity? = null,
    val photoUri: String? = null,
    val propertiesList: List<PropertyEntity> = emptyList(),
    val buildingsList: List<BuildingEntity> = emptyList(),
    val floorsList: List<FloorEntity> = emptyList(),
    val apartmentsList: List<ApartmentEntity> = emptyList(),
    val categoriesList: List<String> = listOf(
        "Plumbing",
        "Electrical",
        "Cleaning",
        "Air Conditioning",
        "Structural",
        "Other"
    ),
    val prioritiesList: List<String> = listOf(
        "Low",
        "Medium",
        "High",
        "Urgent"
    ),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
