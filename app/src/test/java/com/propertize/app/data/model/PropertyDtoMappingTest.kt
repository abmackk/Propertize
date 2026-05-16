package com.propertize.app.data.model

import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PropertyDtoMappingTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = PropertyDto(
            id = "prop1",
            title = "Test Property",
            type = "flat",
            price = 5000000,
            location = "Nagpur",
            area = "1200",
            description = "A nice flat",
            imageUrls = listOf("https://example.com/img1.jpg"),
            facingDirection = "North",
            entranceDirection = "East",
            isVastuCompliant = true,
            brokerId = "broker1",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = "furnished",
            amenities = listOf("Parking", "Garden"),
            createdAt = 1714000000000L
        )

        val domain = dto.toDomain()

        assertEquals("prop1", domain.id)
        assertEquals("Test Property", domain.title)
        assertEquals(PropertyType.FLAT, domain.type)
        assertEquals(5000000, domain.price)
        assertEquals("Nagpur", domain.location)
        assertEquals("1200", domain.area)
        assertEquals("A nice flat", domain.description)
        assertEquals(listOf("https://example.com/img1.jpg"), domain.imageUrls)
        assertEquals("North", domain.vastu?.facingDirection)
        assertEquals("East", domain.vastu?.entranceDirection)
        assertEquals(true, domain.vastu?.isVastuCompliant)
        assertEquals("broker1", domain.brokerId)
        assertEquals(3, domain.bedrooms)
        assertEquals(2, domain.bathrooms)
        assertEquals("3BHK", domain.bhk)
        assertEquals(FurnishedStatus.FURNISHED, domain.furnished)
        assertEquals(listOf("Parking", "Garden"), domain.amenities)
        assertEquals(1714000000000L, domain.createdAt)
    }

    @Test
    fun `toDomain handles empty vastu`() {
        val dto = PropertyDto(
            id = "prop2",
            title = "No Vastu",
            type = "plot",
            price = 3000000,
            location = "Mumbai",
            area = "2000",
            facingDirection = null,
            entranceDirection = null,
            isVastuCompliant = null
        )

        val domain = dto.toDomain()
        assertNull(domain.vastu)
        assertEquals(PropertyType.PLOT, domain.type)
    }

    @Test
    fun `toDomain handles unknown type`() {
        val dto = PropertyDto(id = "prop3", type = "unknown", price = 1000000)
        val domain = dto.toDomain()
        assertEquals(PropertyType.FLAT, domain.type)
    }

    @Test
    fun `toDomain handles unknown furnished status`() {
        val dto = PropertyDto(id = "prop4", furnished = "unknown_status", price = 1000000)
        val domain = dto.toDomain()
        assertEquals(FurnishedStatus.UNFURNISHED, domain.furnished)
    }

    @Test
    fun `fromDomain maps all fields correctly`() {
        val domain = Property(
            id = "prop1",
            title = "Test Property",
            type = PropertyType.HOUSE,
            price = 8000000,
            location = "Delhi",
            area = "1500",
            description = "A nice house",
            imageUrls = listOf("https://example.com/house.jpg"),
            vastu = VastuDetails("South", "West", true),
            brokerId = "broker2",
            bedrooms = 4,
            bathrooms = 3,
            bhk = "4BHK",
            furnished = FurnishedStatus.SEMI_FURNISHED,
            amenities = listOf("Pool", "Garden"),
            createdAt = 1715000000000L
        )

        val dto = PropertyDto.fromDomain(domain)

        assertEquals("prop1", dto.id)
        assertEquals("Test Property", dto.title)
        assertEquals("house", dto.type)
        assertEquals(8000000, dto.price)
        assertEquals("Delhi", dto.location)
        assertEquals("1500", dto.area)
        assertEquals("broker2", dto.brokerId)
        assertEquals(4, dto.bedrooms)
        assertEquals(3, dto.bathrooms)
        assertEquals("4BHK", dto.bhk)
        assertEquals("SEMI_FURNISHED", dto.furnished)
        assertEquals(listOf("Pool", "Garden"), dto.amenities)
        assertEquals(1715000000000L, dto.createdAt)
    }

    @Test
    fun `roundtrip toDomain and fromDomain preserves data`() {
        val original = PropertyDto(
            id = "roundtrip1",
            title = "Round Trip",
            type = "flat",
            price = 6000000,
            location = "Pune",
            area = "1000",
            description = "Testing roundtrip",
            imageUrls = listOf("img1.jpg", "img2.jpg"),
            facingDirection = "North",
            entranceDirection = "North",
            isVastuCompliant = true,
            brokerId = "broker3",
            bedrooms = 2,
            bathrooms = 1,
            bhk = "2BHK",
            furnished = "furnished",
            amenities = listOf("Parking"),
            createdAt = 1716000000000L
        )

        val domain = original.toDomain()
        val dto = PropertyDto.fromDomain(domain)

        assertEquals(original.id, dto.id)
        assertEquals(original.title, dto.title)
        assertEquals(original.price, dto.price)
        assertEquals(original.location, dto.location)
        assertEquals(original.area, dto.area)
        assertEquals(original.description, dto.description)
        assertEquals(original.brokerId, dto.brokerId)
        assertEquals(original.bedrooms, dto.bedrooms)
        assertEquals(original.bathrooms, dto.bathrooms)
        assertEquals(original.bhk, dto.bhk)
        assertEquals(original.amenities, dto.amenities)
        assertEquals(original.createdAt, dto.createdAt)
    }

    @Test
    fun `toDomain without vastu returns null vastu`() {
        val dto = PropertyDto(
            id = "novastu",
            title = "No Vastu Property",
            type = "plot",
            price = 2000000,
            facingDirection = null,
            entranceDirection = null,
            isVastuCompliant = null
        )
        val domain = dto.toDomain()
        assertNull(domain.vastu)
    }

    @Test
    fun `fromDomain without vastu preserves null`() {
        val domain = Property(
            id = "novastu",
            title = "No Vastu",
            price = 2000000,
            vastu = null
        )
        val dto = PropertyDto.fromDomain(domain)
        assertNull(dto.facingDirection)
        assertNull(dto.entranceDirection)
        assertNull(dto.isVastuCompliant)
    }
}
