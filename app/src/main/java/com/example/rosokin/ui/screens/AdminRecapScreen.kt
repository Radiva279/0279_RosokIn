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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.RecapItemDto
import com.example.rosokin.ui.components.EmptyStateView
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoCard
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.viewmodel.CollectionViewModel
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

@Composable
fun AdminRecapScreen(viewModel: CollectionViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val summary = uiState.summary
    val itemsList = uiState.recapItems

    LaunchedEffect(Unit) {
        viewModel.loadRecap()
    }

    LaunchedEffect(uiState.feedbackMessage) {
        if (uiState.feedbackMessage != null) {
            delay(4.seconds)
            viewModel.clearFeedback()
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
                    text = "Rekap Penjemputan",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Text(
                    text = "Ringkasan berat & karung rosok FKPP Segoro",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }

            Surface(
                onClick = { viewModel.loadRecap() },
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

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 8.dp,
                bottom = 36.dp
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

            if (uiState.isLoadingRecap && itemsList.isEmpty()) {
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
            } else {
                // Kartu Bento Ringkasan Total
                item {
                    Surface(
                        color = MintBentoCard,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "Total Terkumpul",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                RecapSummaryBox(
                                    label = "Total Berat",
                                    value = String.format(Locale.US, "%.1f kg", summary.totalWeightKg),
                                    icon = Icons.Rounded.Scale,
                                    modifier = Modifier.weight(1f)
                                )
                                RecapSummaryBox(
                                    label = "Total Karung",
                                    value = "${summary.totalSacks} karung",
                                    icon = Icons.Rounded.Inventory2,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                if (itemsList.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "Rincian rekap masih kosong",
                            subtitle = "Data rekap akan muncul setelah ada penjemputan yang dicatat.",
                            icon = Icons.Rounded.Analytics
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "Rincian Penjemputan",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Slate900,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(itemsList) { item ->
                        RecapItemBentoCard(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun RecapSummaryBox(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White.copy(alpha = 0.92f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(MintBentoSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = EmeraldPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Slate900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Slate600
            )
        }
    }
}

@Composable
private fun RecapItemBentoCard(item: RecapItemDto) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MintBorder.copy(alpha = 0.6f)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MintBentoSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column {
                    Text(
                        text = item.categoryName.ifBlank { "Kategori Rosok" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.sackCount} karung",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Surface(
                color = MintBentoSoft,
                shape = CircleShape
            ) {
                Text(
                    text = String.format(Locale.US, "%.1f kg", item.weightKg),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldDeep,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }
}