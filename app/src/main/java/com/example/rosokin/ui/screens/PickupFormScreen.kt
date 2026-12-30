package com.example.rosokin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.viewmodel.PickupViewModel
import java.text.SimpleDateFormat
import java.util.Locale

private const val OPTION_OTHER_DAY = "Pengajuan Hari Lain"

@Composable
fun PickupFormScreen(
    viewModel: PickupViewModel,
    initialPickup: PickupDto? = null,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditMode = initialPickup != null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
    }
}

private fun formatRequestedDate(rawDate: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(rawDate) ?: return rawDate
        SimpleDateFormat("EEEE, dd MMM yyyy", Locale.forLanguageTag("id-ID")).format(date)
    } catch (_: Exception) {
        rawDate
    }
}