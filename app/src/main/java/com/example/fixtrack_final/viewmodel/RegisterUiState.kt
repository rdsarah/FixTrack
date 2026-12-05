package com.example.fixtrack_final.viewmodel

import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val selectedProperty: PropertyEntity? = null,
    val selectedBuilding: BuildingEntity? = null,
    val selectedFloor: FloorEntity? = null,
    val selectedApartment: ApartmentEntity? = null,
    val propertiesList: List<PropertyEntity> = emptyList(),
    val buildingsList: List<BuildingEntity> = emptyList(),
    val floorsList: List<FloorEntity> = emptyList(),
    val apartmentsList: List<ApartmentEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
