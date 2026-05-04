package com.propertize.app.ui.screens.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.SearchAlert
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SearchAlertsUiState(
    val isLoading: Boolean = false,
    val alerts: List<SearchAlert> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class SearchAlertsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(SearchAlertsUiState())
    val uiState: StateFlow<SearchAlertsUiState> = _uiState.asStateFlow()

    init {
        loadAlerts()
    }

    private fun loadAlerts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                userRepository.getSearchAlerts().collect { alerts ->
                    _uiState.update { it.copy(isLoading = false, alerts = alerts) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun createAlert(alert: SearchAlert) {
        viewModelScope.launch {
            try {
                val newAlert = alert.copy(
                    id = UUID.randomUUID().toString(),
                    userId = userRepository.getCurrentUserId(),
                    createdAt = System.currentTimeMillis()
                )
                userRepository.saveSearchAlert(newAlert)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun toggleAlert(alertId: String) {
        viewModelScope.launch {
            try {
                val alert = _uiState.value.alerts.find { it.id == alertId } ?: return@launch
                val updated = alert.copy(isActive = !alert.isActive)
                userRepository.saveSearchAlert(updated)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun deleteAlert(alertId: String) {
        viewModelScope.launch {
            try {
                userRepository.deleteSearchAlert(alertId)
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }
}
