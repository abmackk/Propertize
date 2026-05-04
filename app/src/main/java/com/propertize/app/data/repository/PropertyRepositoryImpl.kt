package com.propertize.app.data.repository

import com.propertize.app.data.firebase.FirebaseDataSource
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

    override suspend fun getPropertyById(id: String): Property? {
        return firebaseDataSource.getPropertyById(id)?.toDomain()
    }
}