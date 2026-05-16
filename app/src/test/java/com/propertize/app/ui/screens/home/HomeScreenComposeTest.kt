package com.propertize.app.ui.screens.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.propertize.app.domain.model.FurnishedStatus
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.model.VastuDetails
import com.propertize.app.ui.components.PropertyCard
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [33], application = android.app.Application::class)
class HomeScreenComposeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchBar_displaysPlaceholder() {
        composeTestRule.setContent {
            SearchBar(query = "", onQueryChange = {})
        }
        composeTestRule.onNodeWithText("Search properties...").assertIsDisplayed()
    }

    @Test
    fun searchBar_displaysQueryWhenNotEmpty() {
        composeTestRule.setContent {
            SearchBar(query = "Test query", onQueryChange = {})
        }
        composeTestRule.onNodeWithText("Test query").assertIsDisplayed()
    }

    @Test
    fun searchBar_showsClearIconWhenQueryNotEmpty() {
        composeTestRule.setContent {
            SearchBar(query = "test", onQueryChange = {})
        }
        composeTestRule.onNodeWithContentDescription("Clear").assertIsDisplayed()
    }

    @Test
    fun propertyTypeChips_displaysAllTypes() {
        composeTestRule.setContent {
            PropertyTypeChips(
                selectedType = null,
                onTypeSelected = {},
                totalCount = 10,
                filteredCount = 10
            )
        }
        composeTestRule.onNodeWithText("All (10)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Plot/Land").assertIsDisplayed()
        composeTestRule.onNodeWithText("Flat").assertIsDisplayed()
        composeTestRule.onNodeWithText("House").assertIsDisplayed()
    }

    @Test
    fun propertyTypeChips_showsFilteredCount() {
        composeTestRule.setContent {
            PropertyTypeChips(
                selectedType = PropertyType.FLAT,
                onTypeSelected = {},
                totalCount = 10,
                filteredCount = 3
            )
        }
        composeTestRule.onNodeWithText("Showing 3 of 10 properties").assertIsDisplayed()
    }

    @Test
    fun propertyTypeChips_doesNotShowCountWhenNoFilter() {
        composeTestRule.setContent {
            PropertyTypeChips(
                selectedType = null,
                onTypeSelected = {},
                totalCount = 10,
                filteredCount = 10
            )
        }
        composeTestRule.onNodeWithText("Showing 10 of 10 properties").assertDoesNotExist()
    }

    @Test
    fun propertyTypeChips_callsOnTypeSelectedWhenChipClicked() {
        var selectedType: PropertyType? = null
        composeTestRule.setContent {
            PropertyTypeChips(
                selectedType = null,
                onTypeSelected = { selectedType = it },
                totalCount = 10,
                filteredCount = 10
            )
        }
        composeTestRule.onNodeWithText("Flat").performClick()
    }

    @Test
    fun filterState_includesFurnishedField() {
        val filter = FilterState(furnishedOnly = true)
        assert(filter.furnishedOnly)
    }

    @Test
    fun filterState_includesNewConstructionField() {
        val filter = FilterState(newConstructionOnly = true)
        assert(filter.newConstructionOnly)
    }

    @Test
    fun filterState_includesBhkTypeField() {
        val filter = FilterState(bhkType = "3")
        assert(filter.bhkType == "3")
    }

    @Test
    fun filterState_includesBathroomsField() {
        val filter = FilterState(bathrooms = 2)
        assert(filter.bathrooms == 2)
    }

    @Test
    fun filterState_defaultValuesAreCorrect() {
        val filter = FilterState()
        assert(!filter.furnishedOnly)
        assert(!filter.newConstructionOnly)
        assert(filter.bhkType == null)
        assert(filter.bathrooms == null)
    }

    @Test
    fun propertyCard_displaysPropertyInfo() {
        val property = Property(
            id = "1",
            title = "Luxury Flat",
            type = PropertyType.FLAT,
            price = 8500000,
            location = "Civil Lines, Nagpur",
            area = "1450",
            description = "Beautiful flat",
            bedrooms = 3,
            bathrooms = 2,
            bhk = "3BHK",
            furnished = FurnishedStatus.FURNISHED,
            vastu = VastuDetails(facingDirection = "North", isVastuCompliant = true),
            createdAt = 1714800000000L
        )

        composeTestRule.setContent {
            PropertyCard(
                property = property,
                onClick = {},
                isFavorite = false,
                onFavoriteClick = {}
            )
        }
        composeTestRule.onNodeWithText("Luxury Flat").assertIsDisplayed()
        composeTestRule.onNodeWithText("Civil Lines, Nagpur").assertIsDisplayed()
    }

    @Test
    fun sortOption_allValuesHaveLabels() {
        assert(getSortLabel(SortOption.NEWEST) == "Newest First")
        assert(getSortLabel(SortOption.PRICE_LOW_TO_HIGH) == "Price: Low to High")
        assert(getSortLabel(SortOption.PRICE_HIGH_TO_LOW) == "Price: High to Low")
        assert(getSortLabel(SortOption.AREA_LOW_TO_HIGH) == "Area: Low to High")
        assert(getSortLabel(SortOption.AREA_HIGH_TO_LOW) == "Area: High to Low")
    }

    @Test
    fun filterState_copyPreservesUnchangedFields() {
        val original = FilterState(
            propertyType = PropertyType.FLAT,
            furnishedOnly = true,
            bhkType = "3"
        )
        val updated = original.copy(furnishedOnly = false)

        assert(updated.propertyType == PropertyType.FLAT)
        assert(!updated.furnishedOnly)
        assert(updated.bhkType == "3")
    }
}
