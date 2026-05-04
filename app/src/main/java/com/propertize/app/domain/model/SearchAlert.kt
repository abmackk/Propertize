package com.propertize.app.domain.model

data class SearchAlert(
    val id: String = "",
    val userId: String = "",
    val propertyType: PropertyType? = null,
    val minPrice: Long? = null,
    val maxPrice: Long? = null,
    val location: String = "",
    val vastuOnly: Boolean = false,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)