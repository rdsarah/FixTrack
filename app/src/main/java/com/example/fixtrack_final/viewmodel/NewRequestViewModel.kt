package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.data.UserPreferencesRepository
import com.example.fixtrack_final.database.entity.ApartmentEntity
import com.example.fixtrack_final.database.entity.BuildingEntity
import com.example.fixtrack_final.database.entity.FloorEntity
import com.example.fixtrack_final.database.entity.PropertyEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepository
import com.example.fixtrack_final.repository.PropertyRepository
import com.example.fixtrack_final.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewRequestViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userRepository: UserRepository,
    private val propertyRepository: PropertyRepository,
    private val maintenanceRequestRepository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NewRequestUiState())
    val uiState: StateFlow<NewRequestUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun logDebug(tag: String, message: String) {
        try {
            android.util.Log.d(tag, message)
        } catch (_: Throwable) {
            println("[$tag] $message")
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            propertyRepository.seedSampleDataIfEmpty()
            val properties = propertyRepository.getAllProperties().firstOrNull() ?: emptyList()
            _uiState.update { it.copy(propertiesList = properties) }

            val userId = userPreferencesRepository.userIdFlow.firstOrNull()
            if (!userId.isNullOrEmpty()) {
                val user = userRepository.getUserById(userId).firstOrNull()
                if (user != null && !user.propertyId.isNullOrEmpty()) {
                    val matchingProp = properties.find { it.propertyId == user.propertyId }
                    if (matchingProp != null) {
                        onPropertySelected(matchingProp)
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, errorMessage = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, errorMessage = null) }
    }

    fun onCategoryChange(value: String) {
        _uiState.update { it.copy(category = value, errorMessage = null) }
    }

    fun onPriorityChange(value: String) {
        _uiState.update { it.copy(priority = value, errorMessage = null) }
    }

    fun onLocationTypeChange(type: LocationType) {
        _uiState.update { it.copy(locationType = type, errorMessage = null) }
    }

    fun onPropertySelected(property: PropertyEntity) {
        _uiState.update {
            it.copy(
                selectedProperty = property,
                selectedBuilding = null,
                selectedFloor = null,
                selectedApartment = null,
                errorMessage = null
            )
        }
    }

    fun onBuildingSelected(building: BuildingEntity) {
        _uiState.update { it.copy(selectedBuilding = building, errorMessage = null) }
    }

    fun onFloorSelected(floor: FloorEntity) {
        _uiState.update { it.copy(selectedFloor = floor, errorMessage = null) }
    }

    fun onApartmentSelected(apartment: ApartmentEntity) {
        _uiState.update { it.copy(selectedApartment = apartment, errorMessage = null) }
    }

    fun onPhotoSelected(uri: String?) {
        _uiState.update { it.copy(photoUri = uri) }
    }

    fun submitRequest() {
        val state = _uiState.value

        if (state.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter an issue title.") }
            return
        }
        if (state.description.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please enter a detailed description of the issue.") }
            return
        }
        if (state.category.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Please select a category.") }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val userId = userPreferencesRepository.userIdFlow.firstOrNull()
            logDebug(
                "FIXTRACK_DEBUG",
                "NewRequestViewModel.submitRequest(): userId='$userId', title='${state.title}', category='${state.category}', priority='${state.priority}'"
            )

            if (userId.isNullOrEmpty()) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Session expired. Please log in.") }
                return@launch
            }

            val user = userRepository.getUserById(userId).firstOrNull()
            val propertyName = state.selectedProperty?.name
                ?: if (!user?.propertyId.isNullOrEmpty()) "Oakwood Apartments" else "Green Valley Apartments"
            val buildingName = user?.buildingId ?: "Building A"
            val floorNumber = user?.floorId ?: "Floor 1"
            val apartmentValue = if (state.locationType == LocationType.APARTMENT) {
                user?.apartmentId ?: "Apt 204"
            } else {
                "Common Area"
            }

            val result = maintenanceRequestRepository.createRequest(
                residentId = userId,
                title = state.title.trim(),
                description = state.description.trim(),
                category = state.category,
                property = propertyName,
                building = buildingName,
                floor = floorNumber,
                apartment = apartmentValue,
                priority = state.priority,
                status = "Submitted",
                photoUri = state.photoUri
            )

            result.fold(
                onSuccess = { req ->
                    logDebug(
                        "FIXTRACK_DEBUG",
                        "NewRequestViewModel.submitRequest() SUCCESS: requestId=${req.requestId}, assignedStaffId=${req.assignedStaffId}"
                    )
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                },
                onFailure = { exception ->
                    logDebug(
                        "FIXTRACK_DEBUG",
                        "NewRequestViewModel.submitRequest() FAILURE: ${exception.message}"
                    )
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = exception.localizedMessage ?: "Failed to submit request. Please try again."
                        )
                    }
                }
            )
        }
    }

    fun resetState() {
        _uiState.update { NewRequestUiState() }
    }
}
