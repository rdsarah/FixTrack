package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.data.UserPreferencesRepository
import com.example.fixtrack_final.repository.MaintenanceRequestRepository
import com.example.fixtrack_final.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userRepository: UserRepository,
    private val maintenanceRequestRepository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboardData()
    }

    suspend fun updateResidentProfile(fullName: String, phoneNumber: String): Result<Unit> {
        val currentResident = _uiState.value.resident
            ?: return Result.failure(IllegalStateException("No logged in user found."))

        if (fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Full name cannot be empty."))
        }
        if (phoneNumber.isBlank()) {
            return Result.failure(IllegalArgumentException("Phone number cannot be empty."))
        }

        val updatedUser = currentResident.copy(
            fullName = fullName.trim(),
            phoneNumber = phoneNumber.trim()
        )

        val result = userRepository.updateUser(updatedUser)
        if (result.isSuccess) {
            _uiState.update {
                it.copy(
                    resident = updatedUser,
                    residentName = updatedUser.fullName
                )
            }
        }
        return result
    }

    private fun observeDashboardData() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { userId ->
                if (userId.isNullOrEmpty()) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Session expired. Please log in.") }
                    return@collectLatest
                }

                val parentScope = this
                parentScope.launch {
                    userRepository.getUserById(userId).collectLatest { user ->
                        _uiState.update {
                            it.copy(
                                resident = user,
                                residentName = user?.fullName ?: "Resident"
                            )
                        }
                    }
                }

                parentScope.launch {
                    maintenanceRequestRepository.getRequestsByResident(userId).collectLatest { requests ->
                        val total = requests.size
                        val pending = requests.count { it.status.equals("PENDING", ignoreCase = true) }
                        val inProgress = requests.count {
                            it.status.equals("IN_PROGRESS", ignoreCase = true) ||
                            it.status.equals("IN PROGRESS", ignoreCase = true)
                        }
                        val completed = requests.count { it.status.equals("COMPLETED", ignoreCase = true) }

                        _uiState.update {
                            it.copy(
                                totalRequestsCount = total,
                                pendingCount = pending,
                                inProgressCount = inProgress,
                                completedCount = completed,
                                recentRequests = requests.take(5),
                                isLoading = false
                            )
                        }
                    }
                }
            }
        }
    }
}
