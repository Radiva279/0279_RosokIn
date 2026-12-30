package com.example.rosokin.ui.screens

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.theme.DangerRed
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.utils.LocationHelper
import com.example.rosokin.utils.LocationResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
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
    var requestedDate by remember(initialPickup?.id) { mutableStateOf("") }
    var latitude by remember(initialPickup?.id) { mutableStateOf(initialPickup?.latitude) }
    var longitude by remember(initialPickup?.id) { mutableStateOf(initialPickup?.longitude) }
    var notes by remember(initialPickup?.id) { mutableStateOf(initialPickup?.notes.orEmpty()) }

    var isFetchingGps by remember { mutableStateOf(false) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var requestedDateError by remember { mutableStateOf<String?>(null) }
    var gpsError by remember { mutableStateOf<String?>(null) }
    var notesError by remember { mutableStateOf<String?>(null) }

    val openRequestedDatePicker = {
        val tomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                requestedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                requestedDateError = null
            },
            tomorrow.get(Calendar.YEAR),
            tomorrow.get(Calendar.MONTH),
            tomorrow.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.minDate = tomorrow.timeInMillis
        dialog.show()
    }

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

    val fetchGpsCoordinate: () -> Unit = {
        scope.launch {
            isFetchingGps = true
            gpsError = null
            when (val res = LocationHelper.getCurrentCoordinate(context)) {
                is LocationResult.Success -> {
                    latitude = res.coordinate.latitude
                    longitude = res.coordinate.longitude
                    gpsError = null
                }
                is LocationResult.Error -> {
                    gpsError = res.message
                }
            }
            isFetchingGps = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            fetchGpsCoordinate()
        } else {
            gpsError = "Izin lokasi ditolak. Izinkan akses GPS agar petugas dapat menemukan lokasi Anda."
        }
    }

    val requestGpsLock = {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            fetchGpsCoordinate()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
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
                                onClick = {
                                    pickupOption = option
                                    if (option != OPTION_OTHER_DAY) {
                                        requestedDateError = null
                                    }
                                }
                            )
                        }
                    }

                    // Pemilih Tanggal Khusus Opsi "Pengajuan Hari Lain"
                    if (pickupOption == OPTION_OTHER_DAY) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MintCanvasBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (requestedDateError != null) DangerRed else MintBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = openRequestedDatePicker)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Tanggal Pengajuan Penjemputan *",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (requestedDateError != null) DangerRed else Slate600
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = if (requestedDate.isBlank()) {
                                            "Pilih hari / tanggal yang diinginkan"
                                        } else {
                                            formatRequestedDate(requestedDate)
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (requestedDate.isBlank()) Color(0xFF94A3B8) else Slate900
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = "Pilih tanggal",
                                    tint = if (requestedDateError != null) DangerRed else EmeraldPrimary
                                )
                            }
                        }

                        requestedDateError?.let { err ->
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = DangerRed
                            )
                        }
                    }
                }
            }

            // KARTU 3: Titik Koordinat GPS & Catatan
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(22.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Titik Koordinat GPS",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Digunakan petugas untuk navigasi cepat menuju titik penjemputan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val currentLat = latitude
                    val currentLng = longitude
                    if (currentLat != null && currentLng != null) {
                        Surface(
                            color = MintBentoSoft,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = EmeraldPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "Koordinat GPS Terkunci",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldDeep
                                    )
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "%.6f, %.6f",
                                            currentLat,
                                            currentLng
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Slate600
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = requestGpsLock,
                                enabled = !isFetchingGps,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MintBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MintCanvasBg,
                                    contentColor = EmeraldDeep
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                if (isFetchingGps) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = EmeraldPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Memuat...", fontWeight = FontWeight.SemiBold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Perbarui", fontWeight = FontWeight.Bold)
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    val opened = LocationHelper.openInMaps(
                                        context = context,
                                        latitude = currentLat,
                                        longitude = currentLng,
                                        label = "Lokasi Penjemputan RosokIn"
                                    )
                                    if (!opened) {
                                        gpsError = "Aplikasi Google Maps tidak ditemukan di perangkat ini."
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = MintBentoSoft,
                                    contentColor = EmeraldDeep
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Map,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lihat Peta", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = requestGpsLock,
                            enabled = !isFetchingGps,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = MintCanvasBg,
                                contentColor = EmeraldDeep
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            if (isFetchingGps) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = EmeraldPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Mengambil Lokasi GPS...", fontWeight = FontWeight.SemiBold)
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Kunci Koordinat GPS", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    gpsError?.let { err ->
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Catatan / Patokan Alamat *",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = notes,
                        onValueChange = {
                            notes = it
                            if (notesError != null && it.isNotBlank()) {
                                notesError = null
                            }
                        },
                        placeholder = {
                            Text(
                                text = "Contoh: Rumah pagar hijau sebelah warung, rosok ditaruh di teras",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF94A3B8)
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = null,
                                tint = if (notesError != null) DangerRed else EmeraldPrimary
                            )
                        },
                        minLines = 3,
                        maxLines = 4,
                        isError = notesError != null,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EmeraldPrimary,
                            unfocusedBorderColor = MintBorder,
                            errorBorderColor = DangerRed,
                            focusedContainerColor = MintCanvasBg,
                            unfocusedContainerColor = MintCanvasBg,
                            errorContainerColor = MintCanvasBg
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    notesError?.let { err ->
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = err,
                            style = MaterialTheme.typography.bodySmall,
                            color = DangerRed
                        )
                    }
                }
            }

            // TOMBOL KIRIM UTAMA
            Button(
                enabled = !uiState.isSubmitting,
                onClick = {
                    val catErr = if (selectedCategoryIds.isEmpty()) {
                        "Pilih minimal 1 kategori barang rosok."
                    } else {
                        null
                    }
                    val reqDateErr = if (pickupOption == OPTION_OTHER_DAY && requestedDate.isBlank()) {
                        "Pilih tanggal pengajuan penjemputan terlebih dahulu."
                    } else {
                        null
                    }
                    val locErr = if (latitude == null || longitude == null) {
                        "Kunci titik koordinat GPS terlebih dahulu."
                    } else {
                        null
                    }
                    val noteErr = when {
                        notes.isBlank() -> "Catatan / patokan alamat wajib diisi."
                        notes.length > 250 -> "Catatan maksimal 250 karakter."
                        else -> null
                    }

                    categoryError = catErr
                    requestedDateError = reqDateErr
                    gpsError = locErr
                    notesError = noteErr

                    if (catErr == null && reqDateErr == null && locErr == null && noteErr == null) {
                        val cleanNotes = notes.trim()
                        val finalNotes = if (
                            pickupOption == OPTION_OTHER_DAY &&
                            requestedDate.isNotBlank() &&
                            !cleanNotes.startsWith("[Pengajuan Tanggal:")
                        ) {
                            "[Pengajuan Tanggal: ${formatRequestedDate(requestedDate)}] $cleanNotes"
                        } else {
                            cleanNotes
                        }

                        viewModel.submitPickups(
                            editingId = initialPickup?.id,
                            categoryIds = selectedCategoryIds.toList(),
                            locationType = locationType,
                            pickupOption = pickupOption,
                            latitude = latitude!!,
                            longitude = longitude!!,
                            notes = finalNotes,
                            onSuccess = onSuccess
                        )
                    }
                },
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Mengirim Laporan...", fontWeight = FontWeight.Bold)
                } else {
                    Text(
                        text = when {
                            isEditMode -> "Simpan Perubahan Laporan"
                            selectedCategoryIds.size > 1 -> "Kirim ${selectedCategoryIds.size} Laporan"
                            else -> "Kirim Laporan Penjemputan"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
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