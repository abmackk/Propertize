@file:Suppress("UNUSED_PARAMETER")

package com.propertize.app.ui.screens.main

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.propertize.app.ui.screens.alerts.SearchAlertsScreen
import com.propertize.app.ui.screens.broker.BrokerDetailScreen
import com.propertize.app.ui.screens.broker.BrokerListingsScreen
import com.propertize.app.ui.screens.home.HomeScreen
import com.propertize.app.ui.screens.map.MapScreen
import com.propertize.app.ui.screens.profile.ProfileScreen
import com.propertize.app.ui.screens.recommendations.RecommendationsScreen
import com.propertize.app.ui.navigation.BottomNavItem

@Composable
fun MainScreen(
    onPropertyClick: (String) -> Unit,
    onAddPropertyClick: () -> Unit,
    onCalculatorClick: ((Long?) -> Unit) = {},
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Map,
        BottomNavItem.Alerts,
        BottomNavItem.Recommendations,
        BottomNavItem.Brokers,
        BottomNavItem.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddPropertyClick) {
                Icon(Icons.Default.Add, contentDescription = "Add Property")
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)) },
            exitTransition = { slideOutHorizontally(tween(300)) { -it } + fadeOut(tween(300)) },
            popEnterTransition = { slideInHorizontally(tween(300)) { -it } + fadeIn(tween(300)) },
            popExitTransition = { slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)) }
        ) {
            composable(BottomNavItem.Home.route) {
                HomeScreen(onPropertyClick = onPropertyClick)
            }

            composable(BottomNavItem.Map.route) {
                MapScreen(onPropertyClick = onPropertyClick)
            }

            composable(BottomNavItem.Alerts.route) {
                SearchAlertsScreen()
            }

            composable(BottomNavItem.Recommendations.route) {
                RecommendationsScreen(onPropertyClick = onPropertyClick)
            }

            composable(BottomNavItem.Brokers.route) {
                BrokerListingsScreen(
                    onPropertyClick = onPropertyClick,
                    onBrokerClick = { brokerId -> navController.navigate("broker/$brokerId") }
                )
            }

            composable("broker/{brokerId}") { backStackEntry ->
                val brokerId = backStackEntry.arguments?.getString("brokerId") ?: ""
                BrokerDetailScreen(
                    brokerId = brokerId,
                    onBackClick = { navController.popBackStack() },
                    onPropertyClick = onPropertyClick
                )
            }

            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onPropertyClick = onPropertyClick,
                    onLogout = onLogout,
                    onPresetsClick = { navController.navigate("presets") }
                )
            }
        }
    }
}