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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.UserDto
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.ui.viewmodel.ScheduleViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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

    val userRt = user?.rt.orFallback("")
    val fullName = user?.fullName.orFallback("Warga")
    val avatarInitial = fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "W"

    val todayDisplay = remember { formatTodayHeader() }
    val greetingText = remember { getTimeGreeting() }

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

private fun formatTodayHeader(): String {
    return try {
        val formatter = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
        "Hari Ini, ${formatter.format(Date())}"
    } catch (_: Exception) {
        "Hari Ini"
    }
}

private fun getTimeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Selamat Pagi,"
        in 11..14 -> "Selamat Siang,"
        in 15..17 -> "Selamat Sore,"
        else -> "Selamat Malam,"
    }
}

private fun String?.orFallback(fallback: String): String =
    this?.trim()?.takeIf { it.isNotEmpty() } ?: fallback