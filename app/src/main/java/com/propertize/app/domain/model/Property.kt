package com.propertize.app.domain.model

data class Property(
    val id: String = "",
    val title: String = "",
    val type: PropertyType = PropertyType.FLAT,
    val price: Long = 0,
    val location: String = "",
    val area: String = "",
    val description: String = "",
    val imageUrls: List<String> = emptyList(),
    val vastu: VastuDetails? = null,
    val brokerId: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val bedrooms: Int = 0,
    val bathrooms: Int = 0,
    val bhk: String = "",
    val furnished: FurnishedStatus = FurnishedStatus.UNFURNISHED,
    val amenities: List<String> = emptyList(),
    val createdAt: Long = 0L
)

enum class PropertyType(val displayName: String) {
    PLOT("Plot/Land"),
    FLAT("Flat"),
    HOUSE("House")
}

enum class FurnishedStatus(val displayName: String) {
    FURNISHED("Furnished"),
    SEMI_FURNISHED("Semi-Furnished"),
    UNFURNISHED("Unfurnished")
}

data class VastuDetails(
    val facingDirection: String = "",
    val entranceDirection: String = "",
    val isVastuCompliant: Boolean = false
)