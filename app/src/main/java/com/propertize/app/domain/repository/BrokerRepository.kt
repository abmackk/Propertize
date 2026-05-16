package com.propertize.app.domain.repository

import com.propertize.app.domain.model.Broker
import kotlinx.coroutines.flow.Flow

interface BrokerRepository {
    fun getAllBrokers(): Flow<List<Broker>>
    suspend fun getBrokerById(id: String): Broker?
}