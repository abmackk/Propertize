package com.propertize.app.ui.screens.alerts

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.propertize.app.domain.model.SearchAlert
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchAlertsScreen(
    onBackClick: (() -> Unit)? = null,
    viewModel: SearchAlertsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Search Alerts") },
                navigationIcon = {
                    if (onBackClick != null) {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showCreateDialog = true }) {
                        Icon(Icons.Default.Add, "Create Alert")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        if (uiState.alerts.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Notifications, null, modifier = Modifier.height(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No search alerts", style = MaterialTheme.typography.bodyLarge)
                    Text("Create an alert to get notified", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(paddingValues), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(uiState.alerts) { alert ->
                    SearchAlertCard(alert = alert, onToggle = { viewModel.toggleAlert(alert.id) }, onDelete = { viewModel.deleteAlert(alert.id) })
                }
            }
        }

        if (showCreateDialog) {
            CreateAlertDialog(onDismiss = { showCreateDialog = false }, onCreate = { alert ->
                viewModel.createAlert(alert)
                showCreateDialog = false
            })
        }
    }
}

@Composable
private fun SearchAlertCard(alert: SearchAlert, onToggle: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = if (alert.isActive) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Alert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = alert.isActive, onCheckedChange = { onToggle() })
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error) }
                }
            }
            val filters = buildList {
                alert.propertyType?.let { add(it.displayName) }
                if (alert.minPrice != null || alert.maxPrice != null) add("${alert.minPrice?.let { formatPrice(it) } ?: "0"} - ${alert.maxPrice?.let { formatPrice(it) } ?: "Any"}")
                if (alert.location.isNotBlank()) add(alert.location)
                if (alert.vastuOnly) add("Vastu Only")
            }
            Text(filters.joinToString(" • "), style = MaterialTheme.typography.bodyMedium, color = if (alert.isActive) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateAlertDialog(onDismiss: () -> Unit, onCreate: (SearchAlert) -> Unit) {
    var selectedType by remember { mutableStateOf<PropertyType?>(null) }
    var location by remember { mutableStateOf("") }
    var minPrice by remember { mutableStateOf(0f) }
    var maxPrice by remember { mutableStateOf(50000000f) }
    var vastuOnly by remember { mutableStateOf(false) }

    AlertDialog(onDismissRequest = onDismiss, title = { Text("Create Search Alert") }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Property Type", style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedType == null, onClick = { selectedType = null }, label = { Text("Any") })
                PropertyType.entries.forEach { type -> FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type.displayName) }) }
            }
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Text("Price Range", style = MaterialTheme.typography.labelMedium)
            RangeSlider(value = minPrice..maxPrice, onValueChange = { minPrice = it.start; maxPrice = it.endInclusive }, valueRange = 0f..50000000f, steps = 49)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(formatPrice(minPrice.toLong())); Text(formatPrice(maxPrice.toLong())) }
            FilterChip(selected = vastuOnly, onClick = { vastuOnly = !vastuOnly }, label = { Text("Vastu Friendly Only") })
        }
    }, confirmButton = { Button(onClick = { onCreate(SearchAlert(propertyType = selectedType, minPrice = minPrice.toLong(), maxPrice = maxPrice.toLong(), location = location, vastuOnly = vastuOnly)) }) { Text("Create Alert") } }, dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } })
}

private fun formatPrice(price: Long): String = when {
    price >= 10000000 -> String.format(Locale.US, "%.1f Cr", price / 10000000.0)
    price >= 100000 -> String.format(Locale.US, "%.1f L", price / 100000.0)
    else -> "₹${NumberFormat.getNumberInstance(Locale.US).format(price)}"
}