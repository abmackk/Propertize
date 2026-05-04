package com.propertize.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.data.local.LocalStorageManager
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.repository.PropertyRepository
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val userName: String = "",
    val userPhone: String = "",
    val userType: String = "",
    val favorites: List<Property> = emptyList(),
    val recentlyViewed: List<Property> = emptyList(),
    val isDarkMode: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val localStorage: LocalStorageManager,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _userName = MutableStateFlow("")
    private val _userPhone = MutableStateFlow("")
    private val _userType = MutableStateFlow("")
    private val _uiState = MutableStateFlow(ProfileUiState())

    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val favoriteIds = userRepository.getFavoriteIds().first()
            val recentIds = userRepository.getRecentIds().first()
            val allProperties = propertyRepository.getProperties().first()

            val favorites = allProperties.filter { it.id in favoriteIds }
            val recentlyViewed = allProperties.filter { it.id in recentIds }

            _uiState.value = ProfileUiState(
                userName = localStorage.getUserName() ?: "User",
                userPhone = localStorage.getUserPhone() ?: "",
                userType = localStorage.getUserType() ?: "Buyer",
                favorites = favorites,
                recentlyViewed = recentlyViewed.reversed().take(10),
                isDarkMode = localStorage.isDarkMode().first(),
                isLoading = false
            )
        }
    }

    fun setUserInfo(name: String, phone: String, type: String) {
        _userName.value = name
        _userPhone.value = phone
        _userType.value = type
    }

    fun updateProfile(name: String, phone: String) {
        _userName.value = name
        _userPhone.value = phone
        viewModelScope.launch {
            localStorage.setUserName(name)
            localStorage.setUserPhone(phone)
            _uiState.value = _uiState.value.copy(userName = name, userPhone = phone)
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val currentMode = _uiState.value.isDarkMode
            localStorage.setDarkMode(!currentMode)
            _uiState.value = _uiState.value.copy(isDarkMode = !currentMode)
        }
    }

    fun removeFavorite(propertyId: String) {
        viewModelScope.launch {
            userRepository.toggleFavorite(propertyId)
            loadData()
        }
    }
}