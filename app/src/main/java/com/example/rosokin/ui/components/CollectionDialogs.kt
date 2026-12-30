package com.example.rosokin.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rosokin.data.model.PickupDto
import com.example.rosokin.data.model.ReceiptDto
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.theme.MintCanvasBg
import com.example.rosokin.ui.theme.Slate600
import com.example.rosokin.ui.theme.Slate900
import com.example.rosokin.ui.theme.StatusSelesaiBg
import com.example.rosokin.ui.theme.StatusSelesaiText
import com.example.rosokin.utils.DateTimeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class PendingCollectionInput(
    val weightKg: Double,
    val sackCount: Int,
    val notes: String?
)

@Composable
fun RecordCollectionDialog(
    pickup: PickupDto,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (weightKg: Double, sackCount: Int, notes: String?) -> Unit
) {
    var weightText by remember { mutableStateOf("") }
    var sackText by remember { mutableStateOf("1") }
    var notesText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var pendingConfirm by remember { mutableStateOf<PendingCollectionInput?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Catat Hasil Pengambilan",
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Kategori: ${pickup.categoryName ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = EmeraldPrimary
                )

                OutlinedTextField(
                    value = weightText,
                    onValueChange = {
                        weightText = it.replace(',', '.')
                        errorText = null
                    },
                    label = { Text("Berat Barang (kg)") },
                    placeholder = { Text("Contoh: 5.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sackText,
                    onValueChange = {
                        sackText = it.filter { ch -> ch.isDigit() }
                        errorText = null
                    },
                    label = { Text("Jumlah Karung") },
                    placeholder = { Text("Minimal 1") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it.take(200) },
                    label = { Text("Catatan Petugas (Opsional)") },
                    placeholder = { Text("Contoh: Barang sudah dipilah bersih") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                errorText?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                onClick = {
                    val weight = weightText.toDoubleOrNull()
                    val sacks = sackText.toIntOrNull()
                    when {
                        weight == null || weight <= 0.0 -> {
                            errorText = "Berat harus angka lebih dari 0 kg."
                        }
                        sacks == null || sacks < 1 -> {
                            errorText = "Jumlah karung minimal 1."
                        }
                        else -> {
                            pendingConfirm = PendingCollectionInput(
                                weightKg = weight,
                                sackCount = sacks,
                                notes = notesText.trim().takeIf { it.isNotEmpty() }
                            )
                        }
                    }
                }
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Simpan & Selesaikan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(enabled = !isSubmitting, onClick = onDismiss) {
                Text("Batal")
            }
        }
    )

    // Dialog Konfirmasi Eksplisit Sebelum Menyelesaikan Penjemputan (SRS 5.2a & 1.5.7)
    pendingConfirm?.let { input ->
        AlertDialog(
            onDismissRequest = { if (!isSubmitting) pendingConfirm = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = Color.White,
            title = {
                Text(
                    text = "Konfirmasi Data Timbangan",
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pastikan rincian pengambilan sudah benar. Status laporan akan otomatis berubah menjadi Selesai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                    Surface(
                        color = MintCanvasBg,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MintBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ReceiptRow("Warga", pickup.wargaName ?: "-")
                            ReceiptRow("Kategori", pickup.categoryName ?: "-")
                            ReceiptRow("Berat", "${input.weightKg} kg")
                            ReceiptRow("Jumlah Karung", "${input.sackCount} karung")
                            if (!input.notes.isNullOrBlank()) {
                                ReceiptRow("Catatan", input.notes)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    onClick = {
                        pendingConfirm = null
                        onSubmit(input.weightKg, input.sackCount, input.notes)
                    }
                ) {
                    Text("Ya, Selesaikan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSubmitting,
                    onClick = { pendingConfirm = null }
                ) {
                    Text("Periksa Lagi")
                }
            }
        )
    }
}


@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = Slate900
        )
    }
}
