package com.propertize.app.ui.screens.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MapUiState(
    val isLoading: Boolean = false,
    val propertiesWithLocation: List<com.propertize.app.domain.model.Property> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadProperties()
    }

    private fun loadProperties() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                propertyRepository.getProperties().collect { properties ->
                    val withLocation = properties.filter { it.latitude != null && it.longitude != null }
                    _uiState.update { it.copy(isLoading = false, propertiesWithLocation = withLocation) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}