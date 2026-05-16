package com.propertize.app.ui.screens.addproperty

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import com.propertize.app.domain.repository.PropertyRepository
import com.propertize.app.domain.repository.UserRepository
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
    private val propertyRepository: PropertyRepository,
    private val userRepository: UserRepository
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
        imageUrls: List<String>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val brokerId = userRepository.getCurrentUserId()
                val type = PropertyType.entries.find { it.name == propertyType } ?: PropertyType.FLAT
                val vastu = if (facingDirection != null || entranceDirection != null) {
                    VastuDetails(
                        facingDirection = facingDirection ?: "",
                        entranceDirection = entranceDirection ?: "",
                        isVastuCompliant = isVastuCompliant
                    )
                } else null

                val property = Property(
                    id = "",
                    title = title,
                    type = type,
                    price = price,
                    location = location,
                    area = area,
                    description = description,
                    imageUrls = imageUrls,
                    vastu = vastu,
                    brokerId = brokerId
                )
                val success = propertyRepository.addProperty(property)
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
