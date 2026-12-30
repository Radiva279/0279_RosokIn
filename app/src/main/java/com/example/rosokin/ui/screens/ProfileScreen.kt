package com.example.rosokin.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
import com.example.rosokin.ui.viewmodel.AuthViewModel
import com.example.rosokin.utils.Validators
import kotlinx.coroutines.delay

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel,
    onNavigateBack: (() -> Unit)? = null,
    onLoggedOut: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val user = uiState.user

    var fullName by remember(user?.id, user?.fullName) { mutableStateOf(user?.fullName.orEmpty()) }
    var noHp by remember(user?.id, user?.noHp) { mutableStateOf(user?.noHp.orEmpty()) }
    var address by remember(user?.id, user?.address) { mutableStateOf(user?.address.orEmpty()) }
    var rt by remember(user?.id, user?.rt) { mutableStateOf(user?.rt.orEmpty()) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var rtError by remember { mutableStateOf<String?>(null) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val hasChanges = remember(fullName, noHp, address, rt, user) {
        fullName.trim() != user?.fullName.orEmpty().trim() ||
                noHp.trim() != user?.noHp.orEmpty().trim() ||
                address.trim() != user?.address.orEmpty().trim() ||
                rt.trim() != user?.rt.orEmpty().trim()
    }

    val avatarInitial = (fullName.ifBlank { user?.fullName.orEmpty() })
        .trim()
        .firstOrNull()
        ?.uppercaseChar()
        ?.toString()
        ?: "W"

    val roleBadgeText = when {
        user?.role.equals("ADMIN_PEMUDA", ignoreCase = true) -> "Admin FKPP Segoro"
        rt.isNotBlank() -> "Warga • ${rt.trim()}"
        else -> "Warga Potorono"
    }

    val bannerMessage = uiState.errorMessage ?: uiState.successMessage
    val isBannerError = uiState.errorMessage != null

    LaunchedEffect(bannerMessage) {
        if (bannerMessage != null) {
            delay(4000)
            viewModel.clearMessages()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MintCanvasBg)
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 14.dp, bottom = 44.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Ringan
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (onNavigateBack != null) {
                Surface(
                    onClick = onNavigateBack,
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
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Profil Saya",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate900
                )
                Text(
                    text = "Kelola identitas dan alamat penjemputan",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate600
                )
            }
        }

        // Kartu Identitas Bento (Avatar + Nama + Badge)
        Surface(
            color = MintBentoCard,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 3.dp,
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = avatarInitial,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldDeep
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = fullName.ifBlank { "Warga RosokIn" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.85f),
                        shape = CircleShape
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = EmeraldPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = roleBadgeText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldDeep
                            )
                        }
                    }
                }
            }
        }

        bannerMessage?.let { msg ->
            FeedbackBanner(
                message = msg,
                isError = isBannerError,
                onDismiss = { viewModel.clearMessages() }
            )
        }

        // Kartu Form Ubah Informasi Profil
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Ubah Informasi Profil",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )

                ProfileBentoField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        nameError = null
                    },
                    label = "Nama Lengkap",
                    leadingIcon = Icons.Rounded.Person,
                    errorText = nameError
                )

                ProfileBentoField(
                    value = noHp,
                    onValueChange = {
                        noHp = it
                        phoneError = null
                    },
                    label = "Nomor HP",
                    leadingIcon = Icons.Rounded.Phone,
                    errorText = phoneError
                )

                ProfileBentoField(
                    value = address,
                    onValueChange = {
                        address = it
                        addressError = null
                    },
                    label = "Alamat Lengkap",
                    leadingIcon = Icons.Rounded.Home,
                    errorText = addressError
                )

                ProfileBentoField(
                    value = rt,
                    onValueChange = {
                        rt = it
                        rtError = null
                    },
                    label = "Wilayah RT",
                    leadingIcon = Icons.Rounded.LocationOn,
                    errorText = rtError
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        val nErr = Validators.validateFullName(fullName)
                        val pErr = Validators.validatePhone(noHp)
                        val aErr = Validators.validateAddress(address)
                        val rErr = Validators.validateRt(rt)

                        nameError = nErr
                        phoneError = pErr
                        addressError = aErr
                        rtError = rErr

                        if (nErr == null && pErr == null && aErr == null && rErr == null) {
                            viewModel.updateProfile(
                                fullName = fullName.trim(),
                                noHp = noHp.trim(),
                                address = address.trim(),
                                rt = rt.trim()
                            )
                        }
                    },
                    enabled = !uiState.isLoading && hasChanges,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = MintBentoSoft,
                        disabledContentColor = Slate600
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menyimpan...", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = if (hasChanges) "Simpan Perubahan" else "Tidak Ada Perubahan",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Tombol Keluar Akun
        OutlinedButton(
            onClick = { showLogoutDialog = true },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = DangerRed
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Keluar dari Akun", fontWeight = FontWeight.Bold)
        }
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
                Text("Sesi login Anda akan diakhiri. Anda perlu masuk kembali untuk menggunakan RosokIn.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout(onLoggedOut)
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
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
private fun ProfileBentoField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    errorText: String?
) {
    Column {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = EmeraldPrimary
                )
            },
            singleLine = true,
            isError = errorText != null,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = MintBorder,
                focusedContainerColor = MintCanvasBg,
                unfocusedContainerColor = MintCanvasBg,
                focusedLabelColor = EmeraldDeep
            ),
            modifier = Modifier.fillMaxWidth()
        )
        errorText?.let { err ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = DangerRed
            )
        }
    }
}