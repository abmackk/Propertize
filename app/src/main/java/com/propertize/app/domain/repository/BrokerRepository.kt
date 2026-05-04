package com.propertize.app.domain.repository

import com.propertize.app.domain.model.Broker

interface BrokerRepository {
    suspend fun getBrokerById(id: String): Broker?
}