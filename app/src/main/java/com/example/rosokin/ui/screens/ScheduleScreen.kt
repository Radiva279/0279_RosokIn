package com.example.rosokin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.mutableLongStateOf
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
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.ui.components.EmptyStateView
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.theme.DangerRed
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoCard
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.ScheduleViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.time.Duration.Companion.seconds

private enum class ScheduleStatus(val label: String) {
    UPCOMING("Terjadwal"),
    ONGOING("Berlangsung"),
    FINISHED("Selesai")
}

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    isAdmin: Boolean
) {
    val uiState by viewModel.uiState.collectAsState()

    var showFormDialog by remember { mutableStateOf(false) }
    var editingSchedule by remember { mutableStateOf<ScheduleDto?>(null) }
    var scheduleToDelete by remember { mutableStateOf<ScheduleDto?>(null) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val activeSchedules = remember(uiState.schedules, nowMillis) {
        uiState.schedules
            .filter { resolveScheduleStatus(it, nowMillis) != ScheduleStatus.FINISHED }
            .sortedWith(
                compareBy<ScheduleDto> {
                    if (resolveScheduleStatus(it, nowMillis) == ScheduleStatus.ONGOING) 0 else 1
                }.thenBy { parseScheduleStartMillis(it) ?: Long.MAX_VALUE }
            )
    }

    val finishedSchedules = remember(uiState.schedules, nowMillis) {
        uiState.schedules
            .filter { resolveScheduleStatus(it, nowMillis) == ScheduleStatus.FINISHED }
            .sortedByDescending { parseScheduleStartMillis(it) ?: Long.MIN_VALUE }
    }

    LaunchedEffect(Unit) {
        viewModel.loadSchedules(uiState.rtFilter)
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30.seconds)
            nowMillis = System.currentTimeMillis()
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(4.seconds)
            viewModel.clearFeedback()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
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
                        text = "Jadwal Keliling RT",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )
                    Text(
                        text = if (isAdmin) {
                            "Kelola jadwal penjemputan rutin per wilayah RT"
                        } else {
                            "Jadwal penjemputan rutin barang rosok warga"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }

                Surface(
                    onClick = {
                        nowMillis = System.currentTimeMillis()
                        viewModel.loadSchedules(uiState.rtFilter)
                    },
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

            // Kolom Pencarian RT Model Pil Putih
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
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
                        if (uiState.rtFilter.isEmpty()) {
                            Text(
                                text = "Cari berdasarkan RT (mis. RT 12)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        BasicTextField(
                            value = uiState.rtFilter,
                            onValueChange = { viewModel.onRtFilterChange(it) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = Slate900),
                            cursorBrush = SolidColor(EmeraldPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (uiState.rtFilter.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.onRtFilterChange("") },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Hapus filter",
                                tint = Slate600,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Daftar Jadwal Keliling (Aktif di atas, Selesai di bawah)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 10.dp,
                    bottom = if (isAdmin) 96.dp else 32.dp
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
                } else if (uiState.schedules.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Belum ada jadwal ditemukan",
                            subtitle = if (uiState.rtFilter.isNotBlank()) {
                                "Tidak ada jadwal untuk pencarian \"${uiState.rtFilter}\"."
                            } else if (isAdmin) {
                                "Tekan tombol Tambah di kanan bawah untuk membuat jadwal baru."
                            } else {
                                "Jadwal penjemputan rutin dari pengurus akan ditampilkan di sini."
                            },
                            icon = Icons.Rounded.EventNote
                        )
                    }
                } else {
                    items(activeSchedules, key = { it.id }) { schedule ->
                        val status = remember(
                            schedule.collectionDate,
                            schedule.startTime,
                            schedule.endTime,
                            nowMillis
                        ) {
                            resolveScheduleStatus(schedule, nowMillis)
                        }

                        ScheduleBentoCard(
                            schedule = schedule,
                            status = status,
                            isAdmin = isAdmin,
                            onEditClick = {
                                editingSchedule = schedule
                                showFormDialog = true
                            },
                            onDeleteClick = { scheduleToDelete = schedule }
                        )
                    }

                    if (finishedSchedules.isNotEmpty()) {
                        item(key = "header_finished_schedules") {
                            Text(
                                text = "Riwayat Jadwal Selesai",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Slate600,
                                modifier = Modifier.padding(
                                    top = if (activeSchedules.isNotEmpty()) 8.dp else 0.dp,
                                    bottom = 2.dp
                                )
                            )
                        }

                        items(finishedSchedules, key = { it.id }) { schedule ->
                            ScheduleBentoCard(
                                schedule = schedule,
                                status = ScheduleStatus.FINISHED,
                                isAdmin = isAdmin,
                                onEditClick = {
                                    editingSchedule = schedule
                                    showFormDialog = true
                                },
                                onDeleteClick = { scheduleToDelete = schedule }
                            )
                        }
                    }
                }
            }
        }

        // FAB Tambah Jadwal di Kanan Bawah (Khusus Admin)
        if (isAdmin) {
            ExtendedFloatingActionButton(
                onClick = {
                    editingSchedule = null
                    showFormDialog = true
                },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Tambah Jadwal"
                    )
                },
                text = {
                    Text(
                        text = "Tambah",
                        fontWeight = FontWeight.Bold
                    )
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
            )
        }
    }
}

@Composable
private fun ScheduleBentoCard(
    schedule: ScheduleDto,
    status: ScheduleStatus,
    isAdmin: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val formattedDate = formatScheduleDate(schedule.collectionDate)
    val timeRange = "${formatScheduleTime(schedule.startTime)} – ${formatScheduleTime(schedule.endTime)} WIB"
    val isFinished = status == ScheduleStatus.FINISHED

    val iconBg = if (isFinished) Color(0xFFF1F5F9) else MintBentoSoft
    val iconTint = if (isFinished) Slate600 else EmeraldPrimary

    val statusBg = when (status) {
        ScheduleStatus.UPCOMING -> MintBentoSoft
        ScheduleStatus.ONGOING -> EmeraldPrimary
        ScheduleStatus.FINISHED -> Color(0xFFF1F5F9)
    }
    val statusTextColor = when (status) {
        ScheduleStatus.UPCOMING -> EmeraldDeep
        ScheduleStatus.ONGOING -> Color.White
        ScheduleStatus.FINISHED -> Slate600
    }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (isFinished) 1.dp else 2.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(iconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isFinished) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isFinished) Slate600 else Slate900
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = Slate600,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = timeRange,
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        color = MintBentoCard,
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = EmeraldDeep,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = schedule.rt.ifBlank { "Semua RT" },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                    }

                    Surface(
                        color = statusBg,
                        shape = CircleShape
                    ) {
                        Text(
                            text = status.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = statusTextColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (!schedule.notes.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MintCanvasBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = schedule.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            if (!schedule.adminName.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonOutline,
                        contentDescription = null,
                        tint = Slate600,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Dijadwalkan oleh: ${schedule.adminName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isAdmin) {
                Spacer(modifier = Modifier.height(12.dp))
                if (isFinished) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jadwal telah selesai & tidak dapat diubah",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate600,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = onDeleteClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DangerRed
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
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
                            onClick = onDeleteClick,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = DangerRed
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private fun resolveScheduleStatus(schedule: ScheduleDto, nowMillis: Long): ScheduleStatus {
    val datePart = schedule.collectionDate.trim().take(10)
    val startPart = formatScheduleTime(schedule.startTime)
    val endPart = formatScheduleTime(schedule.endTime)
    if (datePart.length < 10 || startPart == "--:--" || endPart == "--:--") {
        return ScheduleStatus.UPCOMING
    }

    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            isLenient = false
        }
        val startMillis = parser.parse("$datePart $startPart")?.time ?: return ScheduleStatus.UPCOMING
        val endMillis = parser.parse("$datePart $endPart")?.time ?: return ScheduleStatus.UPCOMING

        when {
            nowMillis > endMillis -> ScheduleStatus.FINISHED
            nowMillis >= startMillis -> ScheduleStatus.ONGOING
            else -> ScheduleStatus.UPCOMING
        }
    } catch (_: Exception) {
        ScheduleStatus.UPCOMING
    }
}

private fun parseScheduleStartMillis(schedule: ScheduleDto): Long? {
    val datePart = schedule.collectionDate.trim().take(10)
    val startPart = formatScheduleTime(schedule.startTime)
    if (datePart.length < 10 || startPart == "--:--") return null
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("Asia/Jakarta")
            isLenient = false
        }
        parser.parse("$datePart $startPart")?.time
    } catch (_: Exception) {
        null
    }
}

private fun formatScheduleDate(rawDate: String?): String {
    val clean = rawDate?.trim()?.take(10).orEmpty()
    if (clean.isEmpty()) return "-"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(clean) ?: return clean
        val formatter = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.forLanguageTag("id-ID"))
        formatter.format(date)
    } catch (_: Exception) {
        clean
    }
}

private fun formatScheduleTime(rawTime: String?): String {
    val clean = rawTime?.trim().orEmpty()
    return if (clean.length >= 5) clean.substring(0, 5) else clean.ifEmpty { "--:--" }
}