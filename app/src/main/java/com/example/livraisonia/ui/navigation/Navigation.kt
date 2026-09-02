package com.example.livraisonia.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.livraisonia.di.AppContainer
import com.example.livraisonia.di.ViewModelFactory
import com.example.livraisonia.ui.auth.LoginScreen
import com.example.livraisonia.ui.auth.RegisterScreen
import com.example.livraisonia.ui.auth.RegisterViewModel
import com.example.livraisonia.ui.home.HomeScreen
import com.example.livraisonia.ui.tracking.TrackingScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Tracking : Screen("tracking/{deliveryId}")
}

@Composable
fun SakafoNavHost(
    navController: NavHostController,
    appContainer: AppContainer,
    startDestination: String = Screen.Login.route
) {
    val viewModelFactory = ViewModelFactory(appContainer)

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }
        composable(Screen.Register.route) {
            val registerViewModel: RegisterViewModel = viewModel(factory = viewModelFactory)
            RegisterScreen(
                viewModel = registerViewModel,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.Home.route) {
            HomeScreen()
        }
        composable(Screen.Tracking.route) { backStackEntry ->
            val deliveryIdString = backStackEntry.arguments?.getString("deliveryId")
            val deliveryId = deliveryIdString?.toIntOrNull()
            TrackingScreen(deliveryId)
        }
    }
}