package com.propertize.app.data.model

import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails

data class PropertyDto(
    val id: String = "",
    val title: String = "",
    val type: String = "",
    val price: Long = 0,
    val location: String = "",
    val area: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val facingDirection: String? = null,
    val entranceDirection: String? = null,
    val isVastuCompliant: Boolean? = null,
    val brokerId: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val bhk: String = "",
    val furnished: String = "",
    val amenities: List<String> = emptyList(),
    val createdAt: Long = 0L
) {
    fun toDomain(): Property {
        return Property(
            id = id,
            title = title,
            type = PropertyType.entries.find { it.name.equals(type, ignoreCase = true) } ?: PropertyType.FLAT,
            price = price,
            location = location,
            area = area,
            description = description,
            imageUrls = imageUrls,
            vastu = if (facingDirection != null || entranceDirection != null) {
                VastuDetails(
                    facingDirection = facingDirection ?: "",
                    entranceDirection = entranceDirection ?: "",
                    isVastuCompliant = isVastuCompliant ?: false
                )
            } else null,
            brokerId = brokerId,
            latitude = latitude,
            longitude = longitude,
            bedrooms = bedrooms,
            bathrooms = bathrooms,
            bhk = bhk,
            furnished = FurnishedStatus.entries.find { it.name.equals(furnished, ignoreCase = true) } ?: FurnishedStatus.UNFURNISHED,
            amenities = amenities,
            createdAt = createdAt
        )
    }

    companion object {
        fun fromDomain(domain: Property): PropertyDto {
            return PropertyDto(
                id = domain.id,
                title = domain.title,
                type = domain.type.name.lowercase(),
                price = domain.price,
                location = domain.location,
                area = domain.area,
                description = domain.description,
                imageUrls = domain.imageUrls,
                facingDirection = domain.vastu?.facingDirection,
                entranceDirection = domain.vastu?.entranceDirection,
                isVastuCompliant = domain.vastu?.isVastuCompliant,
                brokerId = domain.brokerId,
                latitude = domain.latitude,
                longitude = domain.longitude,
                bedrooms = domain.bedrooms,
                bathrooms = domain.bathrooms,
                bhk = domain.bhk,
                furnished = domain.furnished.name,
                amenities = domain.amenities,
                createdAt = domain.createdAt
            )
        }
    }
}
