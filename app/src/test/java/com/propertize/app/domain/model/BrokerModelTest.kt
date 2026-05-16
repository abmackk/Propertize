package com.propertize.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrokerModelTest {

    @Test
    fun `Broker default values are correct`() {
        val broker = Broker()

        assertEquals("", broker.id)
        assertEquals("", broker.name)
        assertEquals("", broker.phoneNumber)
        assertEquals("", broker.photoUrl)
        assertEquals(0f, broker.rating)
        assertEquals(0, broker.reviewCount)
        assertEquals("", broker.specialty)
        assertEquals("", broker.bio)
        assertEquals(0, broker.activeListings)
    }

    @Test
    fun `Broker with all fields constructs correctly`() {
        val broker = Broker(
            id = "broker1",
            name = "John Doe",
            phoneNumber = "+919876543210",
            photoUrl = "https://example.com/photo.jpg",
            rating = 4.5f,
            reviewCount = 25,
            specialty = "Residential Properties",
            bio = "Experienced broker with 10 years in real estate",
            activeListings = 15
        )

        assertEquals("broker1", broker.id)
        assertEquals("John Doe", broker.name)
        assertEquals(4.5f, broker.rating)
        assertEquals(25, broker.reviewCount)
        assertEquals(15, broker.activeListings)
    }
}
