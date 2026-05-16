package com.propertize.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.propertize.app.ui.screens.addproperty.AddPropertyScreen
import com.propertize.app.ui.screens.auth.AuthScreen
import com.propertize.app.ui.screens.broker.BrokerDetailScreen
import com.propertize.app.ui.screens.calculator.MortgageCalculatorScreen
import com.propertize.app.ui.screens.detail.PropertyDetailScreen
import com.propertize.app.ui.screens.home.HomeScreen
import com.propertize.app.ui.screens.main.MainScreen
import com.propertize.app.ui.screens.map.MapScreen
import com.propertize.app.ui.screens.presets.SearchPresetsScreen
import androidx.hilt.navigation.compose.hiltViewModel

sealed class Screen(val route: String) {
    data object Auth : Screen("auth")
    data object Home : Screen("home")
    data object Main : Screen("main")
    data object PropertyDetail : Screen("property/{propertyId}") {
        fun createRoute(propertyId: String) = "property/$propertyId"
    }
    data object BrokerDetail : Screen("broker/{brokerId}") {
        fun createRoute(brokerId: String) = "broker/$brokerId"
    }
    data object Calculator : Screen("calculator/{initialPrice}") {
        fun createRoute(initialPrice: Long = 0) = "calculator/$initialPrice"
    }
    data object AddProperty : Screen("add_property")
    data object Map : Screen("map")
    data object Presets : Screen("presets")
}

@Composable
fun PropertizeNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Auth.route
    ) {
        composable(Screen.Auth.route) {
            AuthScreen(
                onLoginSuccess = { _ ->
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                onPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                },
                onAddPropertyClick = {
                    navController.navigate(Screen.AddProperty.route)
                },
                onCalculatorClick = { initialPrice ->
                    navController.navigate(Screen.Calculator.createRoute(initialPrice ?: 0L))
                },
                onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Main.route) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Screen.PropertyDetail.route,
            arguments = listOf(
                navArgument("propertyId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val propertyId = backStackEntry.arguments?.getString("propertyId") ?: return@composable
            PropertyDetailScreen(
                propertyId = propertyId,
                onBackClick = { navController.popBackStack() },
                onCalculatorClick = { price ->
                    navController.navigate(Screen.Calculator.createRoute(price))
                }
            )
        }

        composable(Screen.AddProperty.route) {
            AddPropertyScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Calculator.route,
            arguments = listOf(navArgument("initialPrice") { type = NavType.LongType; defaultValue = 0L })
        ) { backStackEntry ->
            val initialPrice = backStackEntry.arguments?.getLong("initialPrice") ?: 0L
            MortgageCalculatorScreen(
                onBackClick = { navController.popBackStack() },
                initialPrice = initialPrice
            )
        }

        composable(Screen.Presets.route) {
            SearchPresetsScreen(
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.BrokerDetail.route,
            arguments = listOf(navArgument("brokerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val brokerId = backStackEntry.arguments?.getString("brokerId") ?: return@composable
            BrokerDetailScreen(
                brokerId = brokerId,
                onBackClick = { navController.popBackStack() },
                onPropertyClick = { propertyId ->
                    navController.navigate(Screen.PropertyDetail.createRoute(propertyId))
                }
            )
        }
    }
}