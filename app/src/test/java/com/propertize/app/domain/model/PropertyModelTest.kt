package com.propertize.app.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PropertyModelTest {

    @Test
    fun `Property default values are correct`() {
        val property = Property()

        assertEquals("", property.id)
        assertEquals("", property.title)
        assertEquals(PropertyType.FLAT, property.type)
        assertEquals(0, property.price)
        assertEquals("", property.location)
        assertEquals(0, property.bedrooms)
        assertEquals(0, property.bathrooms)
        assertEquals(FurnishedStatus.UNFURNISHED, property.furnished)
        assertTrue(property.amenities.isEmpty())
        assertEquals(0L, property.createdAt)
    }

    @Test
    fun `Property with all fields constructs correctly`() {
        val property = Property(
            id = "prop1",
            title = "Luxury 3BHK",
            type = PropertyType.HOUSE,
            price = 8500000,
            location = "Civil Lines, Nagpur",
            area = "1450 sq ft",
            description = "Beautiful house",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = FurnishedStatus.SEMI_FURNISHED,
            amenities = listOf("Parking", "Garden"),
            createdAt = 1714800000000L
        )

        assertEquals("prop1", property.id)
        assertEquals("Luxury 3BHK", property.title)
        assertEquals(PropertyType.HOUSE, property.type)
        assertEquals(8500000, property.price)
        assertEquals(3, property.bedrooms)
        assertEquals(2, property.bathrooms)
        assertEquals("3BHK", property.bhk)
        assertEquals(FurnishedStatus.SEMI_FURNISHED, property.furnished)
        assertEquals(2, property.amenities.size)
        assertEquals(1714800000000L, property.createdAt)
    }

    @Test
    fun `PropertyType display names are correct`() {
        assertEquals("Plot/Land", PropertyType.PLOT.displayName)
        assertEquals("Flat", PropertyType.FLAT.displayName)
        assertEquals("House", PropertyType.HOUSE.displayName)
    }

    @Test
    fun `FurnishedStatus display names are correct`() {
        assertEquals("Furnished", FurnishedStatus.FURNISHED.displayName)
        assertEquals("Semi-Furnished", FurnishedStatus.SEMI_FURNISHED.displayName)
        assertEquals("Unfurnished", FurnishedStatus.UNFURNISHED.displayName)
    }

    @Test
    fun `VastuDetails default values`() {
        val vastu = VastuDetails()

        assertEquals("", vastu.facingDirection)
        assertEquals("", vastu.entranceDirection)
        assertFalse(vastu.isVastuCompliant)
    }
}
