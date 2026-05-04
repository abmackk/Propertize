package com.propertize.app.domain.repository

import com.propertize.app.domain.model.Property
import kotlinx.coroutines.flow.Flow

interface PropertyRepository {
    fun getProperties(): Flow<List<Property>>
    suspend fun getPropertyById(id: String): Property?
}