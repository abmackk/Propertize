package com.propertize.app.ui.screens.broker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Broker
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.repository.BrokerRepository
import com.propertize.app.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class BrokerListingsUiState(
    val brokers: List<Broker> = emptyList(),
    val brokerProperties: Map<String, List<Property>> = emptyMap(),
    val selectedBroker: Broker? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class BrokerListingsViewModel @Inject constructor(
    private val brokerRepository: BrokerRepository,
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    private val _selectedBroker = MutableStateFlow<Broker?>(null)

    val uiState: StateFlow<BrokerListingsUiState> = combine(
        propertyRepository.getProperties(),
        brokerRepository.getAllBrokers(),
        _selectedBroker
    ) { properties, brokers, selected ->
        val brokerProperties = properties.groupBy { it.brokerId }

        BrokerListingsUiState(
            brokers = brokers,
            brokerProperties = brokerProperties,
            selectedBroker = selected,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BrokerListingsUiState()
    )

    fun selectBroker(broker: Broker?) {
        _selectedBroker.value = broker
    }
}