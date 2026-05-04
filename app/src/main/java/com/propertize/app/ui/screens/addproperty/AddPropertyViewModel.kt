package com.propertize.app.ui.screens.addproperty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.data.model.PropertyDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddPropertyUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class AddPropertyViewModel @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPropertyUiState())
    val uiState: StateFlow<AddPropertyUiState> = _uiState.asStateFlow()

    fun addProperty(
        title: String,
        propertyType: String,
        price: Long,
        location: String,
        area: String,
        description: String,
        facingDirection: String?,
        entranceDirection: String?,
        isVastuCompliant: Boolean,
        imageUrls: List<String>,
        brokerId: String
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val property = PropertyDto(
                    id = "",
                    title = title,
                    type = propertyType,
                    price = price,
                    location = location,
                    area = area,
                    description = description,
                    imageUrls = imageUrls,
                    facingDirection = facingDirection,
                    entranceDirection = entranceDirection,
                    isVastuCompliant = isVastuCompliant,
                    brokerId = brokerId
                )
                val success = firebaseDataSource.addProperty(property)
                if (success) {
                    _uiState.value = _uiState.value.copy(isLoading = false, isSuccess = true)
                } else {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = "Failed to add property")
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = e.message ?: "Error")
            }
        }
    }
}