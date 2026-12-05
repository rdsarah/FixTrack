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

@HiltViewModel
class RequestsViewModel @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
    private val maintenanceRequestRepository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestsUiState())
    val uiState: StateFlow<RequestsUiState> = _uiState.asStateFlow()

    init {
        observeRequests()
    }

    private fun observeRequests() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { userId ->
                if (userId.isNullOrEmpty()) {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Session expired. Please log in.") }
                    return@collectLatest
                }

                maintenanceRequestRepository.getRequestsByResident(userId).collectLatest { requests ->
                    _uiState.update { currentState ->
                        val filtered = filterRequestsList(requests, currentState.selectedFilter)
                        currentState.copy(
                            allRequests = requests,
                            filteredRequests = filtered,
                            isLoading = false
                        )
                    }
                }
            }
        }
    }

    fun onFilterSelected(filter: RequestFilter) {
        _uiState.update { currentState ->
            val filtered = filterRequestsList(currentState.allRequests, filter)
            currentState.copy(
                selectedFilter = filter,
                filteredRequests = filtered
            )
        }
    }

    private fun filterRequestsList(
        requests: List<MaintenanceRequestEntity>,
        filter: RequestFilter
    ): List<MaintenanceRequestEntity> {
        return when (filter) {
            RequestFilter.ALL -> requests
            RequestFilter.SUBMITTED -> requests.filter {
                it.status.equals("Submitted", ignoreCase = true) ||
                it.status.equals("PENDING", ignoreCase = true)
            }
            RequestFilter.IN_PROGRESS -> requests.filter {
                it.status.equals("In Progress", ignoreCase = true) ||
                it.status.equals("IN_PROGRESS", ignoreCase = true) ||
                it.status.equals("IN PROGRESS", ignoreCase = true)
            }
            RequestFilter.COMPLETED -> requests.filter {
                it.status.equals("Completed", ignoreCase = true) ||
                it.status.equals("COMPLETED", ignoreCase = true)
            }
            RequestFilter.CANCELLED -> requests.filter {
                it.status.equals("Cancelled", ignoreCase = true) ||
                it.status.equals("CANCELLED", ignoreCase = true)
            }
        }
    }
}
