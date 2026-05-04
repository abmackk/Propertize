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
    private val _allBrokers = MutableStateFlow<List<Broker>>(emptyList())

    val uiState: StateFlow<BrokerListingsUiState> = combine(
        propertyRepository.getProperties(),
        _selectedBroker
    ) { properties, selected ->
        val brokerProperties = properties.groupBy { it.brokerId }

        BrokerListingsUiState(
            brokers = properties.mapNotNull { it.brokerId }
                .distinct()
                .mapNotNull { brokerId ->
                    Broker(
                        id = brokerId,
                        name = "Broker $brokerId",
                        phoneNumber = ""
                    )
                },
            brokerProperties = brokerProperties,
            selectedBroker = selected,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BrokerListingsUiState()
    )

    fun loadBrokers(brokers: List<Broker>) {
        _allBrokers.value = brokers
    }

    fun selectBroker(broker: Broker?) {
        _selectedBroker.value = broker
    }
}