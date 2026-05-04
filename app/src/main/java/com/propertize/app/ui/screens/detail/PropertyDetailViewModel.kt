package com.propertize.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Broker
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.repository.BrokerRepository
import com.propertize.app.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PropertyDetailUiState(
    val isLoading: Boolean = false,
    val property: Property? = null,
    val broker: Broker? = null,
    val error: String? = null
)

@HiltViewModel
class PropertyDetailViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val brokerRepository: BrokerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PropertyDetailUiState())
    val uiState: StateFlow<PropertyDetailUiState> = _uiState.asStateFlow()

    fun loadProperty(propertyId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                propertyRepository.getPropertyById(propertyId)?.let { property ->
                    _uiState.update { it.copy(property = property, isLoading = false) }
                    property.brokerId.takeIf { it.isNotBlank() }?.let { brokerId ->
                        val broker = brokerRepository.getBrokerById(brokerId)
                        _uiState.update { it.copy(broker = broker) }
                    }
                } ?: run {
                    _uiState.update { it.copy(isLoading = false, error = "Property not found") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}