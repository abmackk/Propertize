package com.propertize.app.data.model

import com.propertize.app.domain.model.Broker

data class BrokerDto(
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = ""
) {
    fun toDomain(): Broker {
        return Broker(
            id = id,
            name = name,
            phoneNumber = phoneNumber
        )
    }

    companion object {
        fun fromDomain(domain: Broker): BrokerDto {
            return BrokerDto(
                id = domain.id,
                name = domain.name,
                phoneNumber = domain.phoneNumber
            )
        }
    }
}