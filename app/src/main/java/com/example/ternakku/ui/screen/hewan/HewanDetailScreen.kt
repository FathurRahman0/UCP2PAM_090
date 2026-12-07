package com.example.ternakku.ui.screen.hewan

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingState
import com.example.ternakku.ui.components.SecondaryTopBar
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.components.TernakButton
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggal
import com.example.ternakku.ui.screen.auth.MessageBanner
import com.example.ternakku.ui.theme.BorderColor
import com.example.ternakku.ui.theme.BrownTint
import com.example.ternakku.ui.theme.ErrorRed
import com.example.ternakku.ui.theme.ErrorTint
import com.example.ternakku.ui.theme.GreenTint
import com.example.ternakku.ui.theme.SecondaryGreen
import com.example.ternakku.ui.theme.SurfaceCream
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.ui.theme.WoodBrown
import com.example.ternakku.viewmodel.HewanStatus
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun DetailHewanScreen(
    hewanId: Int,
    viewModel: HewanViewModel,
    onBack: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        viewModel.clearActionError()
        viewModel.loadDetail(hewanId)
    }

    // Abaikan data hewan lain yang mungkin tersisa dari layar sebelumnya.
    val hewan = state.selectedHewan?.takeIf { it.id == hewanId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .navigationBarsPadding()
    ) {
        SecondaryTopBar(
            title = "Detail Hewan",
            onBack = { if (!state.isSaving) onBack() }
        )

        when {
            hewan != null -> DetailContent(
                hewan = hewan,
                isSaving = state.isSaving,
                actionError = state.actionError,
                onEdit = { onEditClick(hewan.id) },
                onDelete = { showDeleteDialog = true }
            )

            state.detailError != null -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ErrorState(
                    message = state.detailError.orEmpty(),
                    onRetry = { viewModel.loadDetail(hewanId) }
                )
            }

            else -> LoadingState(message = "Memuat detail hewan...")
        }
    }

    if (showDeleteDialog && hewan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = SurfaceCream,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Hapus ${hewan.nama}?",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
            },
            text = {
                Text(
                    text = "Data yang sudah dihapus tidak dapat dikembalikan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteHewan(hewan.id)
                    }
                ) {
                    Text(text = "Hapus", color = ErrorRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(text = "Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isSaving: Boolean,
    actionError: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isAvailable = hewan.status.equals(HewanStatus.TERSEDIA, ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // ---------- Ringkasan ----------
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(if (isAvailable) GreenTint else BrownTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = null,
                    tint = if (isAvailable) SecondaryGreen else WoodBrown,
                    modifier = Modifier.size(52.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineMedium,
                color = TextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = hewan.jenis,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ---------- Informasi ----------
        TernakCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                InfoLine(label = "Tanggal lahir") {
                    Text(
                        text = formatTanggal(hewan.tanggalLahir),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                }
                Divider()
                InfoLine(label = "Harga") {
                    Text(
                        text = formatRupiah(hewan.harga),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                }
                Divider()
                InfoLine(label = "Status") {
                    StatusChip(status = hewan.status)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        actionError?.let {
            MessageBanner(text = it, isError = true)
            Spacer(modifier = Modifier.height(16.dp))
        }

        TernakButton(
            text = "Edit Data",
            onClick = onEdit,
            enabled = !isSaving
        )

        Spacer(modifier = Modifier.height(12.dp))

        DeleteButton(isLoading = isSaving, onClick = onDelete)

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun InfoLine(
    label: String,
    value: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        value()
    }
}

@Composable
private fun Divider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(BorderColor.copy(alpha = 0.7f))
    )
}

@Composable
private fun DeleteButton(
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(16.dp),
        color = ErrorTint,
        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = ErrorRed,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = ErrorRed,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Hapus Data",
                    style = MaterialTheme.typography.labelLarge,
                    color = ErrorRed
                )
            }
        }
    }
}