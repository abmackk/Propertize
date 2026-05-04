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
    val longitude: Double? = null
)

enum class PropertyType(val displayName: String) {
    PLOT("Plot/Land"),
    FLAT("Flat"),
    HOUSE("House")
}

data class VastuDetails(
    val facingDirection: String = "",
    val entranceDirection: String = "",
    val isVastuCompliant: Boolean = false
)