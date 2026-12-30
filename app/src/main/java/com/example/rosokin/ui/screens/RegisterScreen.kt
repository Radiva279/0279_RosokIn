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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.rosokin.R
import com.example.rosokin.ui.components.FeedbackBanner
import com.example.rosokin.ui.components.RosokPrimaryButton
import com.example.rosokin.ui.components.RosokTextField
import com.example.rosokin.ui.theme.EmeraldAccent
import com.example.rosokin.ui.theme.EmeraldDeep
import com.example.rosokin.ui.theme.EmeraldPrimary
import com.example.rosokin.ui.theme.MintBentoSoft
import com.example.rosokin.ui.theme.MintBorder
import com.example.rosokin.ui.viewmodel.AuthViewModel
import com.example.rosokin.utils.Validators

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var fullName by remember { mutableStateOf("") }
    var noHp by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var rt by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var addressError by remember { mutableStateOf<String?>(null) }
    var rtError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearMessages() }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            bottomStart = dimensionResource(R.dimen.radius_header_bottom),
                            bottomEnd = dimensionResource(R.dimen.radius_header_bottom)
                        )
                    )
                    .background(
                        Brush.linearGradient(
                            colors = listOf(EmeraldDeep, EmeraldPrimary, EmeraldAccent)
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 38.dp, y = (-26).dp)
                        .size(144.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-16).dp, y = 24.dp)
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            start = dimensionResource(R.dimen.spacing_xl),
                            end = dimensionResource(R.dimen.spacing_xl),
                            top = dimensionResource(R.dimen.spacing_md),
                            bottom = 48.dp
                        )
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                        modifier = Modifier.size(42.dp)
                    ) {
                        IconButton(
                            enabled = !uiState.isLoading,
                            onClick = onNavigateBack
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(R.string.auth_register_title),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(R.string.auth_register_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-24).dp)
                    .padding(horizontal = dimensionResource(R.dimen.spacing_xl))
            ) {
                Card(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_xl)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MintBorder),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.elevation_card)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_xl))) {
                        Text(
                            text = stringResource(R.string.auth_register_header),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        uiState.errorMessage?.let {
                            FeedbackBanner(
                                message = it,
                                isError = true,
                                onDismiss = { viewModel.clearMessages() }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        RegisterSectionHeader(title = "1. Data Diri")

                        RosokTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it.take(60)
                                nameError = Validators.validateFullName(fullName)
                            },
                            label = stringResource(R.string.label_full_name),
                            placeholder = stringResource(R.string.hint_full_name),
                            leadingIcon = Icons.Rounded.Person,
                            errorText = nameError,
                            enabled = !uiState.isLoading
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

                        RosokTextField(
                            value = noHp,
                            onValueChange = {
                                noHp = it.filter { ch -> ch.isDigit() }.take(14)
                                phoneError = Validators.validatePhone(noHp)
                            },
                            label = stringResource(R.string.label_phone),
                            placeholder = stringResource(R.string.hint_phone),
                            leadingIcon = Icons.Rounded.Phone,
                            keyboardType = KeyboardType.Phone,
                            errorText = phoneError,
                            enabled = !uiState.isLoading
                        )

                        HorizontalDivider(
                            color = MintBorder.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 18.dp)
                        )

                        RegisterSectionHeader(title = "2. Alamat Domisili")

                        RosokTextField(
                            value = address,
                            onValueChange = {
                                address = it.take(200)
                                addressError = Validators.validateAddress(address)
                            },
                            label = stringResource(R.string.label_address),
                            placeholder = stringResource(R.string.hint_address),
                            leadingIcon = Icons.Rounded.Home,
                            singleLine = false,
                            maxLines = 3,
                            errorText = addressError,
                            enabled = !uiState.isLoading
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

                        RosokTextField(
                            value = rt,
                            onValueChange = {
                                rt = it.take(6)
                                rtError = Validators.validateRt(rt)
                            },
                            label = stringResource(R.string.label_rt),
                            placeholder = stringResource(R.string.hint_rt),
                            leadingIcon = Icons.Rounded.LocationOn,
                            errorText = rtError,
                            enabled = !uiState.isLoading
                        )

                        HorizontalDivider(
                            color = MintBorder.copy(alpha = 0.7f),
                            modifier = Modifier.padding(vertical = 18.dp)
                        )

                        RegisterSectionHeader(title = "3. Keamanan Akun")

                        RosokTextField(
                            value = password,
                            onValueChange = {
                                password = it.filterNot { ch -> ch.isWhitespace() }
                                passwordError = Validators.validateNewPassword(password)
                                if (confirmPassword.isNotEmpty()) {
                                    confirmError = Validators.validateConfirmPassword(password, confirmPassword)
                                }
                            },
                            label = stringResource(R.string.label_password),
                            placeholder = "Min. 8 karakter (huruf & angka)",
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            errorText = passwordError,
                            enabled = !uiState.isLoading
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))

                        RosokTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it.filterNot { ch -> ch.isWhitespace() }
                                confirmError = Validators.validateConfirmPassword(password, confirmPassword)
                            },
                            label = stringResource(R.string.label_confirm_password),
                            placeholder = stringResource(R.string.hint_confirm_password),
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            errorText = confirmError,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxl)))

                        RosokPrimaryButton(
                            text = stringResource(R.string.auth_register_button),
                            isLoading = uiState.isLoading,
                            onClick = {
                                focusManager.clearFocus()
                                nameError = Validators.validateFullName(fullName)
                                phoneError = Validators.validatePhone(noHp)
                                addressError = Validators.validateAddress(address)
                                rtError = Validators.validateRt(rt)
                                passwordError = Validators.validateNewPassword(password)
                                confirmError = Validators.validateConfirmPassword(password, confirmPassword)

                                val allValid = listOf(
                                    nameError,
                                    phoneError,
                                    addressError,
                                    rtError,
                                    passwordError,
                                    confirmError
                                ).all { it == null }

                                if (allValid) {
                                    viewModel.register(
                                        fullName = Validators.normalizeFullName(fullName),
                                        noHp = noHp.trim(),
                                        password = password,
                                        address = address.trim().replace(Regex("\\s+"), " "),
                                        rt = Validators.normalizeRt(rt),
                                        onSuccess = onRegisterSuccess
                                    )
                                }
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Surface(
                    color = MintBentoSoft,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_lg)),
                    border = BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sudah punya akun?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            enabled = !uiState.isLoading,
                            onClick = onNavigateBack
                        ) {
                            Text(
                                text = "Masuk di sini",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = EmeraldPrimary,
        modifier = Modifier.padding(bottom = 10.dp)
    )
}