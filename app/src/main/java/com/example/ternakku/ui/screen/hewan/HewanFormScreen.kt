package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.HewanRequest
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingState
import com.example.ternakku.ui.components.SecondaryTopBar
import com.example.ternakku.ui.components.TernakButton
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.TernakTextField
import com.example.ternakku.ui.components.dateToMillisUtc
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggal
import com.example.ternakku.ui.components.millisToDateUtc
import com.example.ternakku.ui.screen.auth.MessageBanner
import com.example.ternakku.ui.theme.BorderColor
import com.example.ternakku.ui.theme.GreenTint
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.SurfaceCream
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.viewmodel.HewanStatus
import com.example.ternakku.viewmodel.HewanViewModel

// ---------- Validasi ----------

private fun validateNama(value: String): String? {
    val v = value.trim()
    return when {
        v.isEmpty() -> "Nama hewan wajib diisi"
        v.length < 2 -> "Nama minimal 2 karakter"
        v.length > 50 -> "Nama maksimal 50 karakter"
        else -> null
    }
}

private fun validateJenis(value: String): String? {
    val v = value.trim()
    return when {
        v.isEmpty() -> "Jenis hewan wajib diisi"
        v.length < 2 -> "Jenis minimal 2 karakter"
        v.length > 50 -> "Jenis maksimal 50 karakter"
        else -> null
    }
}

private fun validateHarga(value: String): String? {
    if (value.isBlank()) return "Harga wajib diisi"
    val number = value.toLongOrNull() ?: return "Harga harus berupa angka"
    return if (number <= 0) "Harga harus lebih dari 0" else null
}

// ---------- Layar ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    viewModel: HewanViewModel,
    hewanId: Int?,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val focusManager = LocalFocusManager.current

    val isEdit = hewanId != null
    val existing = if (hewanId != null) {
        state.selectedHewan?.takeIf { it.id == hewanId }
    } else {
        null
    }

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var tanggal by rememberSaveable { mutableStateOf<String?>(null) }
    var harga by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf(HewanStatus.TERSEDIA) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    // Mode tambah langsung siap. Mode edit menunggu data terisi sekali.
    var initialized by rememberSaveable { mutableStateOf(!isEdit) }

    LaunchedEffect(hewanId) {
        viewModel.clearActionError()
        if (hewanId != null) viewModel.loadDetail(hewanId)
    }

    // Isi form satu kali dari data hewan. Perubahan pengguna tidak ditimpa
    // saat data dari server tiba belakangan.
    LaunchedEffect(existing?.id) {
        if (existing != null && !initialized) {
            nama = existing.nama
            jenis = existing.jenis
            tanggal = existing.tanggalLahir?.takeIf { it.isNotBlank() }?.take(10)
            harga = existing.harga.toString()
            status = if (existing.status.equals(HewanStatus.TERJUAL, ignoreCase = true)) {
                HewanStatus.TERJUAL
            } else {
                HewanStatus.TERSEDIA
            }
            initialized = true
        }
    }

    val namaError = if (submitted) validateNama(nama) else null
    val jenisError = if (submitted) validateJenis(jenis) else null
    val hargaError = if (submitted) validateHarga(harga) else null

    fun touched() {
        if (state.actionError != null) viewModel.clearActionError()
    }

    fun submit() {
        submitted = true
        focusManager.clearFocus()

        val valid = validateNama(nama) == null &&
                validateJenis(jenis) == null &&
                validateHarga(harga) == null

        if (!valid) return

        val request = HewanRequest(
            nama = nama.trim(),
            jenis = jenis.trim(),
            tanggalLahir = tanggal,
            harga = harga.toInt(),
            status = status
        )

        if (hewanId != null) {
            viewModel.updateHewan(hewanId, request)
        } else {
            viewModel.createHewan(request)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
            .imePadding()
    ) {
        SecondaryTopBar(
            title = if (isEdit) "Edit Hewan" else "Tambah Hewan",
            onBack = { if (!state.isSaving) onBack() }
        )

        if (isEdit && !initialized) {
            if (state.detailError != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorState(
                        message = state.detailError.orEmpty(),
                        onRetry = { hewanId?.let { viewModel.loadDetail(it) } }
                    )
                }
            } else {
                LoadingState(message = "Memuat data hewan...")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                TernakCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        state.actionError?.let {
                            MessageBanner(text = it, isError = true)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        TernakTextField(
                            value = nama,
                            onValueChange = {
                                nama = it
                                touched()
                            },
                            label = "Nama Hewan",
                            placeholder = "Contoh: Bima",
                            leadingIcon = Icons.Rounded.Pets,
                            errorMessage = namaError,
                            enabled = !state.isSaving
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TernakTextField(
                            value = jenis,
                            onValueChange = {
                                jenis = it
                                touched()
                            },
                            label = "Jenis Hewan",
                            placeholder = "Contoh: Sapi Limousin",
                            leadingIcon = Icons.Rounded.Category,
                            errorMessage = jenisError,
                            enabled = !state.isSaving
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        DateField(
                            label = "Tanggal Lahir",
                            value = tanggal,
                            enabled = !state.isSaving,
                            onClick = { showDatePicker = true },
                            onClear = {
                                tanggal = null
                                touched()
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        TernakTextField(
                            value = harga,
                            onValueChange = { input ->
                                harga = input.filter { it.isDigit() }.take(9)
                                touched()
                            },
                            label = "Harga (Rp)",
                            placeholder = "Contoh: 28500000",
                            leadingIcon = Icons.Rounded.Payments,
                            keyboardType = KeyboardType.Number,
                            errorMessage = hargaError,
                            enabled = !state.isSaving
                        )

                        if (harga.isNotEmpty() && hargaError == null) {
                            Text(
                                text = formatRupiah(harga.toInt()),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Status",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusSelector(
                            selected = status,
                            enabled = !state.isSaving,
                            onSelect = {
                                status = it
                                touched()
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        TernakButton(
                            text = if (isEdit) "Simpan Perubahan" else "Simpan",
                            onClick = { submit() },
                            isLoading = state.isSaving
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tanggal?.let { dateToMillisUtc(it) },
            // Tanggal lahir tidak boleh di masa depan.
            selectableDates = remember {
                object : SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return utcTimeMillis <= System.currentTimeMillis() + 86_400_000L
                    }
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            colors = DatePickerDefaults.colors(containerColor = SurfaceCream),
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { tanggal = millisToDateUtc(it) }
                        showDatePicker = false
                        touched()
                    }
                ) {
                    Text(text = "Pilih", color = PrimaryGreen, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            }
        ) {
            DatePicker(
                state = pickerState,
                colors = DatePickerDefaults.colors(containerColor = SurfaceCream)
            )
        }
    }
}

// ---------- Komponen privat ----------

@Composable
private fun DateField(
    label: String,
    value: String?,
    enabled: Boolean,
    onClick: () -> Unit,
    onClear: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            color = WarmCream,
            border = BorderStroke(1.dp, BorderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = if (value != null) 4.dp else 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (value != null) formatTanggal(value) else "Pilih tanggal (opsional)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (value != null) TextDark else TextSecondary.copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f)
                )
                if (value != null) {
                    IconButton(onClick = onClear, enabled = enabled) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hapus tanggal",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusSelector(
    selected: String,
    enabled: Boolean,
    onSelect: (String) -> Unit
) {
    val options = listOf(
        HewanStatus.TERSEDIA to "Tersedia",
        HewanStatus.TERJUAL to "Terjual"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .background(
                        color = if (isSelected) GreenTint else WarmCream,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .then(
                        Modifier.clickable(enabled = enabled) { onSelect(value) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Garis tepi digambar lewat Surface transparan agar bentuknya sama.
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(14.dp),
                    color = androidx.compose.ui.graphics.Color.Transparent,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) PrimaryGreen else BorderColor
                    )
                ) {}
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) PrimaryGreen else TextSecondary
                )
            }
        }
    }
}