package com.example.rosokin.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rosokin.AppContainer
import com.example.rosokin.ui.screens.LoginScreen
import com.example.rosokin.ui.screens.RegisterScreen
import com.example.rosokin.ui.viewmodel.AuthViewModel
import com.example.rosokin.ui.viewmodel.CategoryViewModel
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.ui.viewmodel.ScheduleViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val WARGA_HOME = "warga_home"
    const val ADMIN_HOME = "admin_home"
}

@Composable
fun RosokInNavGraph(
    authViewModel: AuthViewModel,
    appContainer: AppContainer
) {
    val scheduleViewModel = remember {
        ScheduleViewModel(appContainer.scheduleRepository)
    }
    val categoryViewModel = remember {
        CategoryViewModel(appContainer.categoryRepository)
    }
    val pickupViewModel = remember {
        PickupViewModel(appContainer.pickupRepository, appContainer.categoryRepository)
    }
    val collectionViewModel = remember {
        CollectionViewModel(appContainer.collectionRepository)
    }

    val navController = rememberNavController()
    val authState by authViewModel.uiState.collectAsState()

    val startDestination = remember(authState.user?.id) {
        when (authState.user?.role) {
            "ADMIN_PEMUDA" -> Routes.ADMIN_HOME
            "WARGA" -> Routes.WARGA_HOME
            else -> Routes.LOGIN
        }
    }

    LaunchedEffect(Unit) {
        authViewModel.sessionExpired.collect {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { role ->
                    val target = if (role == "ADMIN_PEMUDA") Routes.ADMIN_HOME else Routes.WARGA_HOME
                    navController.navigate(target) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}