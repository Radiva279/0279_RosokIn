package com.example.rosokin.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rosokin.AppContainer
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.screens.LoginScreen
import com.example.rosokin.ui.screens.PickupFormScreen
import com.example.rosokin.ui.screens.ProfileScreen
import com.example.rosokin.ui.screens.RegisterScreen
import com.example.rosokin.ui.screens.ScheduleScreen
import com.example.rosokin.ui.screens.WargaHistoryScreen
import com.example.rosokin.ui.screens.WargaHomeScreen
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

        composable(Routes.WARGA_HOME) {
            WargaMainShell(
                authViewModel = authViewModel,
                scheduleViewModel = scheduleViewModel,
                pickupViewModel = pickupViewModel,
                collectionViewModel = collectionViewModel,
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
private fun WargaMainShell(
    authViewModel: AuthViewModel,
    scheduleViewModel: ScheduleViewModel,
    pickupViewModel: PickupViewModel,
    collectionViewModel: CollectionViewModel,
    onLoggedOut: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isFormOpen by remember { mutableStateOf(false) }
    var editingPickup by remember { mutableStateOf<PickupDto?>(null) }

    if (isFormOpen) {
        PickupFormScreen(
            viewModel = pickupViewModel,
            initialPickup = editingPickup,
            onBack = {
                isFormOpen = false
                editingPickup = null
            },
            onSuccess = {
                isFormOpen = false
                editingPickup = null
                selectedTab = 2
            }
        )
        return
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
            when (selectedTab) {
                0 -> WargaHomeScreen(
                    user = authState.user,
                    pickupViewModel = pickupViewModel,
                    scheduleViewModel = scheduleViewModel,
                    onOpenHistoryClick = { selectedTab = 2 },
                    onOpenProfileClick = { selectedTab = 3 },
                    onLogoutClick = {
                        authViewModel.logout(onLoggedOut)
                    },
                    onCreatePickupClick = {
                        editingPickup = null
                        isFormOpen = true
                    }
                )
                1 -> ScheduleScreen(viewModel = scheduleViewModel, isAdmin = false)
                2 -> WargaHistoryScreen(
                    viewModel = pickupViewModel,
                    collectionViewModel = collectionViewModel,
                    onCreateClick = {
                        editingPickup = null
                        isFormOpen = true
                    },
                    onEditClick = { pickup ->
                        editingPickup = pickup
                        isFormOpen = true
                    }
                )
                3 -> ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateBack = null,
                    onLoggedOut = onLoggedOut
                )
            }
        }
    }
}