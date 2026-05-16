package com.propertize.app.domain.model

data class Broker(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val photoUrl: String = "",
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val specialty: String = "",
    val bio: String = "",
    val activeListings: Int = 0
)