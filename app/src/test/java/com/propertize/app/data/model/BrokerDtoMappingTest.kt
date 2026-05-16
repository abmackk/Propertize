package com.propertize.app.data.model

import com.propertize.app.domain.model.Broker
import org.junit.Assert.assertEquals
import org.junit.Test

class BrokerDtoMappingTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = BrokerDto(
            id = "broker1",
            name = "Rajesh Sharma",
            phoneNumber = "+919876543210",
            photoUrl = "https://example.com/photo.jpg",
            rating = 4.5,
            reviewCount = 12,
            specialty = "Residential",
            bio = "Experienced broker in Nagpur",
            activeListings = 5
        )

        val domain = dto.toDomain()

        assertEquals("broker1", domain.id)
        assertEquals("Rajesh Sharma", domain.name)
        assertEquals("+919876543210", domain.phoneNumber)
        assertEquals("https://example.com/photo.jpg", domain.photoUrl)
        assertEquals(4.5f, domain.rating, 0.001f)
        assertEquals(12, domain.reviewCount)
        assertEquals("Residential", domain.specialty)
        assertEquals("Experienced broker in Nagpur", domain.bio)
        assertEquals(5, domain.activeListings)
    }

    @Test
    fun `toDomain handles empty fields`() {
        val dto = BrokerDto(id = "broker2", name = "", phoneNumber = "")

        val domain = dto.toDomain()

        assertEquals("broker2", domain.id)
        assertEquals("", domain.name)
        assertEquals("", domain.phoneNumber)
        assertEquals("", domain.photoUrl)
        assertEquals(0f, domain.rating, 0.001f)
        assertEquals(0, domain.reviewCount)
        assertEquals("", domain.specialty)
        assertEquals("", domain.bio)
        assertEquals(0, domain.activeListings)
    }

    @Test
    fun `fromDomain maps all fields correctly`() {
        val domain = Broker(
            id = "broker1",
            name = "Rajesh Sharma",
            phoneNumber = "+919876543210",
            photoUrl = "https://example.com/photo.jpg",
            rating = 4.5f,
            reviewCount = 12,
            specialty = "Residential",
            bio = "Experienced broker in Nagpur",
            activeListings = 5
        )

        val dto = BrokerDto.fromDomain(domain)

        assertEquals("broker1", dto.id)
        assertEquals("Rajesh Sharma", dto.name)
        assertEquals("+919876543210", dto.phoneNumber)
        assertEquals("https://example.com/photo.jpg", dto.photoUrl)
        assertEquals(4.5, dto.rating, 0.001)
        assertEquals(12, dto.reviewCount)
        assertEquals("Residential", dto.specialty)
        assertEquals("Experienced broker in Nagpur", dto.bio)
        assertEquals(5, dto.activeListings)
    }

    @Test
    fun `roundtrip toDomain and fromDomain preserves data`() {
        val original = BrokerDto(
            id = "roundtrip1",
            name = "Test Broker",
            phoneNumber = "+911234567890",
            photoUrl = "https://example.com/test.jpg",
            rating = 3.8,
            reviewCount = 7,
            specialty = "Commercial",
            bio = "Test broker bio",
            activeListings = 3
        )

        val domain = original.toDomain()
        val dto = BrokerDto.fromDomain(domain)

        assertEquals(original.id, dto.id)
        assertEquals(original.name, dto.name)
        assertEquals(original.phoneNumber, dto.phoneNumber)
        assertEquals(original.photoUrl, dto.photoUrl)
        assertEquals(original.rating, dto.rating, 0.001)
        assertEquals(original.reviewCount, dto.reviewCount)
        assertEquals(original.specialty, dto.specialty)
        assertEquals(original.bio, dto.bio)
        assertEquals(original.activeListings, dto.activeListings)
    }

    @Test
    fun `Broker data class equality works`() {
        val broker1 = Broker(id = "b1", name = "Test")
        val broker2 = Broker(id = "b1", name = "Test")
        val broker3 = Broker(id = "b2", name = "Test")

        assertEquals(broker1, broker2)
        assertEquals(broker1.hashCode(), broker2.hashCode())
        assert(broker1 != broker3)
    }
}
