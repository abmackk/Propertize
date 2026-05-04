package com.propertize.app.ui.screens.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.MonitoredLocation
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class LocationNotificationsUiState(
    val notificationsEnabled: Boolean = false,
    val locations: List<MonitoredLocation> = emptyList()
)

@HiltViewModel
class LocationNotificationsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LocationNotificationsUiState())
    val uiState: StateFlow<LocationNotificationsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            userRepository.getLocationAlertSettings().collect { settings ->
                _uiState.value = LocationNotificationsUiState(
                    notificationsEnabled = settings.first,
                    locations = settings.second
                )
            }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userRepository.setLocationAlertsEnabled(enabled)
            _uiState.value = _uiState.value.copy(notificationsEnabled = enabled)
        }
    }

    fun addLocation(name: String, radiusKm: Int) {
        viewModelScope.launch {
            val location = MonitoredLocation(UUID.randomUUID().toString(), name, radiusKm)
            userRepository.addMonitoredLocation(location)
            loadSettings()
        }
    }

    fun removeLocation(locationId: String) {
        viewModelScope.launch {
            userRepository.removeMonitoredLocation(locationId)
            loadSettings()
        }
    }
}