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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
fun LoginScreen(
    viewModel: AuthViewModel,
    onLoginSuccess: (String) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var noHp by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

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
                        .offset(x = 42.dp, y = (-28).dp)
                        .size(160.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-18).dp, y = 26.dp)
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                )

                Column(
                    horizontalAlignment = Alignment.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            start = dimensionResource(R.dimen.spacing_xxl),
                            end = dimensionResource(R.dimen.spacing_xxl),
                            top = dimensionResource(R.dimen.spacing_xl),
                            bottom = 56.dp
                        )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(dimensionResource(R.dimen.logo_container_size))
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Recycling,
                                contentDescription = stringResource(R.string.app_name),
                                tint = Color.White,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_lg))
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Layanan Rosok Warga",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = dimensionResource(R.dimen.spacing_xl))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.radius_xl)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MintBorder),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.elevation_card)
                    )
                ) {
                    Column(modifier = Modifier.padding(dimensionResource(R.dimen.spacing_xxl))) {
                        Text(
                            text = stringResource(R.string.auth_login_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = stringResource(R.string.auth_login_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                        )

                        uiState.errorMessage?.let {
                            FeedbackBanner(
                                message = it,
                                isError = true,
                                onDismiss = { viewModel.clearMessages() }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                        uiState.successMessage?.let {
                            FeedbackBanner(
                                message = it,
                                isError = false,
                                onDismiss = { viewModel.clearMessages() }
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }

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

                        Spacer(modifier = Modifier.height(14.dp))

                        RosokTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                passwordError = Validators.validateLoginPassword(password)
                            },
                            label = stringResource(R.string.label_password),
                            placeholder = stringResource(R.string.hint_password),
                            leadingIcon = Icons.Rounded.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            errorText = passwordError,
                            enabled = !uiState.isLoading
                        )

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxl)))

                        RosokPrimaryButton(
                            text = stringResource(R.string.auth_login_button),
                            isLoading = uiState.isLoading,
                            onClick = {
                                focusManager.clearFocus()
                                phoneError = Validators.validatePhone(noHp)
                                passwordError = Validators.validateLoginPassword(password)
                                if (phoneError == null && passwordError == null) {
                                    viewModel.login(noHp, password, onLoginSuccess)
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
                            text = stringResource(R.string.auth_no_account),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            enabled = !uiState.isLoading,
                            onClick = onNavigateToRegister
                        ) {
                            Text(
                                text = stringResource(R.string.auth_register_link),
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