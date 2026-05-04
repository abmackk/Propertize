package com.propertize.app.domain.model

data class BrokerReview(
    val id: String = "",
    val brokerId: String = "",
    val userId: String = "",
    val rating: Float = 0f,
    val comment: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class BrokerWithReviews(
    val broker: Broker,
    val reviews: List<BrokerReview>,
    val averageRating: Float
)
