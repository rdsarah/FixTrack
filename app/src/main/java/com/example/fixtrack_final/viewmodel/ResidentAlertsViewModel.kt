package com.example.fixtrack_final.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fixtrack_final.data.UserPreferencesRepository
import com.example.fixtrack_final.database.entity.NotificationEntity
import com.example.fixtrack_final.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResidentAlertsUiState(
    val notifications: List<NotificationEntity> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class ResidentAlertsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResidentAlertsUiState())
    val uiState: StateFlow<ResidentAlertsUiState> = _uiState.asStateFlow()

    init {
        observeNotifications()
    }

    fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }

    private fun observeNotifications() {
        viewModelScope.launch {
            userPreferencesRepository.userIdFlow.collectLatest { userId ->
                if (!userId.isNullOrEmpty()) {
                    viewModelScope.launch {
                        notificationRepository.getNotificationsForUser(userId).collectLatest { list ->
                            _uiState.update { it.copy(notifications = list, isLoading = false) }
                        }
                    }
                    viewModelScope.launch {
                        notificationRepository.getUnreadCountForUser(userId).collectLatest { count ->
                            _uiState.update { it.copy(unreadCount = count) }
                        }
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
}
