package com.propertize.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.propertize.app.domain.model.Property
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.domain.repository.PropertyRepository
import com.propertize.app.domain.repository.UserRepository
import com.propertize.app.util.NetworkMonitor
import com.propertize.app.util.NetworkStatus
import com.propertize.app.util.Paginator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption {
    NEWEST,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW,
    AREA_LOW_TO_HIGH,
    AREA_HIGH_TO_LOW
}

fun getSortLabel(option: SortOption): String = when (option) {
    SortOption.NEWEST -> "Newest First"
    SortOption.PRICE_LOW_TO_HIGH -> "Price: Low to High"
    SortOption.PRICE_HIGH_TO_LOW -> "Price: High to Low"
    SortOption.AREA_LOW_TO_HIGH -> "Area: Low to High"
    SortOption.AREA_HIGH_TO_LOW -> "Area: High to Low"
}

data class FilterState(
    val propertyType: PropertyType? = null,
    val searchQuery: String = "",
    val location: String = "",
    val minPrice: Long = 0,
    val maxPrice: Long = Long.MAX_VALUE,
    val minArea: Int = 0,
    val maxArea: Int = Int.MAX_VALUE,
    val vastuOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST,
    val furnishedOnly: Boolean = false,
    val newConstructionOnly: Boolean = false,
    val bhkType: String? = null,
    val bathrooms: Int? = null
)

data class HomeUiState(
    val properties: List<Property> = emptyList(),
    val filteredProperties: List<Property> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val selectedType: PropertyType? = null,
    val showFilterSheet: Boolean = false,
    val searchQuery: String = "",
    val locationFilter: String = "",
    val minPrice: Long = 0,
    val maxPrice: Long = 100000000,
    val vastuOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST,
    val furnishedOnly: Boolean = false,
    val newConstructionOnly: Boolean = false,
    val bhkType: String? = null,
    val bathrooms: Int? = null,
    val totalProperties: Int = 0,
    val currentPage: Int = 0,
    val hasMorePages: Boolean = true,
    val isLoadingMore: Boolean = false
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val propertyRepository: PropertyRepository,
    private val userRepository: UserRepository,
    private val networkMonitor: NetworkMonitor
) : ViewModel() {

    companion object {
        const val PAGE_SIZE = 20
    }

    private val _filterState = MutableStateFlow(FilterState())
    private val _showFilterSheet = MutableStateFlow(false)
    private val _properties = MutableStateFlow<List<Property>>(emptyList())
    private val _isLoadingMore = MutableStateFlow(false)
    private val _hasMorePages = MutableStateFlow(true)
    val isOffline: StateFlow<Boolean> = networkMonitor.networkStatus
        .map { it == NetworkStatus.Unavailable }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private var paginator: Paginator<Property>? = null

    val uiState: StateFlow<HomeUiState> = combine(
        _properties,
        _filterState,
        _showFilterSheet,
        _isLoadingMore,
        userRepository.getFavoriteIds()
    ) { properties, filter, showSheet, isLoadingMore, favoriteIds ->
        val filtered = properties.filter { property ->
            val typeMatch = filter.propertyType == null || property.type == filter.propertyType
            val searchMatch = filter.searchQuery.isEmpty() ||
                    property.title.contains(filter.searchQuery, ignoreCase = true) ||
                    property.location.contains(filter.searchQuery, ignoreCase = true) ||
                    property.description.contains(filter.searchQuery, ignoreCase = true)
            val locationMatch = filter.location.isEmpty() ||
                    property.location.contains(filter.location, ignoreCase = true)
            val priceMatch = property.price in filter.minPrice..filter.maxPrice
            val vastuMatch = !filter.vastuOnly || (property.vastu?.isVastuCompliant == true)
            val furnishedMatch = !filter.furnishedOnly || property.furnished != com.propertize.app.domain.model.FurnishedStatus.UNFURNISHED
            val newConstructionMatch = !filter.newConstructionOnly || property.amenities.any { it.equals("New Construction", ignoreCase = true) }
            val bhkMatch = filter.bhkType == null || property.bhk.contains(filter.bhkType, ignoreCase = true)
            val bathroomMatch = filter.bathrooms == null || property.bathrooms >= filter.bathrooms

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

        HomeUiState(
            properties = properties,
            filteredProperties = filtered,
            favoriteIds = favoriteIds,
            isLoading = false,
            selectedType = filter.propertyType,
            showFilterSheet = showSheet,
            searchQuery = filter.searchQuery,
            locationFilter = filter.location,
            minPrice = filter.minPrice,
            maxPrice = filter.maxPrice,
            vastuOnly = filter.vastuOnly,
            sortOption = filter.sortOption,
            furnishedOnly = filter.furnishedOnly,
            newConstructionOnly = filter.newConstructionOnly,
            bhkType = filter.bhkType,
            bathrooms = filter.bathrooms,
            totalProperties = properties.size,
            hasMorePages = _hasMorePages.value,
            isLoadingMore = isLoadingMore
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    init {
        initializePaginator()
        loadNextPage()
    }

    private fun initializePaginator() {
        paginator = Paginator(
            scope = viewModelScope,
            loadMore = { lastDocument ->
                propertyRepository.getPropertiesPage(PAGE_SIZE, lastDocument)
            },
            onItemsLoaded = { newProperties ->
                _properties.value = _properties.value + newProperties
                if (newProperties.isEmpty()) {
                    _hasMorePages.value = false
                }
            },
            onError = { error ->
                // Error state is available for UI to consume
            }
        )
    }

    fun retryLoad() {
        viewModelScope.launch {
            _properties.value = emptyList()
            _hasMorePages.value = true
            paginator?.reset()
            loadNextPage()
        }
    }

    fun loadNextPage() {
        paginator?.loadNextPage()
    }

    fun onTypeSelected(type: PropertyType?) {
        _filterState.value = _filterState.value.copy(propertyType = type)
    }

    fun onShowFilterSheet(show: Boolean) {
        _showFilterSheet.value = show
    }

    fun onSearchQueryChange(query: String) {
        _filterState.value = _filterState.value.copy(searchQuery = query)
    }

    fun onLocationFilterChange(location: String) {
        _filterState.value = _filterState.value.copy(location = location)
    }

    fun onPriceRangeChange(min: Long, max: Long) {
        _filterState.value = _filterState.value.copy(minPrice = min, maxPrice = max)
    }

    fun onVastuOnlyChange(vastuOnly: Boolean) {
        _filterState.value = _filterState.value.copy(vastuOnly = vastuOnly)
    }

    fun onSortOptionChange(sortOption: SortOption) {
        _filterState.value = _filterState.value.copy(sortOption = sortOption)
    }

    fun toggleFavorite(propertyId: String) {
        viewModelScope.launch {
            userRepository.toggleFavorite(propertyId)
        }
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    fun onFurnishedChange(furnished: Boolean) {
        _filterState.value = _filterState.value.copy(furnishedOnly = furnished)
    }

    fun onNewConstructionChange(newConstruction: Boolean) {
        _filterState.value = _filterState.value.copy(newConstructionOnly = newConstruction)
    }

    fun onBhkTypeChange(bhkType: String?) {
        _filterState.value = _filterState.value.copy(bhkType = bhkType)
    }

    fun onBathroomsChange(bathrooms: Int?) {
        _filterState.value = _filterState.value.copy(bathrooms = bathrooms)
    }

    fun refresh() {
        viewModelScope.launch {
            _properties.value = emptyList()
            _hasMorePages.value = true
            paginator?.reset()
            loadNextPage()
        }
    }
}
