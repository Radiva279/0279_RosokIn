package com.example.rosokin.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.components.EmptyStateView
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.components.ReceiptDialog
import com.example.rosokin.ui.components.StatusBadge
import com.example.rosokin.ui.theme.DangerRed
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
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val collectionState by collectionViewModel.uiState.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var pickupToCancel by remember { mutableStateOf<PickupDto?>(null) }
    var showReceiptDialog by remember { mutableStateOf(false) }
    var openedReceiptText by remember { mutableStateOf<String?>(null) }

    val statuses = listOf("Semua", "Menunggu", "Diproses", "Selesai", "Dibatalkan")

    // Pencarian riwayat laporan berdasarkan kategori, catatan, lokasi, atau opsi (REQ-14)
    val filteredPickups = remember(uiState.pickups, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            uiState.pickups
        } else {
            uiState.pickups.filter { item ->
                item.categoryName.orEmpty().contains(q, ignoreCase = true) ||
                        item.notes.orEmpty().contains(q, ignoreCase = true) ||
                        item.locationType.contains(q, ignoreCase = true) ||
                        item.pickupOption.contains(q, ignoreCase = true)
            }
        }
    }

    // Baca kembali berkas tanda terima lokal yang tersimpan (Pedoman File Storage)
    val openReceiptFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val content = context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    .orEmpty()
                openedReceiptText = content.ifBlank { "(Berkas kosong)" }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Gagal membaca berkas: ${e.message ?: "Error tidak diketahui"}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { openReceiptFileLauncher.launch(arrayOf("text/plain", "text/*")) },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = "Baca bukti tersimpan",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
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

        // Kolom Pencarian Riwayat (REQ-14)
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Cari berdasarkan kategori atau catatan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF94A3B8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = Slate900),
                        cursorBrush = SolidColor(EmeraldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus pencarian",
                            tint = Slate600,
                            modifier = Modifier.size(18.dp)
                        )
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
                val isSelected = uiState.statusFilter == status
                Surface(
                    onClick = { viewModel.onStatusFilterChange(status) },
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

        // Daftar Riwayat Laporan
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 6.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.feedbackMessage?.let { msg ->
                item {
                    FeedbackBanner(
                        message = msg,
                        isError = uiState.isFeedbackError,
                        onDismiss = { viewModel.clearFeedback() }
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

            if (uiState.isLoading) {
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
                    EmptyStateView(
                        title = if (searchQuery.isNotBlank()) {
                            "Riwayat tidak ditemukan"
                        } else {
                            "Belum ada riwayat laporan"
                        },
                        subtitle = if (searchQuery.isNotBlank()) {
                            "Tidak ada laporan yang cocok dengan kata kunci \"${searchQuery.trim()}\"."
                        } else {
                            "Tekan tombol + di tengah bawah untuk membuat laporan penjemputan baru."
                        },
                        icon = Icons.Rounded.History
                    )
                }
            } else {
                items(filteredPickups, key = { it.id }) { pickup ->
                    WargaPickupCard(
                        pickup = pickup,
                        onEditClick = { onEditClick(pickup) },
                        onCancelClick = { pickupToCancel = pickup },
                        onViewReceipt = {
                            showReceiptDialog = true
                            collectionViewModel.loadReceipt(pickup.id)
                        }
                    )
                }
            }
        }
    }

    // Dialog Konfirmasi Pembatalan
    pickupToCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { pickupToCancel = null },
            title = {
                Text(
                    text = "Batalkan Laporan?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    "Laporan penjemputan ${target.categoryName ?: "barang rosok"} (${formatShortReportId(target.id)}) akan dibatalkan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.cancelPickup(target.id)
                        pickupToCancel = null
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = DangerRed
                    )
                ) {
                    Text("Ya, Batalkan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pickupToCancel = null }) {
                    Text("Tidak")
                }
            }
        )
    }

    // Dialog Tanda Terima Digital (untuk status Selesai)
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

    // Dialog Pratinjau Berkas Tanda Terima Lokal
    openedReceiptText?.let { content ->
        AlertDialog(
            onDismissRequest = { openedReceiptText = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Bukti Tanda Terima Lokal",
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            },
            text = {
                Surface(
                    color = MintCanvasBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                ) {
                    Text(
                        text = content,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = Slate900,
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { openedReceiptText = null }) {
                    Text("Tutup", fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                }
            }
        )
    }
}

@Composable
private fun WargaPickupCard(
    pickup: PickupDto,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    onViewReceipt: () -> Unit
) {
    val reportCode = remember(pickup.id) { formatShortReportId(pickup.id) }
    val createdTimeText = remember(pickup.createdAt) { DateTimeUtils.formatToWib(pickup.createdAt) }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Kartu: Ikon + Kategori & ID Singkat + Badge Status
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
                        if (reportCode.isNotEmpty()) {
                            Text(
                                text = "Laporan $reportCode",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Medium,
                                color = EmeraldDeep
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                StatusBadge(status = pickup.status)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Garis Pemisah Halus
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MintBorder.copy(alpha = 0.65f))
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Detail Waktu Pelaporan (WIB)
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
                Spacer(modifier = Modifier.height(5.dp))
            }

            // Detail Jenis Lokasi & Opsi Penjemputan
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
                        maxLines = 1,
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
                        OutlinedButton(
                            onClick = onEditClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MintBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MintCanvasBg,
                                contentColor = EmeraldDeep
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ubah", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = onCancelClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DangerRed
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Batal", fontWeight = FontWeight.SemiBold)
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
                        Text(
                            text = "Lihat Tanda Terima",
                            fontWeight = FontWeight.Bold
                        )
                    }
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