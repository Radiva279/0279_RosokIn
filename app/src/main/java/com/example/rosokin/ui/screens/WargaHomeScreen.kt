package com.example.rosokin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EventBusy
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.data.model.ScheduleDto
import com.example.rosokin.data.model.UserDto
import com.example.rosokin.ui.components.StatusBadge
import com.example.rosokin.ui.theme.EmeraldAccent
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoCard
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.PickupViewModel
import com.example.rosokin.ui.viewmodel.ScheduleViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private data class WeekDayItem(
    val dayShort: String,
    val dayNumber: String,
    val isoDate: String,
    val isToday: Boolean
)

@Composable
fun WargaHomeScreen(
    user: UserDto?,
    pickupViewModel: PickupViewModel,
    scheduleViewModel: ScheduleViewModel,
    onOpenHistoryClick: () -> Unit,
    onOpenProfileClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onCreatePickupClick: () -> Unit = {}
) {
    val pickupState by pickupViewModel.uiState.collectAsState()
    val scheduleState by scheduleViewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        pickupViewModel.loadPickups(status = "Semua", rt = "")
        scheduleViewModel.loadSchedules()
    }

    val menungguCount = pickupState.pickups.count { it.status.equals("Menunggu", ignoreCase = true) }
    val diprosesCount = pickupState.pickups.count { it.status.equals("Diproses", ignoreCase = true) }
    val selesaiCount = pickupState.pickups.count { it.status.equals("Selesai", ignoreCase = true) }
    val activeTotalCount = menungguCount + diprosesCount + selesaiCount

    val userRt = user?.rt.orFallback("")
    val fullName = user?.fullName.orFallback("Warga")
    val avatarInitial = fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "W"

    val weekDays = remember { buildCurrentWeekDays() }
    val todayDisplay = remember { formatTodayHeader() }
    val greetingText = remember { getTimeGreeting() }

    val scheduledDates = remember(scheduleState.schedules) {
        scheduleState.schedules.mapNotNull { it.collectionDate?.trim()?.take(10) }.toSet()
    }
    val nearestSchedule = remember(scheduleState.schedules, userRt) {
        pickNearestSchedule(scheduleState.schedules, userRt)
    }
    val recentPickups = remember(pickupState.pickups) {
        pickupState.pickups.take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(14.dp))

        // 1. TOP HEADER (Ringan, Avatar + Sapaan + Aksi Bulat Putih)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenProfileClick)
                    .padding(end = 8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MintBentoCard,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = avatarInitial,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldDeep
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = greetingText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Text(
                        text = fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = {
                        pickupViewModel.loadPickups(status = "Semua", rt = "")
                        scheduleViewModel.loadSchedules()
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

                Surface(
                    onClick = { showLogoutDialog = true },
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Keluar",
                            tint = EmeraldDeep,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Badge Wilayah & Brand RosokIn
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (userRt.isNotEmpty()) "$userRt • Potorono" else "Wilayah Potorono",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(16.dp),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Recycling,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "RosokIn",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = EmeraldDeep
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 2. BENTO CARD UTAMA: Kalender 7 Hari + 3 Mini Stat Card
        Surface(
            color = MintBentoCard,
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = todayDisplay,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Surface(
                        color = Color.White.copy(alpha = 0.7f),
                        shape = CircleShape
                    ) {
                        Text(
                            text = "Minggu Ini",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = EmeraldDeep,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Strip Tanggal 7 Hari
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    weekDays.forEach { day ->
                        val hasSchedule = day.isoDate in scheduledDates
                        WeekDayPill(
                            item = day,
                            hasSchedule = hasSchedule
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3 Mini Kartu Status di dalam Bento
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BentoStatMiniCard(
                        title = "Menunggu",
                        count = menungguCount,
                        icon = Icons.Rounded.HourglassTop,
                        iconTint = Color(0xFFD97706),
                        iconBg = Color(0xFFFEF3C7),
                        onClick = onOpenHistoryClick,
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatMiniCard(
                        title = "Diproses",
                        count = diprosesCount,
                        icon = Icons.Rounded.LocalShipping,
                        iconTint = Color(0xFF2563EB),
                        iconBg = Color(0xFFDBEAFE),
                        onClick = onOpenHistoryClick,
                        modifier = Modifier.weight(1f)
                    )
                    BentoStatMiniCard(
                        title = "Selesai",
                        count = selesaiCount,
                        icon = Icons.Rounded.CheckCircle,
                        iconTint = EmeraldPrimary,
                        iconBg = MintBentoSoft,
                        onClick = onOpenHistoryClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 3. BENTO PROGRESS CARD (Gaya Daily Target + Circular Progress Ring)
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kontribusi Rosok",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (activeTotalCount == 0) {
                            "Belum ada laporan aktif. Yuk mulai pilah rosok!"
                        } else {
                            "$selesaiCount dari $activeTotalCount laporan telah selesai dijemput"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onCreatePickupClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldPrimary,
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Lapor Rosok",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Progress Ring Canvas
                ContributionProgressRing(
                    completed = selesaiCount,
                    total = activeTotalCount
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. SECTION: Jadwal Keliling Terdekat
        Text(
            text = "Jadwal Keliling Terdekat",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Slate900
        )

        Spacer(modifier = Modifier.height(10.dp))

        when {
            scheduleState.isLoading -> {
                HomeBentoLoadingCard()
            }

            nearestSchedule == null -> {
                EmptyScheduleBentoCard()
            }

            else -> {
                val isUserRtMatch = userRt.isNotEmpty() &&
                        (nearestSchedule.rt.orFallback("").equals(userRt, ignoreCase = true) ||
                                nearestSchedule.rt.orFallback("").contains("semua", ignoreCase = true))
                NearestScheduleBentoCard(
                    schedule = nearestSchedule,
                    isUserRtMatch = isUserRtMatch
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // 5. SECTION: Laporan Terbaru
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Laporan Terbaru",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenHistoryClick)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldPrimary
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when {
            pickupState.isLoading -> {
                HomeBentoLoadingCard()
            }

            recentPickups.isEmpty() -> {
                EmptyPickupBentoCard()
            }

            else -> {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    recentPickups.forEach { pickup ->
                        RecentPickupBentoCard(
                            pickup = pickup,
                            onClick = onOpenHistoryClick
                        )
                    }
                }
            }
        }

        // Jarak bawah lega agar tidak mepet BottomNav Diamond
        Spacer(modifier = Modifier.height(32.dp))
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = {
                Text(
                    text = "Keluar dari Akun?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text("Anda perlu masuk kembali menggunakan nomor HP dan kata sandi untuk mengakses RosokIn.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogoutClick()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Ya, Keluar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun WeekDayPill(
    item: WeekDayItem,
    hasSchedule: Boolean
) {
    Surface(
        color = if (item.isToday) EmeraldPrimary else Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (item.isToday) 4.dp else 0.dp,
        modifier = Modifier.width(42.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.dayShort,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = if (item.isToday) Color.White.copy(alpha = 0.85f) else Slate600
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(
                        if (item.isToday) Color.White else Color.Transparent
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.dayNumber,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isToday) EmeraldPrimary else Slate900
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            hasSchedule && item.isToday -> Color.White
                            hasSchedule -> EmeraldPrimary
                            else -> Color.Transparent
                        }
                    )
            )
        }
    }
}

@Composable
private fun BentoStatMiniCard(
    title: String,
    count: Int,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = Color.White.copy(alpha = 0.88f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Slate900
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Slate600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ContributionProgressRing(
    completed: Int,
    total: Int
) {
    val progress = if (total > 0) (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = (progress * 100).toInt()

    Box(
        modifier = Modifier.size(96.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 10.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(inset, inset)

            // Track belakang pastel
            drawArc(
                color = MintBentoCard,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Progress hijau
            if (progress > 0f) {
                drawArc(
                    color = EmeraldAccent,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = EmeraldDeep
            )
            Text(
                text = "$completed/$total",
                style = MaterialTheme.typography.labelSmall,
                color = Slate600
            )
        }
    }
}

@Composable
private fun NearestScheduleBentoCard(
    schedule: ScheduleDto,
    isUserRtMatch: Boolean
) {
    val rtText = schedule.rt.orFallback("Semua RT")
    val formattedDate = formatIndonesianDate(schedule.collectionDate)
    val timeRange = "${formatShortTime(schedule.startTime)} – ${formatShortTime(schedule.endTime)} WIB"
    val noteText = schedule.notes.orFallback("")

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
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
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
                                modifier = Modifier.size(13.dp)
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

                Surface(
                    color = if (isUserRtMatch) MintBentoCard else Color(0xFFF1F5F9),
                    shape = CircleShape
                ) {
                    Text(
                        text = rtText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isUserRtMatch) EmeraldDeep else Slate600,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            if (noteText.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = MintCanvasBg,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = noteText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentPickupBentoCard(
    pickup: PickupDto,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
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

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pickup.categoryName.orFallback("Barang Rosok"),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${pickup.locationType} • ${pickup.pickupOption}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusBadge(status = pickup.status)
        }
    }
}

@Composable
private fun HomeBentoLoadingCard() {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(26.dp),
                strokeWidth = 3.dp,
                color = EmeraldPrimary
            )
        }
    }
}

@Composable
private fun EmptyScheduleBentoCard() {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MintBentoSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.EventBusy,
                    contentDescription = null,
                    tint = EmeraldDeep,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column {
                Text(
                    text = "Belum ada jadwal keliling",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate900
                )
                Text(
                    text = "Jadwal rutin dari pengurus akan muncul di sini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }
        }
    }
}

@Composable
private fun EmptyPickupBentoCard() {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 22.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Belum ada laporan penjemputan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Slate900
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tekan tombol + di tengah bawah untuk membuat laporan rosok.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate600
            )
        }
    }
}

private fun buildCurrentWeekDays(): List<WeekDayItem> {
    val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val dayShortLabels = listOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")

    val todayCal = Calendar.getInstance()
    val todayIso = isoFormat.format(todayCal.time)

    val startCal = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
    }

    return List(7) { index ->
        val c = (startCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, index) }
        val iso = isoFormat.format(c.time)
        WeekDayItem(
            dayShort = dayShortLabels[c.get(Calendar.DAY_OF_WEEK) - 1],
            dayNumber = c.get(Calendar.DAY_OF_MONTH).toString(),
            isoDate = iso,
            isToday = iso == todayIso
        )
    }
}

private fun formatTodayHeader(): String {
    return try {
        val formatter = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
        "Hari Ini, ${formatter.format(Date())}"
    } catch (_: Exception) {
        "Hari Ini"
    }
}

private fun getTimeGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 4..10 -> "Selamat Pagi,"
        in 11..14 -> "Selamat Siang,"
        in 15..17 -> "Selamat Sore,"
        else -> "Selamat Malam,"
    }
}

private fun pickNearestSchedule(schedules: List<ScheduleDto>, userRt: String): ScheduleDto? {
    if (schedules.isEmpty()) return null

    val nowMillis = System.currentTimeMillis()
    val wibZone = TimeZone.getTimeZone("Asia/Jakarta")
    val dateTimeParser = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
        timeZone = wibZone
        isLenient = false
    }

    fun parseWibMillis(dateRaw: String?, timeRaw: String?, defaultTime: String): Long? {
        val datePart = dateRaw.orFallback("").trim().take(10)
        if (datePart.length < 10) return null
        val cleanTime = timeRaw.orFallback("").trim()
        val timePart = if (cleanTime.length >= 5) cleanTime.substring(0, 5) else defaultTime
        return try {
            dateTimeParser.parse("$datePart $timePart")?.time
        } catch (_: Exception) {
            null
        }
    }

    // Ambil hanya jadwal yang BELUM melewati jam selesai (berlangsung / akan datang)
    // lalu urutkan dari waktu mulai paling dekat
    val activeSchedules = schedules
        .mapNotNull { schedule ->
            val startMillis = parseWibMillis(schedule.collectionDate, schedule.startTime, "00:00")
            val endMillis = parseWibMillis(schedule.collectionDate, schedule.endTime, "23:59")
            if (startMillis != null && endMillis != null && nowMillis <= endMillis) {
                schedule to startMillis
            } else {
                null
            }
        }
        .sortedBy { it.second }
        .map { it.first }

    if (activeSchedules.isEmpty()) return null

    if (userRt.isNotEmpty()) {
        val rtMatch = activeSchedules.firstOrNull {
            val rt = it.rt.orFallback("")
            rt.equals(userRt, ignoreCase = true) || rt.contains("semua", ignoreCase = true)
        }
        if (rtMatch != null) return rtMatch
    }
    return activeSchedules.firstOrNull()
}

private fun formatIndonesianDate(rawDate: String?): String {
    val clean = rawDate?.trim()?.take(10).orEmpty()
    if (clean.isEmpty()) return "-"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = parser.parse(clean) ?: return clean
        val formatter = SimpleDateFormat("EEEE, dd MMM yyyy", Locale("id", "ID"))
        formatter.format(date)
    } catch (_: Exception) {
        clean
    }
}

private fun formatShortTime(rawTime: String?): String {
    val clean = rawTime?.trim().orEmpty()
    return if (clean.length >= 5) clean.substring(0, 5) else clean.ifEmpty { "--:--" }
}

private fun String?.orFallback(fallback: String): String =
    this?.trim()?.takeIf { it.isNotEmpty() } ?: fallback