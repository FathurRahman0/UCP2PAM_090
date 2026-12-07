package com.example.ternakku.ui.screen.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.SecondaryTopBar
import com.example.ternakku.ui.components.SectionLabel
import com.example.ternakku.ui.components.TernakBrand
import com.example.ternakku.ui.components.TernakButton
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.TernakTextField
import com.example.ternakku.ui.theme.GrassHighlight
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    // Bersihkan sisa pesan dari layar lain saat halaman dibuka.
    LaunchedEffect(Unit) {
        viewModel.clearMessages()
    }

    // Jika keluar tanpa mendaftar (kembali), buang pesan error.
    // Pesan sukses sengaja dibiarkan agar tampil di halaman Login.
    DisposableEffect(Unit) {
        onDispose {
            if (viewModel.uiState.value.successMessage == null) {
                viewModel.clearMessages()
            }
        }
    }

    // Registrasi berhasil -> kembali ke Login.
    LaunchedEffect(state.registerSuccess) {
        if (state.registerSuccess) {
            viewModel.consumeRegisterSuccess()
            onNavigateToLogin()
        }
    }

    val usernameError = if (submitted) AuthValidator.username(username) else null
    val emailError = if (submitted) AuthValidator.email(email) else null
    val passwordError = if (submitted) AuthValidator.newPassword(password) else null
    val confirmError = if (submitted) AuthValidator.confirmPassword(password, confirmPassword) else null

    fun submit() {
        submitted = true
        focusManager.clearFocus()

        val valid = AuthValidator.username(username) == null &&
                AuthValidator.email(email) == null &&
                AuthValidator.newPassword(password) == null &&
                AuthValidator.confirmPassword(password, confirmPassword) == null

        if (valid) {
            viewModel.register(username.trim(), email.trim(), password)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        SecondaryTopBar(
            title = "",
            onBack = { if (!state.isLoading) onNavigateToLogin() }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TernakBrand(logoSize = 48.dp, textSize = 26)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kelola Peternakan Lebih Mudah",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(24.dp))

            TernakCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(24.dp)) {
                    SectionLabel(text = "Bergabung")

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Buat Akun Baru",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Mulai kelola data peternakan dengan lebih rapi.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    state.errorMessage?.let {
                        MessageBanner(text = it, isError = true)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    TernakTextField(
                        value = username,
                        onValueChange = {
                            username = it
                            viewModel.clearMessages()
                        },
                        label = "Username",
                        placeholder = "Nama pengguna",
                        leadingIcon = Icons.Rounded.Person,
                        errorMessage = usernameError,
                        enabled = !state.isLoading
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TernakTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            viewModel.clearMessages()
                        },
                        label = "Email",
                        placeholder = "nama@email.com",
                        leadingIcon = Icons.Rounded.Email,
                        keyboardType = KeyboardType.Email,
                        errorMessage = emailError,
                        enabled = !state.isLoading
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TernakTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            viewModel.clearMessages()
                        },
                        label = "Password",
                        placeholder = "Masukkan password",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        errorMessage = passwordError,
                        enabled = !state.isLoading
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    TernakTextField(
                        value = confirmPassword,
                        onValueChange = {
                            confirmPassword = it
                            viewModel.clearMessages()
                        },
                        label = "Konfirmasi Password",
                        placeholder = "Ulangi password",
                        leadingIcon = Icons.Rounded.Lock,
                        isPassword = true,
                        errorMessage = confirmError,
                        enabled = !state.isLoading,
                        onDone = { submit() }
                    )

                    if (passwordError == null && confirmError == null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = GrassHighlight,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Gunakan minimal ${AuthValidator.MIN_PASSWORD} karakter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    TernakButton(
                        text = "Daftar",
                        onClick = { submit() },
                        isLoading = state.isLoading
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Sudah punya akun? ",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            text = "Masuk",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            modifier = Modifier.clickable(enabled = !state.isLoading) {
                                onNavigateToLogin()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}