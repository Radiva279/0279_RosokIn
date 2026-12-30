package com.example.rosokin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import com.example.rosokin.ui.viewmodel.PickupViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

@Composable
fun WargaHistoryScreen(
    viewModel: PickupViewModel,
    collectionViewModel: CollectionViewModel,
    @Suppress("UNUSED_PARAMETER") onCreateClick: () -> Unit = {},
    onEditClick: (PickupDto) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val collectionState by collectionViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadPickups(status = uiState.statusFilter, rt = "")
    }

    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(4.seconds)
            viewModel.clearFeedback()
        }
    }

    LaunchedEffect(collectionState.feedbackMessage) {
        if (collectionState.feedbackMessage != null) {
            delay(4.seconds)
            collectionViewModel.clearFeedback()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
    ) {
        // Header Ringan (Senada dengan Beranda Bento)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Riwayat Laporan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Text(
                    text = "Pantau status penjemputan & tanda terima Anda",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }

            Surface(
                onClick = { viewModel.loadPickups(status = uiState.statusFilter, rt = "") },
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Muat ulang",
                        tint = EmeraldDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

private fun formatShortReportId(rawId: Any?): String {
    val text = rawId?.toString()?.trim().orEmpty()
    if (text.isEmpty()) return ""
    return if (text.length <= 6) {
        "#$text"
    } else {
        "#${text.take(6).uppercase(Locale.US)}"
    }
}