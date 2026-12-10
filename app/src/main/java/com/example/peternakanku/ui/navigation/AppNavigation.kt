package com.example.peternakanku.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.peternakanku.data.model.HewanDto
import com.example.peternakanku.ui.screens.*
import com.example.peternakanku.ui.viewmodel.TernakViewModel

@Composable
fun AppNavigation(viewModel: TernakViewModel) {
    val navController = rememberNavController()
    val session by viewModel.userSession.collectAsState()
    var selectedHewan by remember { mutableStateOf<HewanDto?>(null) }

    val startDest = if (session.isLoggedIn) "dashboard" else "login"

    NavHost(navController = navController, startDestination = startDest) {
        composable("login") {
            LoginScreen(
                viewModel = viewModel,
                onLoginSuccess = {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate("register") }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = viewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                onAddHewan = {
                    selectedHewan = null
                    navController.navigate("form")
                },
                onSelectHewan = { hewan ->
                    selectedHewan = hewan
                    navController.navigate("detail")
                },
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }

        composable("detail") {
            selectedHewan?.let { hewan ->
                DetailHewanScreen(
                    hewan = hewan,
                    viewModel = viewModel,
                    onEdit = { navController.navigate("form") },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable("form") {
            FormHewanScreen(
                existingHewan = selectedHewan,
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
