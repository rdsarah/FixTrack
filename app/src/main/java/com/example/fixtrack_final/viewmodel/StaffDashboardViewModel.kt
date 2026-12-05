package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.repository.MaintenanceRequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class StaffDashboardViewModel @Inject constructor(
    private val maintenanceRequestRepository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffDashboardUiState())
    val uiState: StateFlow<StaffDashboardUiState> = _uiState.asStateFlow()

    init {
        observeStaffTasks()
    }

    private fun observeStaffTasks() {
        viewModelScope.launch {
            maintenanceRequestRepository.getAllRequests().collectLatest { requests ->
                val assigned = requests.size
                val pending = requests.count {
                    it.status.equals("Pending acknowledgment", ignoreCase = true) ||
                    it.status.equals("Submitted", ignoreCase = true)
                }
                val inProgress = requests.count {
                    it.status.equals("In Progress", ignoreCase = true) ||
                    it.status.equals("Assigned", ignoreCase = true)
                }
                val completed = requests.count {
                    it.status.equals("Completed", ignoreCase = true)
                }

                _uiState.update {
                    it.copy(
                        assignedTasksCount = assigned,
                        pendingTasksCount = pending,
                        inProgressCount = inProgress,
                        completedCount = completed,
                        recentTasks = requests.take(5),
                        isLoading = false
                    )
                }
            }
        }
    }
}
