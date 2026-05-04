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
import com.propertize.app.ui.screens.compare.CompareScreen
import com.propertize.app.ui.screens.detail.PropertyDetailScreen
import com.propertize.app.ui.screens.detail.PropertyDetailViewModel
import com.propertize.app.ui.screens.home.HomeScreen
import com.propertize.app.ui.screens.home.HomeViewModel
import com.propertize.app.ui.screens.main.MainScreen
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
    data object Compare : Screen("compare")
    data object Calculator : Screen("calculator")
    data object AddProperty : Screen("add_property")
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
                onCompareClick = {
                    navController.navigate(Screen.Compare.route)
                },
                onCalculatorClick = {
                    navController.navigate(Screen.Calculator.route)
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
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(Screen.AddProperty.route) {
            AddPropertyScreen(
                onBackClick = { navController.popBackStack() },
                onSuccess = { navController.popBackStack() }
            )
        }

        composable(Screen.Compare.route) {
            CompareScreen(
                onBackClick = { navController.popBackStack() },
                onCompareProperties = { }
            )
        }

        composable(Screen.Calculator.route) {
            MortgageCalculatorScreen(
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