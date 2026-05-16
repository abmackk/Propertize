package com.propertize.app.integration

import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import com.propertize.app.ui.screens.home.FilterState
import com.propertize.app.ui.screens.home.SortOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FilterPipelineIntegrationTest {

    private val testProperties = listOf(
        Property(
            id = "prop1",
            title = "Luxury 3BHK Flat in Civil Lines",
            type = PropertyType.FLAT,
            price = 8500000,
            location = "Civil Lines, Nagpur",
            area = "1450",
            description = "Premium flat with modern amenities",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = FurnishedStatus.FURNISHED,
            amenities = listOf("Parking", "Garden", "Gym"),
            vastu = VastuDetails(facingDirection = "North", entranceDirection = "North", isVastuCompliant = true),
            latitude = 21.1458,
            longitude = 79.0882,
            createdAt = 1714800000000L
        ),
        Property(
            id = "prop2",
            title = "2000 sq ft Plot in Dharampeth",
            type = PropertyType.PLOT,
            price = 5000000,
            location = "Dharampeth, Nagpur",
            area = "2000",
            description = "Residential plot in prime location",
            bedrooms = 0,
            bathrooms = 0,
            bhk = "",
            furnished = FurnishedStatus.UNFURNISHED,
            amenities = listOf(),
            vastu = null,
            createdAt = 1714700000000L
        ),
        Property(
            id = "prop3",
            title = "4BHK Villa in Sadar",
            type = PropertyType.HOUSE,
            price = 15000000,
            location = "Sadar, Nagpur",
            area = "2500",
            description = "Spacious villa with garden",
            bedrooms = 4,
            bathrooms = 3,
            bhk = "4BHK",
            furnished = FurnishedStatus.SEMI_FURNISHED,
            amenities = listOf("New Construction", "Parking", "Garden", "Pool"),
            vastu = VastuDetails(facingDirection = "East", entranceDirection = "East", isVastuCompliant = false),
            latitude = 21.1610,
            longitude = 79.1090,
            createdAt = 1714600000000L
        ),
        Property(
            id = "prop4",
            title = "2BHK Flat in Dharampeth",
            type = PropertyType.FLAT,
            price = 4500000,
            location = "Dharampeth, Nagpur",
            area = "950",
            description = "Affordable 2BHK flat",
            bedrooms = 2,
            bathrooms = 1,
            bhk = "2BHK",
            furnished = FurnishedStatus.UNFURNISHED,
            amenities = listOf("Parking"),
            vastu = VastuDetails(facingDirection = "West", entranceDirection = "West", isVastuCompliant = true),
            createdAt = 1714500000000L
        ),
        Property(
            id = "prop5",
            title = "1BHK Studio in Civil Lines",
            type = PropertyType.FLAT,
            price = 3000000,
            location = "Civil Lines, Nagpur",
            area = "600",
            description = "Compact studio apartment",
            bedrooms = 1,
            bathrooms = 1,
            bhk = "1BHK",
            furnished = FurnishedStatus.FURNISHED,
            amenities = listOf("Gym"),
            vastu = VastuDetails(facingDirection = "South", entranceDirection = "South", isVastuCompliant = true),
            createdAt = 1714400000000L
        ),
        Property(
            id = "prop6",
            title = "Independent House in Manish Nagar",
            type = PropertyType.HOUSE,
            price = 9500000,
            location = "Manish Nagar, Nagpur",
            area = "1800",
            description = "Independent house with parking",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = FurnishedStatus.SEMI_FURNISHED,
            amenities = listOf("Parking", "Garden"),
            vastu = VastuDetails(facingDirection = "North", entranceDirection = "North", isVastuCompliant = true),
            createdAt = 1714300000000L
        )
    )

    private fun applyFilters(properties: List<Property>, filter: FilterState): List<Property> {
        val bhkType = filter.bhkType
        val bathrooms = filter.bathrooms
        return properties.filter { property ->
            val typeMatch = filter.propertyType == null || property.type == filter.propertyType
            val searchMatch = filter.searchQuery.isEmpty() ||
                    property.title.contains(filter.searchQuery, ignoreCase = true) ||
                    property.location.contains(filter.searchQuery, ignoreCase = true) ||
                    property.description.contains(filter.searchQuery, ignoreCase = true)
            val locationMatch = filter.location.isEmpty() ||
                    property.location.contains(filter.location, ignoreCase = true)
            val priceMatch = property.price in filter.minPrice..filter.maxPrice
            val vastuMatch = !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)
            val furnishedMatch = !filter.furnishedOnly || property.furnished != FurnishedStatus.UNFURNISHED
            val newConstructionMatch = !filter.newConstructionOnly || property.amenities.any { it.equals("New Construction", ignoreCase = true) }
            val bhkMatch = bhkType == null || property.bhk.contains(bhkType, ignoreCase = true)
            val bathroomMatch = bathrooms == null || property.bathrooms >= bathrooms

            typeMatch && searchMatch && locationMatch && priceMatch && vastuMatch && furnishedMatch && newConstructionMatch && bhkMatch && bathroomMatch
        }.sortedWith(compareBy {
            when (filter.sortOption) {
                SortOption.NEWEST -> -it.createdAt
                SortOption.PRICE_LOW_TO_HIGH -> it.price
                SortOption.PRICE_HIGH_TO_LOW -> -it.price
                SortOption.AREA_LOW_TO_HIGH -> it.area.toIntOrNull() ?: 0
                SortOption.AREA_HIGH_TO_LOW -> -(it.area.toIntOrNull() ?: 0)
            }
        })
    }

    @Test
    fun `full pipeline - search for Civil Lines flats`() {
        val filter = FilterState(
            propertyType = PropertyType.FLAT,
            searchQuery = "Civil Lines"
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(2, result.size)
        assertTrue(result.all { it.type == PropertyType.FLAT })
        assertTrue(result.all { it.location.contains("Civil Lines", ignoreCase = true) })
    }

    @Test
    fun `full pipeline - furnished 3BHK with parking`() {
        val filter = FilterState(
            bhkType = "3",
            furnishedOnly = true
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(2, result.size)
        assertTrue(result.any { it.id == "prop1" })
        assertTrue(result.any { it.id == "prop6" })
    }

    @Test
    fun `full pipeline - price range filter with sorting`() {
        val filter = FilterState(
            minPrice = 4000000,
            maxPrice = 10000000,
            sortOption = SortOption.PRICE_LOW_TO_HIGH
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(4, result.size)
        assertTrue(result[0].price <= result[1].price)
        assertTrue(result[1].price <= result[2].price)
        assertTrue(result[2].price <= result[3].price)
    }

    @Test
    fun `full pipeline - vastu compliant properties in specific location`() {
        val filter = FilterState(
            vastuOnly = true,
            location = "Dharampeth"
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(1, result.size)
        assertEquals("prop4", result[0].id)
    }

    @Test
    fun `full pipeline - new construction houses`() {
        val filter = FilterState(
            propertyType = PropertyType.HOUSE,
            newConstructionOnly = true
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(1, result.size)
        assertEquals("prop3", result[0].id)
    }

    @Test
    fun `full pipeline - complex multi-filter scenario`() {
        val filter = FilterState(
            propertyType = PropertyType.FLAT,
            minPrice = 3000000,
            maxPrice = 9000000,
            furnishedOnly = true,
            vastuOnly = true,
            sortOption = SortOption.PRICE_HIGH_TO_LOW
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(2, result.size)
        assertTrue(result.all { it.type == PropertyType.FLAT })
        assertTrue(result.all { it.furnished != FurnishedStatus.UNFURNISHED })
        assertTrue(result.all { it.vastu?.isVastuCompliant == true })
        assertTrue(result[0].price >= result[1].price)
    }

    @Test
    fun `full pipeline - bathroom filter returns properties with minimum bathrooms`() {
        val filter = FilterState(bathrooms = 2)
        val result = applyFilters(testProperties, filter)

        assertEquals(3, result.size)
        assertTrue(result.all { it.bathrooms >= 2 })
    }

    @Test
    fun `full pipeline - sort by area high to low`() {
        val filter = FilterState(sortOption = SortOption.AREA_HIGH_TO_LOW)
        val result = applyFilters(testProperties, filter)

        assertEquals(6, result.size)
        assertTrue(result[0].area.toIntOrNull() ?: 0 >= result[1].area.toIntOrNull() ?: 0)
        assertTrue(result[1].area.toIntOrNull() ?: 0 >= result[2].area.toIntOrNull() ?: 0)
    }

    @Test
    fun `full pipeline - search by description content`() {
        val filter = FilterState(searchQuery = "villa")
        val result = applyFilters(testProperties, filter)

        assertEquals(1, result.size)
        assertEquals("prop3", result[0].id)
    }

    @Test
    fun `full pipeline - empty result when no matches`() {
        val filter = FilterState(
            propertyType = PropertyType.PLOT,
            furnishedOnly = true
        )
        val result = applyFilters(testProperties, filter)

        assertEquals(0, result.size)
    }

    @Test
    fun `full pipeline - progressive filter narrowing`() {
        val noFilter = applyFilters(testProperties, FilterState())
        val typeFiltered = applyFilters(testProperties, FilterState(propertyType = PropertyType.FLAT))
        val typeAndLocation = applyFilters(testProperties, FilterState(propertyType = PropertyType.FLAT, location = "Civil Lines"))
        val typeAndLocationAndPrice = applyFilters(testProperties, FilterState(propertyType = PropertyType.FLAT, location = "Civil Lines", maxPrice = 5000000))

        assertTrue(noFilter.size >= typeFiltered.size)
        assertTrue(typeFiltered.size >= typeAndLocation.size)
        assertTrue(typeAndLocation.size >= typeAndLocationAndPrice.size)
    }

    @Test
    fun `full pipeline - clear filters returns to original state`() {
        val filtered = applyFilters(testProperties, FilterState(propertyType = PropertyType.FLAT, vastuOnly = true))
        val cleared = applyFilters(testProperties, FilterState())

        assertTrue(filtered.size < cleared.size)
        assertEquals(testProperties.size, cleared.size)
    }
}
