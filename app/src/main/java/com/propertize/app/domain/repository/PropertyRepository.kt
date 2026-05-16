package com.propertize.app.domain.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.propertize.app.domain.model.Property
import kotlinx.coroutines.flow.Flow

interface PropertyRepository {
    fun getProperties(): Flow<List<Property>>
    suspend fun getPropertiesPage(
        pageSize: Int = 10,
        lastDocument: DocumentSnapshot? = null
    ): Pair<List<Property>, DocumentSnapshot?>
    suspend fun getPropertyById(id: String): Property?
    suspend fun addProperty(property: Property): Boolean
    fun getPropertiesByBrokerId(brokerId: String): Flow<List<Property>>
}
