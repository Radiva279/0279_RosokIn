package com.example.rosokin.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.components.EmptyStateView
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.components.ReceiptDialog
import com.example.rosokin.ui.components.RecordCollectionDialog
import com.example.rosokin.ui.components.StatusBadge
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.utils.DateTimeUtils
import com.example.rosokin.utils.LocationHelper
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

@Composable
fun AdminQueueScreen(
    pickupViewModel: PickupViewModel,
    collectionViewModel: CollectionViewModel
) {
    val context = LocalContext.current
    val pickupState by pickupViewModel.uiState.collectAsState()
    val collectionState by collectionViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var pickupToRecord by remember { mutableStateOf<PickupDto?>(null) }
    var showReceiptDialog by remember { mutableStateOf(false) }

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
            } else {
                items(filteredPickups, key = { it.id }) { pickup ->
                    AdminQueueBentoCard(
                        pickup = pickup,
                        isSubmitting = pickupState.isSubmitting,
                        onStartProcessClick = { pickupViewModel.processPickup(pickup.id) },
                        onRecordClick = { pickupToRecord = pickup },
                        onOpenMapsClick = {
                            val lat: Double? = pickup.latitude
                            val lng: Double? = pickup.longitude
                            if (lat == null || lng == null || (lat == 0.0 && lng == 0.0)) {
                                Toast.makeText(
                                    context,
                                    "Koordinat GPS laporan tidak tersedia.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                val opened = LocationHelper.openInMaps(
                                    context = context,
                                    latitude = lat,
                                    longitude = lng,
                                    label = "Jemput Rosok - ${pickup.wargaName ?: "Warga"}"
                                )
                                if (!opened) {
                                    Toast.makeText(
                                        context,
                                        "Aplikasi Google Maps tidak ditemukan di perangkat ini.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },
                        onViewReceipt = {
                            showReceiptDialog = true
                            collectionViewModel.loadReceipt(pickup.id)
                        }
                    )
                }
            }
        }
    }

    // Dialog Catat Hasil Penjemputan (hanya untuk status Diproses)
    pickupToRecord?.let { target ->
        RecordCollectionDialog(
            pickup = target,
            isSubmitting = collectionState.isSubmitting,
            onDismiss = { pickupToRecord = null },
            onSubmit = { weightKg, sackCount, notes ->
                collectionViewModel.recordCollection(
                    pickupId = target.id,
                    categoryId = target.categoryId,
                    weightKg = weightKg,
                    sackCount = sackCount,
                    notes = notes
                ) {
                    pickupToRecord = null
                    pickupViewModel.loadPickups()
                }
            }
        )
    }

    // Dialog Tanda Terima
    if (showReceiptDialog) {
        ReceiptDialog(
            receipt = collectionState.selectedReceipt,
            isLoading = collectionState.isLoadingReceipt,
            onDismiss = {
                showReceiptDialog = false
                collectionViewModel.clearReceipt()
            }
        )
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
    val createdTimeText = remember(pickup.createdAt) { DateTimeUtils.formatToWib(pickup.createdAt) }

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

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MintBorder.copy(alpha = 0.65f))
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (createdTimeText != "-") {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = createdTimeText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalShipping,
                    contentDescription = null,
                    tint = Slate600,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${pickup.locationType} • ${pickup.pickupOption}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!pickup.wargaPhone.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = Slate600,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = pickup.wargaPhone,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
            }

            if (!pickup.wargaAddress.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = Slate600,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = pickup.wargaAddress,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!pickup.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = MintCanvasBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Catatan: ${pickup.notes}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            when (pickup.status) {
                "Menunggu" -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartProcessClick,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Proses Penjemputan", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onOpenMapsClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MintBentoSoft,
                                contentColor = EmeraldDeep
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Buka Peta",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Peta", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                "Diproses" -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onRecordClick,
                            enabled = !isSubmitting,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Catat & Selesai", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onOpenMapsClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MintBentoSoft,
                                contentColor = EmeraldDeep
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Map,
                                contentDescription = "Buka Peta",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Peta", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                "Selesai" -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = onViewReceipt,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MintBentoSoft,
                            contentColor = EmeraldDeep
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Lihat Tanda Terima", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun formatAdminShortId(rawId: Any?): String {
    val text = rawId?.toString()?.trim().orEmpty()
    if (text.isEmpty()) return ""
    return if (text.length <= 6) "#$text" else "#${text.take(6).uppercase(Locale.US)}"
}