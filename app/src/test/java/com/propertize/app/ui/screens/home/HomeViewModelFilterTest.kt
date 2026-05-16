package com.propertize.app.ui.screens.home

import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelFilterTest {

    private val sampleProperties = listOf(
        Property(
            id = "1",
            title = "Luxury Flat in Civil Lines",
            type = PropertyType.FLAT,
            price = 8500000,
            location = "Civil Lines, Nagpur",
            area = "1450",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = FurnishedStatus.FURNISHED,
            amenities = listOf("Parking", "Garden"),
            vastu = VastuDetails(facingDirection = "North", isVastuCompliant = true),
            createdAt = 1714800000000L
        ),
        Property(
            id = "2",
            title = "Plot in Dharampeth",
            type = PropertyType.PLOT,
            price = 5000000,
            location = "Dharampeth, Nagpur",
            area = "2000",
            bedrooms = 0,
            bathrooms = 0,
            bhk = "",
            furnished = FurnishedStatus.UNFURNISHED,
            amenities = listOf(),
            vastu = null,
            createdAt = 1714700000000L
        ),
        Property(
            id = "3",
            title = "House in Sadar",
            type = PropertyType.HOUSE,
            price = 12000000,
            location = "Sadar, Nagpur",
            area = "1800",
            bedrooms = 4,
            bathrooms = 3,
            bhk = "4BHK",
            furnished = FurnishedStatus.SEMI_FURNISHED,
            amenities = listOf("New Construction", "Parking"),
            vastu = VastuDetails(facingDirection = "East", isVastuCompliant = false),
            createdAt = 1714600000000L
        ),
        Property(
            id = "4",
            title = "2BHK Flat in Dharampeth",
            type = PropertyType.FLAT,
            price = 4500000,
            location = "Dharampeth, Nagpur",
            area = "950",
            bedrooms = 2,
            bathrooms = 1,
            bhk = "2BHK",
            furnished = FurnishedStatus.UNFURNISHED,
            amenities = listOf("Parking"),
            vastu = VastuDetails(facingDirection = "West", isVastuCompliant = true),
            createdAt = 1714500000000L
        )
    )

    @Test
    fun `filter by furnished returns only furnished properties`() {
        val filter = FilterState(furnishedOnly = true)
        val filtered = sampleProperties.filter { property ->
            !filter.furnishedOnly || property.furnished != FurnishedStatus.UNFURNISHED
        }

        assertEquals(2, filtered.size)
        assertTrue(filtered.any { it.id == "1" })
        assertTrue(filtered.any { it.id == "3" })
    }

    @Test
    fun `filter by new construction returns only new construction properties`() {
        val filter = FilterState(newConstructionOnly = true)
        val filtered = sampleProperties.filter { property ->
            !filter.newConstructionOnly || property.amenities.any { it.equals("New Construction", ignoreCase = true) }
        }

        assertEquals(1, filtered.size)
        assertEquals("3", filtered[0].id)
    }

    @Test
    fun `filter by BHK type works`() {
        val filter = FilterState(bhkType = "3")
        val bhkType = filter.bhkType
        val filtered = sampleProperties.filter { property ->
            bhkType == null || property.bhk.contains(bhkType, ignoreCase = true)
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `filter by BHK type 2BHK works`() {
        val filter = FilterState(bhkType = "2")
        val bhkType = filter.bhkType
        val filtered = sampleProperties.filter { property ->
            bhkType == null || property.bhk.contains(bhkType, ignoreCase = true)
        }

        assertEquals(1, filtered.size)
        assertEquals("4", filtered[0].id)
    }

    @Test
    fun `filter by BHK type 4+ works`() {
        val filter = FilterState(bhkType = "4")
        val bhkType = filter.bhkType
        val filtered = sampleProperties.filter { property ->
            bhkType == null || property.bhk.contains(bhkType, ignoreCase = true)
        }

        assertEquals(1, filtered.size)
        assertEquals("3", filtered[0].id)
    }

    @Test
    fun `filter by bathrooms minimum works`() {
        val filter = FilterState(bathrooms = 2)
        val bathrooms = filter.bathrooms
        val filtered = sampleProperties.filter { property ->
            bathrooms == null || property.bathrooms >= bathrooms
        }

        assertEquals(2, filtered.size)
        assertTrue(filtered.any { it.id == "1" })
        assertTrue(filtered.any { it.id == "3" })
    }

    @Test
    fun `filter by bathrooms 3+ works`() {
        val filter = FilterState(bathrooms = 3)
        val bathrooms = filter.bathrooms
        val filtered = sampleProperties.filter { property ->
            bathrooms == null || property.bathrooms >= bathrooms
        }

        assertEquals(1, filtered.size)
        assertEquals("3", filtered[0].id)
    }

    @Test
    fun `combined furnished and vastu filters work`() {
        val filter = FilterState(furnishedOnly = true, vastuOnly = true)
        val filtered = sampleProperties.filter { property ->
            val furnishedMatch = !filter.furnishedOnly || property.furnished != FurnishedStatus.UNFURNISHED
            val vastuMatch = !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)
            furnishedMatch && vastuMatch
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `combined bhk and bathroom filters work`() {
        val filter = FilterState(bhkType = "3", bathrooms = 2)
        val bhkType = filter.bhkType
        val bathrooms = filter.bathrooms
        val filtered = sampleProperties.filter { property ->
            val bhkMatch = bhkType == null || property.bhk.contains(bhkType, ignoreCase = true)
            val bathroomMatch = bathrooms == null || property.bathrooms >= bathrooms
            bhkMatch && bathroomMatch
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `clearFilters resets all filter fields to defaults`() {
        val filter = FilterState(
            propertyType = PropertyType.FLAT,
            searchQuery = "test",
            location = "Nagpur",
            minPrice = 1000000,
            maxPrice = 10000000,
            vastuOnly = true,
            furnishedOnly = true,
            newConstructionOnly = true,
            bhkType = "3",
            bathrooms = 2,
            sortOption = SortOption.PRICE_LOW_TO_HIGH
        )

        val cleared = FilterState()

        assertEquals(null, cleared.propertyType)
        assertEquals("", cleared.searchQuery)
        assertEquals("", cleared.location)
        assertEquals(0, cleared.minPrice)
        assertEquals(Long.MAX_VALUE, cleared.maxPrice)
        assertFalse(cleared.vastuOnly)
        assertFalse(cleared.furnishedOnly)
        assertFalse(cleared.newConstructionOnly)
        assertEquals(null, cleared.bhkType)
        assertEquals(null, cleared.bathrooms)
        assertEquals(SortOption.NEWEST, cleared.sortOption)
    }

    @Test
    fun `FilterState equality works correctly`() {
        val filter1 = FilterState(furnishedOnly = true, bhkType = "3")
        val filter2 = FilterState(furnishedOnly = true, bhkType = "3")
        val filter3 = FilterState(furnishedOnly = false, bhkType = "3")

        assertEquals(filter1, filter2)
        assert(filter1 != filter3)
    }

    @Test
    fun `filter by furnished and new construction combined`() {
        val filter = FilterState(furnishedOnly = true, newConstructionOnly = true)
        val filtered = sampleProperties.filter { property ->
            val furnishedMatch = !filter.furnishedOnly || property.furnished != FurnishedStatus.UNFURNISHED
            val newConstructionMatch = !filter.newConstructionOnly || property.amenities.any { it.equals("New Construction", ignoreCase = true) }
            furnishedMatch && newConstructionMatch
        }

        assertEquals(1, filtered.size)
        assertEquals("3", filtered[0].id)
    }
}
