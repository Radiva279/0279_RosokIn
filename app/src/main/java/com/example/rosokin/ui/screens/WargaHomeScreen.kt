package com.example.rosokin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.UserDto
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.ui.viewmodel.ScheduleViewModel

@Composable
fun WargaHomeScreen(
    user: UserDto?,
    pickupViewModel: PickupViewModel,
    scheduleViewModel: ScheduleViewModel,
    onOpenHistoryClick: () -> Unit,
    onOpenProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onCreatePickupClick: () -> Unit = {}
) {
    val pickupState by pickupViewModel.uiState.collectAsState()
    val scheduleState by scheduleViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        pickupViewModel.loadPickups(status = "Semua", rt = "")
        scheduleViewModel.loadSchedules()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))
    }
}

private fun String?.orFallback(fallback: String): String =
    this?.trim()?.takeIf { it.isNotEmpty() } ?: fallback