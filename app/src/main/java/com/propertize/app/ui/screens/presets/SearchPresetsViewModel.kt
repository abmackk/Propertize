package com.propertize.app.ui.screens.presets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.SearchFilterPreset
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class SearchPresetsUiState(
    val presets: List<SearchFilterPreset> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class SearchPresetsViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchPresetsUiState())
    val uiState: StateFlow<SearchPresetsUiState> = _uiState.asStateFlow()

    init {
        loadPresets()
    }

    private fun loadPresets() {
        viewModelScope.launch {
            userRepository.getSearchPresets().collect { presets ->
                _uiState.value = SearchPresetsUiState(presets = presets, isLoading = false)
            }
        }
    }

    fun savePreset(preset: SearchFilterPreset) {
        viewModelScope.launch {
            val newPreset = preset.copy(
                id = UUID.randomUUID().toString(),
                userId = userRepository.getCurrentUserId(),
                createdAt = System.currentTimeMillis()
            )
            userRepository.saveSearchPreset(newPreset)
        }
    }

    fun deletePreset(presetId: String) {
        viewModelScope.launch {
            userRepository.deleteSearchPreset(presetId)
        }
    }
}