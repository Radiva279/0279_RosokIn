package com.example.rosokin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.components.EmptyStateView
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.components.StatusBadge
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import com.example.rosokin.ui.viewmodel.PickupViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

@Composable
fun AdminQueueScreen(
    pickupViewModel: PickupViewModel,
    collectionViewModel: CollectionViewModel
) {
    val pickupState by pickupViewModel.uiState.collectAsState()
    val collectionState by collectionViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val statuses = listOf("Semua", "Menunggu", "Diproses", "Selesai", "Dibatalkan")

    // Pencarian nama warga, catatan, alamat, atau kategori (REQ-21)
    val filteredPickups = remember(pickupState.pickups, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            pickupState.pickups
        } else {
            pickupState.pickups.filter { item ->
                item.wargaName.orEmpty().contains(q, ignoreCase = true) ||
                        item.notes.orEmpty().contains(q, ignoreCase = true) ||
                        item.categoryName.orEmpty().contains(q, ignoreCase = true) ||
                        item.wargaAddress.orEmpty().contains(q, ignoreCase = true) ||
                        item.rt.orEmpty().contains(q, ignoreCase = true)
            }
        }
    }

    LaunchedEffect(Unit) {
        pickupViewModel.loadPickups()
    }

    LaunchedEffect(pickupState.feedbackMessage) {
        if (pickupState.feedbackMessage != null) {
            delay(4.seconds)
            pickupViewModel.clearFeedback()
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
        // Header Ringan Soft Mint Bento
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
                    text = "Antrean Penjemputan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Text(
                    text = "Proses laporan warga, buka peta & terbitkan tanda terima",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }

            Surface(
                onClick = { pickupViewModel.loadPickups() },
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

        // Kolom Pencarian Warga/Catatan + Filter Wilayah RT (REQ-21)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Cari warga / catatan...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = Slate900),
                            cursorBrush = SolidColor(EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus pencarian",
                                tint = Slate600,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.width(108.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (pickupState.rtFilter.isEmpty()) {
                            Text(
                                text = "RT...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8),
                                maxLines = 1
                            )
                        }
                        BasicTextField(
                            value = pickupState.rtFilter,
                            onValueChange = { pickupViewModel.onRtFilterChange(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(color = Slate900),
                            cursorBrush = SolidColor(EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (pickupState.rtFilter.isNotEmpty()) {
                        IconButton(
                            onClick = { pickupViewModel.onRtFilterChange("") },
                            modifier = Modifier.size(18.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus filter RT",
                                tint = Slate600,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Filter Status Model Pil
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            statuses.forEach { status ->
                val isSelected = pickupState.statusFilter == status
                Surface(
                    onClick = { pickupViewModel.onStatusFilterChange(status) },
                    shape = CircleShape,
                    color = if (isSelected) EmeraldPrimary else Color.White,
                    shadowElevation = if (isSelected) 3.dp else 1.dp
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else Slate600,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = 36.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            pickupState.feedbackMessage?.let { msg ->
                item {
                    FeedbackBanner(
                        message = msg,
                        isError = pickupState.isFeedbackError,
                        onDismiss = { pickupViewModel.clearFeedback() }
                    )
                }
            }

            collectionState.feedbackMessage?.let { msg ->
                item {
                    FeedbackBanner(
                        message = msg,
                        isError = collectionState.isFeedbackError,
                        onDismiss = { collectionViewModel.clearFeedback() }
                    )
                }
            }

            if (pickupState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EmeraldPrimary)
                    }
                }
            } else if (filteredPickups.isEmpty()) {
                item {
                    val hasFilter = searchQuery.isNotBlank() || pickupState.rtFilter.isNotBlank()
                    EmptyStateView(
                        title = if (hasFilter) "Laporan tidak ditemukan" else "Belum ada antrean",
                        subtitle = if (hasFilter) {
                            "Tidak ada laporan yang cocok dengan pencarian atau filter RT saat ini."
                        } else {
                            "Laporan penjemputan dari warga akan muncul di sini."
                        },
                        icon = Icons.Rounded.AssignmentTurnedIn
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminQueueBentoCard(
    pickup: PickupDto,
    isSubmitting: Boolean,
    onStartProcessClick: () -> Unit,
    onRecordClick: () -> Unit,
    onOpenMapsClick: () -> Unit,
    onViewReceipt: () -> Unit
) {
    val reportCode = remember(pickup.id) { formatAdminShortId(pickup.id) }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MintBentoSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Inventory2,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = pickup.categoryName ?: "Barang Rosok",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Slate900,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pickup.wargaName ?: "Warga"} • ${pickup.rt ?: "RT -"} $reportCode",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = EmeraldDeep,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                StatusBadge(status = pickup.status)
            }
        }
    }
}

private fun formatAdminShortId(rawId: Any?): String {
    val text = rawId?.toString()?.trim().orEmpty()
    if (text.isEmpty()) return ""
    return if (text.length <= 6) "#$text" else "#${text.take(6).uppercase(Locale.US)}"
}