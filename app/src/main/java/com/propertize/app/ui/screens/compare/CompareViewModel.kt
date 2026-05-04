package com.propertize.app.ui.screens.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.repository.PropertyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class CompareUiState(
    val properties: List<Property> = emptyList(),
    val selectedIds: Set<String> = emptySet(),
    val comparedProperties: List<Property> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class CompareViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository
) : ViewModel() {

    private val _selectedIds = MutableStateFlow<Set<String>>(emptySet())

    val uiState: StateFlow<CompareUiState> = combine(
        propertyRepository.getProperties(),
        _selectedIds
    ) { properties, selected ->
        val compared = properties.filter { it.id in selected }

        CompareUiState(
            properties = properties,
            selectedIds = selected,
            comparedProperties = compared,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CompareUiState()
    )

    fun togglePropertySelection(propertyId: String) {
        val current = _selectedIds.value
        _selectedIds.value = when {
            propertyId in current -> current - propertyId
            current.size >= 3 -> current // Max 3 properties
            else -> current + propertyId
        }
    }

    fun clearSelection() {
        _selectedIds.value = emptySet()
    }
}