package com.propertize.app.ui.screens.home

import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterLogicTest {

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
            vastu = VastuDetails(facingDirection = "East", isVastuCompliant = false),
            createdAt = 1714600000000L
        )
    )

    @Test
    fun `filter by property type works`() {
        val filter = FilterState(propertyType = PropertyType.FLAT)
        val filtered = sampleProperties.filter { property ->
            filter.propertyType == null || property.type == filter.propertyType
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `filter by search query works`() {
        val filter = FilterState(searchQuery = "Civil Lines")
        val filtered = sampleProperties.filter { property ->
            filter.searchQuery.isEmpty() ||
                    property.title.contains(filter.searchQuery, ignoreCase = true) ||
                    property.location.contains(filter.searchQuery, ignoreCase = true)
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `filter by price range works`() {
        val filter = FilterState(minPrice = 6000000, maxPrice = 10000000)
        val filtered = sampleProperties.filter { property ->
            property.price in filter.minPrice..filter.maxPrice
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `filter by vastu compliance works`() {
        val filter = FilterState(vastuOnly = true)
        val filtered = sampleProperties.filter { property ->
            !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `sort by price low to high works`() {
        val sorted = sampleProperties.sortedWith(compareBy { it.price })

        assertEquals("2", sorted[0].id)
        assertEquals("1", sorted[1].id)
        assertEquals("3", sorted[2].id)
    }

    @Test
    fun `sort by price high to low works`() {
        val sorted = sampleProperties.sortedWith(compareBy { -it.price })

        assertEquals("3", sorted[0].id)
        assertEquals("1", sorted[1].id)
        assertEquals("2", sorted[2].id)
    }

    @Test
    fun `sort by newest works`() {
        val sorted = sampleProperties.sortedWith(compareBy { -it.createdAt })

        assertEquals("1", sorted[0].id)
        assertEquals("2", sorted[1].id)
        assertEquals("3", sorted[2].id)
    }

    @Test
    fun `combined filters work correctly`() {
        val filter = FilterState(
            propertyType = PropertyType.FLAT,
            searchQuery = "Civil Lines",
            minPrice = 5000000,
            maxPrice = 10000000,
            vastuOnly = true
        )

        val filtered = sampleProperties.filter { property ->
            val typeMatch = filter.propertyType == null || property.type == filter.propertyType
            val searchMatch = filter.searchQuery.isEmpty() ||
                    property.title.contains(filter.searchQuery, ignoreCase = true) ||
                    property.location.contains(filter.searchQuery, ignoreCase = true)
            val priceMatch = property.price in filter.minPrice..filter.maxPrice
            val vastuMatch = !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)

            typeMatch && searchMatch && priceMatch && vastuMatch
        }

        assertEquals(1, filtered.size)
        assertEquals("1", filtered[0].id)
    }

    @Test
    fun `no filters returns all properties`() {
        val filter = FilterState()
        val filtered = sampleProperties.filter { property ->
            val typeMatch = filter.propertyType == null || property.type == filter.propertyType
            val searchMatch = filter.searchQuery.isEmpty() ||
                    property.title.contains(filter.searchQuery, ignoreCase = true)
            val priceMatch = property.price in filter.minPrice..filter.maxPrice
            val vastuMatch = !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)

            typeMatch && searchMatch && priceMatch && vastuMatch
        }

        assertEquals(3, filtered.size)
    }

    @Test
    fun `getSortLabel returns correct labels`() {
        assertEquals("Newest First", getSortLabel(SortOption.NEWEST))
        assertEquals("Price: Low to High", getSortLabel(SortOption.PRICE_LOW_TO_HIGH))
        assertEquals("Price: High to Low", getSortLabel(SortOption.PRICE_HIGH_TO_LOW))
        assertEquals("Area: Low to High", getSortLabel(SortOption.AREA_LOW_TO_HIGH))
        assertEquals("Area: High to Low", getSortLabel(SortOption.AREA_HIGH_TO_LOW))
    }
}
