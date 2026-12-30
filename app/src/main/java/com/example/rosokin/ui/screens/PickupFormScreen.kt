package com.example.rosokin.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.theme.DangerRed
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.PickupViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

private const val OPTION_OTHER_DAY = "Pengajuan Hari Lain"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PickupFormScreen(
    viewModel: PickupViewModel,
    initialPickup: PickupDto? = null,
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    val isEditMode = initialPickup != null
    val locationTypes = listOf("Rumah Pribadi", "Bank Sampah RT")
    val pickupOptions = listOf("Diambil di Rumah", "Titip di Luar Rumah", OPTION_OTHER_DAY)

    var selectedCategoryIds by remember(initialPickup?.id) {
        mutableStateOf(
            if (initialPickup != null) setOf(initialPickup.categoryId) else emptySet()
        )
    }
    var locationType by remember(initialPickup?.id) {
        mutableStateOf(
            initialPickup?.locationType?.takeIf { it in locationTypes } ?: locationTypes.first()
        )
    }
    var pickupOption by remember(initialPickup?.id) {
        mutableStateOf(
            initialPickup?.pickupOption?.takeIf { it in pickupOptions } ?: pickupOptions.first()
        )
    }

    var categoryError by remember { mutableStateOf<String?>(null) }

    val handleBack = {
        viewModel.clearFeedback()
        onBack()
    }

    BackHandler(onBack = handleBack)

    LaunchedEffect(Unit) {
        viewModel.clearFeedback()
        if (uiState.categories.isEmpty()) {
            viewModel.loadCategories()
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(4.seconds)
            viewModel.clearFeedback()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            if (uiState.isFeedbackError) {
                viewModel.clearFeedback()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Header Ringan Soft Mint Bento
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = handleBack,
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 2.dp,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = EmeraldDeep,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = if (isEditMode) "Ubah Laporan Rosok" else "Lapor Penjemputan Rosok",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Text(
                    text = if (isEditMode) {
                        "Perbarui detail penjemputan sebelum diproses"
                    } else {
                        "Lengkapi detail barang dan titik lokasi Anda"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            uiState.feedbackMessage?.let { msg ->
                FeedbackBanner(
                    message = msg,
                    isError = uiState.isFeedbackError,
                    onDismiss = { viewModel.clearFeedback() }
                )
            }

            // KARTU 1: Kategori Barang Rosok
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Kategori Barang Rosok",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (isEditMode) {
                            "Pilih satu kategori barang untuk laporan ini."
                        } else {
                            "Bisa pilih lebih dari 1 kategori (otomatis dibuat terpisah per kategori)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (uiState.categories.isEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Memuat kategori barang...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            uiState.categories.forEach { category ->
                                val isSelected = category.id in selectedCategoryIds
                                val label = if (category.unit.isNotBlank()) {
                                    "${category.name} (${category.unit})"
                                } else {
                                    category.name
                                }
                                BentoSelectableChip(
                                    label = label,
                                    selected = isSelected,
                                    onClick = {
                                        selectedCategoryIds = if (isEditMode) {
                                            setOf(category.id)
                                        } else {
                                            if (isSelected) {
                                                selectedCategoryIds - category.id
                                            } else {
                                                selectedCategoryIds + category.id
                                            }
                                        }
                                        categoryError = null
                                    }
                                )
                            }
                        }
                    }

                    categoryError?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }
                }
            }

            // KARTU 2: Jenis Lokasi & Opsi Penjemputan
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Jenis Lokasi",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        locationTypes.forEach { option ->
                            BentoSelectableChip(
                                label = option,
                                selected = locationType == option,
                                onClick = { locationType = option }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Opsi Penjemputan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pickupOptions.forEach { option ->
                            BentoSelectableChip(
                                label = option,
                                selected = pickupOption == option,
                                onClick = { pickupOption = option }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoSelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) EmeraldPrimary else MintCanvasBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) EmeraldPrimary else MintBorder
        ),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(15.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else Slate900
            )
        }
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