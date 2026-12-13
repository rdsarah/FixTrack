package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.data.UserPreferencesRepository
import com.example.fixtrack_final.database.entity.MaintenanceRequestEntity
import com.example.fixtrack_final.repository.MaintenanceRequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class TaskFilter(val label: String) {
    ALL_ACTIVE("All Active"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    ON_HOLD("On Hold")
}

data class StaffTasksUiState(
    val activeTasks: List<MaintenanceRequestEntity> = emptyList(),
    val filteredTasks: List<MaintenanceRequestEntity> = emptyList(),
    val selectedFilter: TaskFilter = TaskFilter.ALL_ACTIVE,
    val isLoading: Boolean = true
)

@HiltViewModel
class StaffTasksViewModel @Inject constructor(
    private val maintenanceRequestRepository: MaintenanceRequestRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffTasksUiState())
    val uiState: StateFlow<StaffTasksUiState> = _uiState.asStateFlow()

    init {
        observeActiveTasks()
    }

    private fun logDebug(tag: String, message: String) {
        try {
            android.util.Log.d(tag, message)
        } catch (_: Throwable) {
            println("[$tag] $message")
        }
    }

    fun setFilter(filter: TaskFilter) {
        _uiState.update { state ->
            state.copy(
                selectedFilter = filter,
                filteredTasks = applyFilter(state.activeTasks, filter)
            )
        }
    }

    private fun observeActiveTasks() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { staffId ->
                if (!staffId.isNullOrBlank()) {
                    maintenanceRequestRepository.getAllActiveRequests().collectLatest { tasks ->
                        logDebug(
                            "FIXTRACK_DEBUG",
                            "Staff Tasks Shared Retrieval: staffId=$staffId, count=${tasks.size}, requestIds=${tasks.map { it.requestId }}"
                        )
                        _uiState.update { state ->
                            state.copy(
                                activeTasks = tasks,
                                filteredTasks = applyFilter(tasks, state.selectedFilter),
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

    private fun applyFilter(
        tasks: List<MaintenanceRequestEntity>,
        filter: TaskFilter
    ): List<MaintenanceRequestEntity> {
        return when (filter) {
            TaskFilter.ALL_ACTIVE -> tasks
            TaskFilter.PENDING -> tasks.filter {
                it.status.contains("Pending", ignoreCase = true) ||
                it.status.contains("Submitted", ignoreCase = true)
            }
            TaskFilter.IN_PROGRESS -> tasks.filter {
                it.status.contains("In Progress", ignoreCase = true) ||
                it.status.contains("Assigned", ignoreCase = true)
            }
            TaskFilter.ON_HOLD -> tasks.filter {
                it.status.contains("On Hold", ignoreCase = true)
            }
        }
    }
}
