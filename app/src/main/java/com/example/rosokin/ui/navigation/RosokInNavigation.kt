package com.example.rosokin.ui.navigation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rosokin.AppContainer
import com.example.rosokin.R
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.screens.AdminQueueScreen
import com.example.rosokin.ui.screens.AdminRecapScreen
import com.example.rosokin.ui.viewmodel.AuthViewModel
import com.example.rosokin.ui.screens.CategoryScreen
import com.example.rosokin.ui.viewmodel.CategoryViewModel
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import com.example.rosokin.ui.screens.LoginScreen
import com.example.rosokin.ui.screens.PickupFormScreen
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.ui.screens.ProfileScreen
import com.example.rosokin.ui.screens.RegisterScreen
import com.example.rosokin.ui.screens.ScheduleScreen
import com.example.rosokin.ui.viewmodel.ScheduleViewModel
import com.example.rosokin.ui.screens.WargaHistoryScreen
import com.example.rosokin.ui.screens.WargaHomeScreen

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

        composable(Routes.ADMIN_HOME) {
            AdminMainShell(
                authViewModel = authViewModel,
                scheduleViewModel = scheduleViewModel,
                categoryViewModel = categoryViewModel,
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
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            WargaBentoBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onAddClick = {
                    editingPickup = null
                    isFormOpen = true
                }
            )
        }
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

@Composable
private fun WargaBentoBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Bar putih melengkung di bagian bawah
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BentoNavItem(
                    label = stringResource(R.string.nav_home),
                    icon = Icons.Rounded.Home,
                    selected = selectedTab == 0,
                    onClick = { onTabSelected(0) },
                    modifier = Modifier.weight(1f)
                )
                BentoNavItem(
                    label = stringResource(R.string.nav_schedule),
                    icon = Icons.Rounded.CalendarMonth,
                    selected = selectedTab == 1,
                    onClick = { onTabSelected(1) },
                    modifier = Modifier.weight(1f)
                )

                // Ruang untuk tombol Diamond di tengah
                Spacer(modifier = Modifier.weight(1f))

                BentoNavItem(
                    label = stringResource(R.string.nav_history),
                    icon = Icons.Rounded.History,
                    selected = selectedTab == 2,
                    onClick = { onTabSelected(2) },
                    modifier = Modifier.weight(1f)
                )
                BentoNavItem(
                    label = stringResource(R.string.nav_profile),
                    icon = Icons.Rounded.Person,
                    selected = selectedTab == 3,
                    onClick = { onTabSelected(3) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Tombol tengah berbentuk Diamond (Belah Ketupat) menonjol ke atas
        Surface(
            onClick = onAddClick,
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.primary,
            border = BorderStroke(3.dp, Color.White),
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(54.dp)
                .graphicsLayer { rotationZ = 45f }
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Lapor Rosok",
                    tint = Color.White,
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer { rotationZ = -45f }
                )
            }
        }
    }
}

@Composable
private fun BentoNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = Color(0xFF94A3B8)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) activeColor else inactiveColor,
            maxLines = 1
        )
    }
}

@Composable
private fun AdminMainShell(
    authViewModel: AuthViewModel,
    scheduleViewModel: ScheduleViewModel,
    categoryViewModel: CategoryViewModel,
    pickupViewModel: PickupViewModel,
    collectionViewModel: CollectionViewModel,
    onLoggedOut: () -> Unit
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.LocalShipping, contentDescription = "Antrean") },
                    label = { Text("Antrean") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = "Jadwal") },
                    label = { Text("Jadwal") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Category, contentDescription = "Kategori") },
                    label = { Text("Kategori") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.Assessment, contentDescription = "Rekap") },
                    label = { Text("Rekap") }
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Person, contentDescription = "Profil") },
                    label = { Text("Profil") }
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())) {
            when (selectedTab) {
                0 -> AdminQueueScreen(
                    pickupViewModel = pickupViewModel,
                    collectionViewModel = collectionViewModel
                )
                1 -> ScheduleScreen(viewModel = scheduleViewModel, isAdmin = true)
                2 -> CategoryScreen(viewModel = categoryViewModel)
                3 -> AdminRecapScreen(viewModel = collectionViewModel)
                4 -> ProfileScreen(
                    viewModel = authViewModel,
                    onNavigateBack = null,
                    onLoggedOut = onLoggedOut
                )
            }
        }
    }
}

@Composable
private fun PlaceholderTabScreen(
    title: String,
    subtitle: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}