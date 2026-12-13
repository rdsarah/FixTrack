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

data class StaffHistoryUiState(
    val completedTasks: List<MaintenanceRequestEntity> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class StaffHistoryViewModel @Inject constructor(
    private val maintenanceRequestRepository: MaintenanceRequestRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffHistoryUiState())
    val uiState: StateFlow<StaffHistoryUiState> = _uiState.asStateFlow()

    init {
        observeCompletedTasks()
    }

    private fun observeCompletedTasks() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { staffId ->
                if (!staffId.isNullOrBlank()) {
                    maintenanceRequestRepository.getAllCompletedRequests().collectLatest { tasks ->
                        _uiState.update {
                            it.copy(
                                completedTasks = tasks,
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
