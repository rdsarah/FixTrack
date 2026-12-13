package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.SavedStateHandle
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
class RequestDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: MaintenanceRequestRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RequestDetailUiState())
    val uiState: StateFlow<RequestDetailUiState> = _uiState.asStateFlow()

    private val requestId: String? = savedStateHandle.get<String>("requestId")

    init {
        loadRequestDetails()
    }

    fun loadRequestById(id: String) {
        viewModelScope.launch {
            repository.getRequestById(id).collectLatest { req ->
                _uiState.update {
                    it.copy(
                        request = req,
                        isLoading = false,
                        errorMessage = if (req == null) "Request not found" else null
                    )
                }
            }
        }
    }

    fun updateStatus(newStatus: String, onResult: (Boolean) -> Unit = {}) {
        val currentRequest = _uiState.value.request ?: run {
            onResult(false)
            return
        }

        viewModelScope.launch {
            val result = repository.updateRequestStatus(currentRequest.requestId, newStatus)
            if (result.isSuccess) {
                _uiState.update { it.copy(request = currentRequest.copy(status = newStatus)) }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun completeTask(
        notes: String,
        summary: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        val currentRequest = _uiState.value.request ?: run {
            onResult(false)
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val result = repository.saveCompletionDetails(
                requestId = currentRequest.requestId,
                status = "Completed",
                notes = notes,
                summary = summary,
                completedAt = now
            )

            if (result.isSuccess) {
                _uiState.update {
                    it.copy(
                        request = currentRequest.copy(
                            status = "Completed",
                            completionNotes = notes,
                            repairSummary = summary,
                            completedAt = now
                        )
                    )
                }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    fun cancelRequest(reason: String? = null, onResult: (Boolean) -> Unit = {}) {
        val currentRequest = _uiState.value.request ?: run {
            onResult(false)
            return
        }

        viewModelScope.launch {
            val descriptionWithReason = if (!reason.isNullOrBlank()) {
                "${currentRequest.description}\n\n[Cancellation Reason: $reason]"
            } else {
                currentRequest.description
            }

            val updatedRequest = currentRequest.copy(
                status = "Cancelled",
                description = descriptionWithReason,
                updatedAt = System.currentTimeMillis()
            )

            val result = repository.updateRequest(updatedRequest)
            if (result.isSuccess) {
                _uiState.update { it.copy(request = updatedRequest) }
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

    private fun loadRequestDetails() {
        if (!requestId.isNullOrEmpty()) {
            loadRequestById(requestId)
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
