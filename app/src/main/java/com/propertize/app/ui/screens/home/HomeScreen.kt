package com.propertize.app.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.propertize.app.domain.model.PropertyType
import com.propertize.app.ui.components.ErrorStateView
import com.propertize.app.ui.components.NetworkStatusBanner
import com.propertize.app.ui.components.PropertyCard
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onPropertyClick: (String) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isOffline by viewModel.isOffline.collectAsState()
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Propertize", fontWeight = FontWeight.Bold) },
                actions = {
                    var showSortMenu by remember { mutableStateOf(false) }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Filled.Sort, "Sort")
                        }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            SortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(getSortLabel(option)) },
                                    onClick = {
                                        viewModel.onSortOptionChange(option)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { viewModel.onShowFilterSheet(true) }) {
                        Icon(Icons.Default.FilterList, "Filters")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NetworkStatusBanner(isOffline = isOffline)
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            PropertyTypeChips(
                selectedType = uiState.selectedType,
                onTypeSelected = viewModel::onTypeSelected,
                totalCount = uiState.totalProperties,
                filteredCount = uiState.filteredProperties.size
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.filteredProperties.isEmpty() && uiState.properties.isEmpty()) {
                ErrorStateView(
                    message = "Unable to load properties",
                    onRetry = { viewModel.retryLoad() }
                )
            } else if (uiState.filteredProperties.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("No properties found", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (uiState.searchQuery.isNotEmpty() || uiState.selectedType != null) {
                            TextButton(onClick = { viewModel.clearFilters() }) { Text("Clear Filters") }
                        }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(uiState.filteredProperties, key = { it.id }) { property ->
                        PropertyCard(
                            property = property,
                            onClick = { onPropertyClick(property.id) },
                            isFavorite = uiState.favoriteIds.contains(property.id),
                            onFavoriteClick = { viewModel.toggleFavorite(property.id) }
                        )
                    }
                }
            }
        }

        if (uiState.showFilterSheet) {
            ModalBottomSheet(onDismissRequest = { viewModel.onShowFilterSheet(false) }, sheetState = sheetState) {
                FilterBottomSheetContent(
                    location = uiState.locationFilter,
                    minPrice = uiState.minPrice,
                    maxPrice = uiState.maxPrice,
                    vastuOnly = uiState.vastuOnly,
                    furnishedOnly = uiState.furnishedOnly,
                    newConstructionOnly = uiState.newConstructionOnly,
                    bhkType = uiState.bhkType,
                    bathrooms = uiState.bathrooms,
                    onLocationChange = viewModel::onLocationFilterChange,
                    onPriceRangeChange = viewModel::onPriceRangeChange,
                    onVastuChange = viewModel::onVastuOnlyChange,
                    onFurnishedChange = viewModel::onFurnishedChange,
                    onNewConstructionChange = viewModel::onNewConstructionChange,
                    onBhkTypeChange = viewModel::onBhkTypeChange,
                    onBathroomsChange = viewModel::onBathroomsChange,
                    onClearFilters = viewModel::clearFilters,
                    onApply = { viewModel.onShowFilterSheet(false) }
                )
            }
        }
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier,
        placeholder = { Text("Search properties...") },
        leadingIcon = { Icon(Icons.Default.Search, null) },
        trailingIcon = {
            if (query.isNotEmpty()) IconButton(onClick = { onQueryChange("") }) { Icon(Icons.Default.Close, "Clear") }
        },
        singleLine = true,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun PropertyTypeChips(selectedType: PropertyType?, onTypeSelected: (PropertyType?) -> Unit, totalCount: Int, filteredCount: Int) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = selectedType == null, onClick = { onTypeSelected(null) }, label = { Text("All ($totalCount)") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            PropertyType.entries.forEach { type ->
                FilterChip(selected = selectedType == type, onClick = { onTypeSelected(if (selectedType == type) null else type) }, label = { Text(type.displayName) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            }
        }
        if (selectedType != null || filteredCount != totalCount) {
            Text("Showing $filteredCount of $totalCount properties", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheetContent(
    location: String,
    minPrice: Long,
    maxPrice: Long,
    vastuOnly: Boolean,
    furnishedOnly: Boolean,
    newConstructionOnly: Boolean,
    bhkType: String?,
    bathrooms: Int?,
    onLocationChange: (String) -> Unit,
    onPriceRangeChange: (Long, Long) -> Unit,
    onVastuChange: (Boolean) -> Unit,
    onFurnishedChange: (Boolean) -> Unit,
    onNewConstructionChange: (Boolean) -> Unit,
    onBhkTypeChange: (String?) -> Unit,
    onBathroomsChange: (Int?) -> Unit,
    onClearFilters: () -> Unit,
    onApply: () -> Unit
) {
    var priceRange by remember { mutableStateOf(minPrice.toFloat()..maxPrice.toFloat()) }
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text("Filters", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(value = location, onValueChange = onLocationChange, label = { Text("Location / Area") }, leadingIcon = { Icon(Icons.Default.Search, null) }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(16.dp))
        Text("Price Range", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        RangeSlider(value = priceRange, onValueChange = { priceRange = it }, valueRange = 0f..50000000f, onValueChangeFinished = { onPriceRangeChange(priceRange.start.toLong(), priceRange.endInclusive.toLong()) }, steps = 49)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatPrice(priceRange.start.toLong()))
            Text(formatPrice(priceRange.endInclusive.toLong()))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Property Features", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vastuOnly, onClick = { onVastuChange(!vastuOnly) }, label = { Text("Vastu") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            FilterChip(selected = furnishedOnly, onClick = { onFurnishedChange(!furnishedOnly) }, label = { Text("Furnished") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            FilterChip(selected = newConstructionOnly, onClick = { onNewConstructionChange(!newConstructionOnly) }, label = { Text("New Construction") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("BHK Type", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("1" to "1BHK", "2" to "2BHK", "3" to "3BHK", "4+" to "4+BHK").forEach { (key, label) ->
                val isSelected = bhkType == key
                FilterChip(selected = isSelected, onClick = { onBhkTypeChange(if (isSelected) null else key) }, label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Bathrooms", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1 to "1", 2 to "2", 3 to "3+").forEach { (value, label) ->
                val isSelected = bathrooms == value
                FilterChip(selected = isSelected, onClick = { onBathroomsChange(if (isSelected) null else value) }, label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary, selectedLabelColor = MaterialTheme.colorScheme.onPrimary))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onClearFilters) { Text("Clear All") }
            Spacer(modifier = Modifier.weight(1f))
            androidx.compose.material3.Button(onClick = onApply, modifier = Modifier.weight(1f)) { Text("Apply Filters") }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

private fun formatPrice(price: Long): String = when {
    price >= 10000000 -> String.format("%.1f Cr", price / 10000000.0)
    price >= 100000 -> String.format("%.1f L", price / 100000.0)
    else -> "₹${NumberFormat.getNumberInstance(Locale.US).format(price)}"
}