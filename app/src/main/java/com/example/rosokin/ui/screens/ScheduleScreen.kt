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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.ui.theme.EmeraldDeep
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
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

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