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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.components.SectionLabel
import com.example.ternakku.ui.components.TernakBrand
import com.example.ternakku.ui.components.TernakButton
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.TernakTextField
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }

    // Pindah ke Home begitu status login menjadi true.
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoginSuccess()
    }

    // Error ditampilkan setelah tombol ditekan, lalu ikut berubah saat pengguna mengetik.
    val emailError = if (submitted) AuthValidator.email(email) else null
    val passwordError = if (submitted) AuthValidator.loginPassword(password) else null

    fun submit() {
        submitted = true
        focusManager.clearFocus()
        if (AuthValidator.email(email) == null && AuthValidator.loginPassword(password) == null) {
            viewModel.login(email.trim(), password)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))

        TernakBrand(logoSize = 48.dp, textSize = 26)

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Kelola Peternakan Lebih Mudah",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        TernakCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(24.dp)) {
                SectionLabel(text = "Akses Akun")

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Selamat Datang Kembali",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextDark
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Masuk untuk memantau dan mengelola hewan ternak Anda.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Pesan sukses dari Register, atau error dari API.
                state.successMessage?.let {
                    MessageBanner(text = it, isError = false)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                state.errorMessage?.let {
                    MessageBanner(text = it, isError = true)
                    Spacer(modifier = Modifier.height(16.dp))
                }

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
                    enabled = !state.isLoading,
                    onDone = { submit() }
                )

                Spacer(modifier = Modifier.height(16.dp))

                TernakButton(
                    text = "Masuk",
                    onClick = { submit() },
                    isLoading = state.isLoading
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Belum punya akun? ",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Daftar sekarang",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        modifier = Modifier.clickable(enabled = !state.isLoading) {
                            onNavigateToRegister()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}