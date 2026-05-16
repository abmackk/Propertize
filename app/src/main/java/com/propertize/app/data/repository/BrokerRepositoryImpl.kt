package com.propertize.app.data.repository

import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.domain.model.Broker
import com.propertize.app.domain.repository.BrokerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BrokerRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : BrokerRepository {

    override fun getAllBrokers(): Flow<List<Broker>> {
        return firebaseDataSource.getBrokers().map { dtos ->
            dtos.map { it.toDomain() }
        }
    }

    override suspend fun getBrokerById(id: String): Broker? {
        return firebaseDataSource.getBrokerById(id)?.toDomain()
    }
}
