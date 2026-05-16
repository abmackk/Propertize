package com.propertize.app.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.data.model.PropertyDto
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.repository.PropertyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PropertyRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : PropertyRepository {

    override fun getProperties(): Flow<List<Property>> {
        return firebaseDataSource.getProperties().map { dtos ->
            dtos.map { it.toDomain() }
        }
    }

    override suspend fun getPropertiesPage(
        pageSize: Int,
        lastDocument: DocumentSnapshot?
    ): Pair<List<Property>, DocumentSnapshot?> {
        val result = firebaseDataSource.getPropertiesPage(pageSize, lastDocument)
        val properties = result.properties.map { it.toDomain() }
        return properties to result.lastDocument
    }

    override suspend fun getPropertyById(id: String): Property? {
        return firebaseDataSource.getPropertyById(id)?.toDomain()
    }

    override suspend fun addProperty(property: Property): Boolean {
        val dto = PropertyDto.fromDomain(property)
        return firebaseDataSource.addProperty(dto)
    }

    override fun getPropertiesByBrokerId(brokerId: String): Flow<List<Property>> {
        return firebaseDataSource.getPropertiesByBrokerId(brokerId).map { dtos ->
            dtos.map { it.toDomain() }
        }
    }
}
