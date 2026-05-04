package com.propertize.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Recommend
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Home("home", "Home", Icons.Default.Home),
    Compare("compare", "Compare", Icons.Default.Compare),
    Alerts("alerts", "Alerts", Icons.Default.Notifications),
    Recommendations("recommendations", "For You", Icons.Default.Recommend),
    Brokers("brokers", "Brokers", Icons.Default.Bookmark),
    Profile("profile", "Profile", Icons.Default.Person)
}