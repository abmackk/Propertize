package com.propertize.app.data.repository

import com.propertize.app.data.firebase.FirebaseDataSource
import com.propertize.app.data.model.BrokerDto
import com.propertize.app.data.model.PropertyDto
import com.propertize.app.domain.model.Broker
import com.propertize.app.domain.repository.BrokerRepository
import javax.inject.Inject

class BrokerRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource
) : BrokerRepository {

    override suspend fun getBrokerById(id: String): Broker? {
        return firebaseDataSource.getBrokerById(id)?.toDomain()
    }
}