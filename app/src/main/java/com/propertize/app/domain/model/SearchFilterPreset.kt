package com.propertize.app.domain.model

data class SearchFilterPreset(
    val id: String = "",
    val userId: String = "",
    val name: String = "",
    val propertyType: PropertyType? = null,
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val location: String = "",
    val vastuOnly: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class PropertyRecommendation(
    val property: Property,
    val score: Float,
    val reason: String
)
