package com.propertize.app.ui.screens.broker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Broker
import com.propertize.app.domain.model.BrokerReview
import com.propertize.app.domain.repository.BrokerRepository
import com.propertize.app.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class BrokerDetailUiState(
    val broker: Broker? = null,
    val reviews: List<BrokerReview> = emptyList(),
    val averageRating: Float = 0f,
    val isLoading: Boolean = true
)

@HiltViewModel
class BrokerDetailViewModel @Inject constructor(
    private val brokerRepository: BrokerRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrokerDetailUiState())
    val uiState: StateFlow<BrokerDetailUiState> = _uiState.asStateFlow()

    fun loadBroker(brokerId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            val broker = brokerRepository.getBrokerById(brokerId)
            userRepository.getBrokerReviews(brokerId).collect { reviews ->
                val avgRating = if (reviews.isNotEmpty()) reviews.map { it.rating }.average().toFloat() else 0f
                _uiState.value = BrokerDetailUiState(
                    broker = broker,
                    reviews = reviews,
                    averageRating = avgRating,
                    isLoading = false
                )
            }
        }
    }

    fun addReview(rating: Float, comment: String) {
        viewModelScope.launch {
            val review = BrokerReview(
                id = UUID.randomUUID().toString(),
                brokerId = _uiState.value.broker?.id ?: "",
                userId = userRepository.getCurrentUserId(),
                rating = rating,
                comment = comment,
                createdAt = System.currentTimeMillis()
            )
            userRepository.addBrokerReview(review)
            loadBroker(_uiState.value.broker?.id ?: "")
        }
    }
}