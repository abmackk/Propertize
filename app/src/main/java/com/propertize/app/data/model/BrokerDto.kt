package com.propertize.app.data.model

import com.propertize.app.domain.model.Broker

data class BrokerDto(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val photoUrl: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val specialty: String = "",
    val bio: String = "",
    val activeListings: Int = 0
) {
    fun toDomain(): Broker {
        return Broker(
            id = id,
            name = name,
            phoneNumber = phoneNumber,
            photoUrl = photoUrl,
            rating = rating.toFloat(),
            reviewCount = reviewCount,
            specialty = specialty,
            bio = bio,
            activeListings = activeListings
        )
    }

    companion object {
        fun fromDomain(domain: Broker): BrokerDto {
            return BrokerDto(
                id = domain.id,
                name = domain.name,
                phoneNumber = domain.phoneNumber,
                photoUrl = domain.photoUrl,
                rating = domain.rating.toDouble(),
                reviewCount = domain.reviewCount,
                specialty = domain.specialty,
                bio = domain.bio,
                activeListings = domain.activeListings
            )
        }
    }
}
