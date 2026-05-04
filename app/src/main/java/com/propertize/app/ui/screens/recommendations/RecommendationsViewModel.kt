package com.propertize.app.ui.screens.recommendations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyRecommendation
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.repository.PropertyRepository
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecommendationsUiState(
    val recommendations: List<PropertyRecommendation> = emptyList(),
    val isLoading: Boolean = true,
    val hasPreferences: Boolean = false
)

@HiltViewModel
class RecommendationsViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecommendationsUiState())
    val uiState: StateFlow<RecommendationsUiState> = _uiState.asStateFlow()

    init {
        loadRecommendations()
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val favoriteIds = userRepository.getFavoriteIds().first()
            val allProperties = propertyRepository.getProperties().first()

            val favoriteProperties = allProperties.filter { it.id in favoriteIds }
            val recommendations = mutableListOf<PropertyRecommendation>()

            if (favoriteProperties.isNotEmpty()) {
                val preferredTypes = favoriteProperties.map { it.type }.groupingBy { it }.eachCount()
                val avgPrice = favoriteProperties.map { it.price }.average().takeIf { !it.isNaN() } ?: 0.0
                val preferredLocations = favoriteProperties.map { it.location }.groupingBy { it.split(",").first().trim() }.eachCount()

                allProperties.filter { it.id !in favoriteIds }.forEach { property ->
                    var score = 0f
                    val reasons = mutableListOf<String>()

                    val typeCount = preferredTypes[property.type] ?: 0
                    if (typeCount > 0) {
                        score += 25f
                        reasons.add("Matches your preferred type")
                    }

                    if (property.price in (avgPrice * 0.7).toLong()..(avgPrice * 1.3).toLong()) {
                        score += 25f
                        reasons.add("Within your budget")
                    }

                    val locationKey = property.location.split(",").first().trim()
                    if (preferredLocations.containsKey(locationKey)) {
                        score += 25f
                        reasons.add("In your preferred area")
                    }

                    if (favoriteProperties.any { it.vastu?.isVastuCompliant == true } && property.vastu?.isVastuCompliant == true) {
                        score += 25f
                        reasons.add("Vastu compliant like your favorites")
                    }

                    if (score >= 25f) {
                        recommendations.add(PropertyRecommendation(property, score, reasons.joinToString(" • ")))
                    }
                }
            } else {
                val popularProperties = allProperties.take(5)
                popularProperties.forEach { property ->
                    recommendations.add(PropertyRecommendation(property, 50f, "Popular property"))
                }
            }

            val sortedRecommendations = recommendations.sortedByDescending { it.score }.take(10)

            _uiState.value = RecommendationsUiState(
                recommendations = sortedRecommendations,
                isLoading = false,
                hasPreferences = favoriteProperties.isNotEmpty()
            )
        }
    }
}
