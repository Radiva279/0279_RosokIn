package com.example.rosokin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.ui.theme.MintCanvasBg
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

    LaunchedEffect(Unit) {
        viewModel.loadSchedules(uiState.rtFilter)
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