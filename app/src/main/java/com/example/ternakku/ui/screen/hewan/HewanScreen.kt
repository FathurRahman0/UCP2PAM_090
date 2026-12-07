package com.example.ternakku.ui.screen.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingState
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.TernakIconBoxButton
import com.example.ternakku.ui.components.formatRupiah
import com.example.ternakku.ui.components.formatTanggal
import com.example.ternakku.ui.screen.auth.MessageBanner
import com.example.ternakku.ui.theme.BorderColor
import com.example.ternakku.ui.theme.BrownTint
import com.example.ternakku.ui.theme.GreenTint
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.SecondaryGreen
import com.example.ternakku.ui.theme.SurfaceCream
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.ui.theme.WoodBrown
import com.example.ternakku.viewmodel.HewanFilter
import com.example.ternakku.viewmodel.HewanSort
import com.example.ternakku.viewmodel.HewanStatus
import com.example.ternakku.viewmodel.HewanViewModel

@Composable
fun HewanScreen(
    viewModel: HewanViewModel,
    onAddClick: () -> Unit,
    onDetailClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Teks pencarian dipegang lokal agar kursor tidak melompat saat mengetik.
    var query by rememberSaveable { mutableStateOf(state.searchQuery) }

    // Segarkan data setiap kali halaman dibuka.
    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    val visible = state.visibleList
    val showLoading = state.isLoading && state.hewanList.isEmpty()
    val showError = state.errorMessage != null && state.hewanList.isEmpty() && !state.isLoading

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ListHeader(total = state.total)

            Spacer(modifier = Modifier.height(16.dp))

            SearchField(
                query = query,
                onQueryChange = {
                    query = it
                    viewModel.setSearchQuery(it)
                },
                onClear = {
                    query = ""
                    viewModel.setSearchQuery("")
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            FilterTabs(
                selected = state.filter,
                onSelect = { viewModel.setFilter(it) }
            )

            if (state.hewanList.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                SortRow(
                    count = visible.size,
                    sort = state.sortOption,
                    onSelect = { viewModel.setSort(it) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                when {
                    showLoading -> LoadingState(message = "Memuat data hewan...")

                    showError -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        ErrorState(
                            message = state.errorMessage.orEmpty(),
                            onRetry = { viewModel.loadHewan() }
                        )
                    }

                    state.hewanList.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            title = "Belum ada hewan",
                            message = "Tambahkan hewan ternak pertama Anda untuk mulai mengelola data.",
                            actionLabel = "Tambah Hewan",
                            onAction = onAddClick
                        )
                    }

                    visible.isEmpty() -> Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(
                            title = "Tidak ditemukan",
                            message = "Tidak ada hewan yang cocok dengan pencarian atau filter Anda.",
                            icon = Icons.Rounded.Search,
                            actionLabel = "Reset Pencarian",
                            onAction = {
                                query = ""
                                viewModel.setSearchQuery("")
                                viewModel.setFilter(HewanFilter.SEMUA)
                            }
                        )
                    }

                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        // Ruang bawah agar item terakhir tidak tertutup tombol tambah.
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 4.dp,
                            bottom = 96.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Refresh gagal tetapi data lama masih ada.
                        state.errorMessage?.let { message ->
                            item(key = "error-banner") {
                                MessageBanner(text = message, isError = true)
                            }
                        }

                        items(items = visible, key = { it.id }) { hewan ->
                            HewanCard(
                                hewan = hewan,
                                onDetailClick = { onDetailClick(hewan.id) },
                                onEditClick = { onEditClick(hewan.id) }
                            )
                        }
                    }
                }
            }
        }

        // Tombol tambah (di atas bottom navigation)
        Surface(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 16.dp)
                .size(56.dp),
            shape = CircleShape,
            color = PrimaryGreen,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Tambah hewan",
                    tint = SurfaceCream,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

// =====================================================
// BAGIAN-BAGIAN HALAMAN
// =====================================================

@Composable
private fun ListHeader(total: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(BorderColor.copy(alpha = 0.45f))
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Manajemen Ternak",
            style = MaterialTheme.typography.titleLarge,
            color = TextDark
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = "Kelola dan pantau seluruh data hewan ternak Anda.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(SurfaceCream)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = SecondaryGreen,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$total hewan terdaftar",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        singleLine = true,
        placeholder = {
            Text(
                text = "Cari nama atau jenis hewan...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary.copy(alpha = 0.7f)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Hapus pencarian",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = SurfaceCream,
            unfocusedContainerColor = SurfaceCream,
            focusedBorderColor = PrimaryGreen,
            unfocusedBorderColor = BorderColor,
            cursorColor = PrimaryGreen,
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark
        )
    )
}

@Composable
private fun FilterTabs(
    selected: HewanFilter,
    onSelect: (HewanFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(BorderColor.copy(alpha = 0.5f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HewanFilter.entries.forEach { filter ->
            val isSelected = filter == selected

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) SurfaceCream else Color.Transparent)
                    .clickable { onSelect(filter) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = filter.label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) PrimaryGreen else TextSecondary
                )
            }
        }
    }
}

@Composable
private fun SortRow(
    count: Int,
    sort: HewanSort,
    onSelect: (HewanSort) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$count data",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Box {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Urutkan: ${sort.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(SurfaceCream)
            ) {
                HewanSort.entries.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option.label,
                                color = if (option == sort) PrimaryGreen else TextDark,
                                fontWeight = if (option == sort) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onDetailClick: () -> Unit,
    onEditClick: () -> Unit
) {
    val isAvailable = hewan.status.equals(HewanStatus.TERSEDIA, ignoreCase = true)

    TernakCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onDetailClick
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isAvailable) GreenTint else BrownTint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = if (isAvailable) SecondaryGreen else WoodBrown,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusChip(status = hewan.status)
                    }

                    Text(
                        text = hewan.jenis,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = TextSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hewan.tanggalLahir.isNullOrBlank()) {
                                "Tanggal lahir belum diisi"
                            } else {
                                formatTanggal(hewan.tanggalLahir)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(WarmCream)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Nilai ternak",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Text(
                    text = formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onDetailClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen,
                        contentColor = SurfaceCream
                    )
                ) {
                    Text(
                        text = "Lihat Detail",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                TernakIconBoxButton(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "Edit ${hewan.nama}",
                    onClick = onEditClick
                )
            }
        }
    }
}