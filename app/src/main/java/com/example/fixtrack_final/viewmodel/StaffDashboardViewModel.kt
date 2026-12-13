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
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffDashboardViewModel @Inject constructor(
    private val maintenanceRequestRepository: MaintenanceRequestRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffDashboardUiState())
    val uiState: StateFlow<StaffDashboardUiState> = _uiState.asStateFlow()

    init {
        observeStaffOverview()
    }

    private fun logDebug(tag: String, message: String) {
        try {
            android.util.Log.d(tag, message)
        } catch (_: Throwable) {
            println("[$tag] $message")
        }
    }

    private fun observeStaffOverview() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { staffId ->
                logDebug("FIXTRACK_DEBUG", "Staff Dashboard Logged-In User ID: '$staffId'")
                if (!staffId.isNullOrBlank()) {
                    val staffUser = userRepository.getUserById(staffId).firstOrNull()
                    val staffName = staffUser?.fullName ?: "Staff Technician"

                    maintenanceRequestRepository.getAllRequests().collectLatest { requests ->
                        logDebug(
                            "FIXTRACK_DEBUG",
                            "Staff Dashboard Shared Retrieval Result for staffId='$staffId': totalCount=${requests.size}, requestIds=${requests.map { it.requestId }}, titles=${requests.map { it.title }}"
                        )

                        val totalAssigned = requests.size
                        val pending = requests.count {
                            it.status.equals("Pending acknowledgment", ignoreCase = true) ||
                            it.status.equals("Submitted", ignoreCase = true) ||
                            it.status.equals("Pending", ignoreCase = true)
                        }
                        val inProgress = requests.count {
                            it.status.equals("In Progress", ignoreCase = true) ||
                            it.status.equals("Assigned", ignoreCase = true)
                        }
                        val onHold = requests.count {
                            it.status.equals("On Hold", ignoreCase = true)
                        }
                        val completed = requests.count {
                            it.status.equals("Completed", ignoreCase = true)
                        }

                        // Recent activity previews limited to exactly 3 items
                        val recentActivity = requests.sortedByDescending { it.updatedAt }.take(3)

                        _uiState.update {
                            it.copy(
                                staffName = staffName,
                                totalAssignedCount = totalAssigned,
                                pendingTasksCount = pending,
                                inProgressCount = inProgress,
                                onHoldCount = onHold,
                                completedCount = completed,
                                recentActivity = recentActivity,
                                isLoading = false
                            )
                        }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
}
