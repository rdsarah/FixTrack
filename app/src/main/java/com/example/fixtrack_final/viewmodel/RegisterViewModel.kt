package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.repository.PropertyRepository
import com.example.fixtrack_final.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        loadPropertiesAndSeedData()
    }

    private fun loadPropertiesAndSeedData() {
        viewModelScope.launch {
            propertyRepository.seedSampleDataIfEmpty()
            propertyRepository.getAllProperties().collect { properties ->
                _uiState.update { it.copy(propertiesList = properties) }
            }
        }
    }

    fun onFullNameChange(value: String) {
        _uiState.update { it.copy(fullName = value, errorMessage = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPhoneChange(value: String) {
        _uiState.update { it.copy(phoneNumber = value, errorMessage = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update { it.copy(confirmPassword = value, errorMessage = null) }
    }

    fun onPropertySelected(property: PropertyEntity) {
        _uiState.update {
            it.copy(
                selectedProperty = property,
                selectedBuilding = null,
                selectedFloor = null,
                selectedApartment = null,
                buildingsList = emptyList(),
                floorsList = emptyList(),
                apartmentsList = emptyList(),
                errorMessage = null
            )
        }
        viewModelScope.launch {
            propertyRepository.getBuildingsForProperty(property.propertyId).collect { buildings ->
                _uiState.update { it.copy(buildingsList = buildings) }
            }
        }
    }

    fun onBuildingSelected(building: BuildingEntity) {
        _uiState.update {
            it.copy(
                selectedBuilding = building,
                selectedFloor = null,
                selectedApartment = null,
                floorsList = emptyList(),
                apartmentsList = emptyList(),
                errorMessage = null
            )
        }
        viewModelScope.launch {
            propertyRepository.getFloorsForBuilding(building.buildingId).collect { floors ->
                _uiState.update { it.copy(floorsList = floors) }
            }
        }
    }

    fun onFloorSelected(floor: FloorEntity) {
        _uiState.update {
            it.copy(
                selectedFloor = floor,
                selectedApartment = null,
                apartmentsList = emptyList(),
                errorMessage = null
            )
        }
        viewModelScope.launch {
            propertyRepository.getApartmentsForFloor(floor.floorId).collect { apartments ->
                _uiState.update { it.copy(apartmentsList = apartments) }
            }
        }
    }

    fun onApartmentSelected(apartment: ApartmentEntity) {
        _uiState.update { it.copy(selectedApartment = apartment, errorMessage = null) }
    }

    fun registerResident() {
        val state = _uiState.value

        if (state.fullName.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Full Name is required.") }
            return
        }
        val emailPattern = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        if (state.email.isBlank() || !state.email.trim().matches(emailPattern)) {
            _uiState.update { it.copy(errorMessage = "Please enter a valid email address.") }
            return
        }
        if (state.phoneNumber.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Phone number is required.") }
            return
        }
        if (state.password.length < 6) {
            _uiState.update { it.copy(errorMessage = "Password must be at least 6 characters long.") }
            return
        }
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "Passwords do not match.") }
            return
        }
        if (state.selectedProperty == null || state.selectedBuilding == null ||
            state.selectedFloor == null || state.selectedApartment == null) {
            _uiState.update { it.copy(errorMessage = "Please select Property, Building, Floor, and Apartment.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val result = userRepository.registerUser(
                fullName = state.fullName,
                email = state.email,
                phoneNumber = state.phoneNumber,
                passwordRaw = state.password,
                propertyId = state.selectedProperty.propertyId,
                buildingId = state.selectedBuilding.buildingId,
                floorId = state.selectedFloor.floorId,
                apartmentId = state.selectedApartment.apartmentId
            )

            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.localizedMessage ?: "Registration failed. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun resetSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
