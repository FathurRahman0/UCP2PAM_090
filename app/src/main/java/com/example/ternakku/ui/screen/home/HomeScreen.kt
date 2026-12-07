package com.example.ternakku.ui.screen.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingState
import com.example.ternakku.ui.components.SectionLabel
import com.example.ternakku.ui.components.StatusChip
import com.example.ternakku.ui.components.TernakBrand
import com.example.ternakku.ui.components.TernakCard
import com.example.ternakku.ui.components.UserAvatar
import com.example.ternakku.ui.theme.BorderColor
import com.example.ternakku.ui.theme.BrownTint
import com.example.ternakku.ui.theme.DarkGreen
import com.example.ternakku.ui.theme.EarthBrown
import com.example.ternakku.ui.theme.GrassHighlight
import com.example.ternakku.ui.theme.GreenTint
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.SecondaryGreen
import com.example.ternakku.ui.theme.SurfaceCream
import com.example.ternakku.ui.theme.TextDark
import com.example.ternakku.ui.theme.TextSecondary
import com.example.ternakku.ui.theme.WarmCream
import com.example.ternakku.ui.theme.WoodBrown
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanStatus
import com.example.ternakku.viewmodel.HewanViewModel
import java.util.Calendar

private fun greetingForNow(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 4..10 -> "Selamat pagi"
        in 11..14 -> "Selamat siang"
        in 15..17 -> "Selamat sore"
        else -> "Selamat malam"
    }
}

private fun availabilityNote(total: Int, percent: Int): String = when {
    total == 0 -> "Belum ada data hewan ternak."
    percent >= 70 -> "Kondisi ketersediaan peternakan Anda cukup baik."
    percent >= 40 -> "Sebagian ternak Anda sudah terjual."
    else -> "Stok ternak tersedia tinggal sedikit."
}

@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel,
    onNavigateToHewan: () -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val authState by authViewModel.uiState.collectAsState()
    val state by hewanViewModel.uiState.collectAsState()

    val username = authState.user?.username
    val greeting = remember { greetingForNow() }

    val showLoading = state.isLoading && state.hewanList.isEmpty()
    val showError = state.errorMessage != null && state.hewanList.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
            .verticalScroll(rememberScrollState())
    ) {
        // ---------- Header ----------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(PrimaryGreen)
        ) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TernakBrand(
                        logoSize = 48.dp,
                        textSize = 20,
                        textColor = SurfaceCream,
                        accentColor = BrownTint
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onNavigateToProfile)
                    ) {
                        UserAvatar(name = username, size = 42.dp)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = greeting,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SurfaceCream.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Halo, ${username ?: "Peternak"}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SurfaceCream
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Selamat datang di TernakKU",
                    style = MaterialTheme.typography.bodySmall,
                    color = SurfaceCream.copy(alpha = 0.8f)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // ---------- Konten ----------
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(24.dp))

            SectionLabel(text = "Ringkasan Hari Ini")
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kondisi Peternakan",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextDark
                )
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            when {
                showLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp)
                    ) {
                        LoadingState(message = "Memuat data peternakan...")
                    }
                }

                showError -> {
                    ErrorState(
                        message = state.errorMessage.orEmpty(),
                        onRetry = { hewanViewModel.loadHewan() }
                    )
                }

                else -> {
                    StatsSection(
                        total = state.total,
                        tersedia = state.tersedia,
                        terjual = state.terjual
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AvailabilityCard(
                        total = state.total,
                        tersedia = state.tersedia,
                        percent = state.availabilityPercent
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    SectionLabel(text = "Terbaru")
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Hewan Terbaru",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextDark
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateToHewan)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Lihat Semua",
                                style = MaterialTheme.typography.labelLarge,
                                color = PrimaryGreen
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (state.latest.isEmpty()) {
                        TernakCard(modifier = Modifier.fillMaxWidth()) {
                            EmptyState(
                                title = "Belum ada hewan",
                                message = "Tambahkan hewan pertama Anda melalui menu Hewan.",
                                actionLabel = "Buka Menu Hewan",
                                onAction = onNavigateToHewan
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            state.latest.forEach { hewan ->
                                LatestHewanItem(hewan = hewan)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// =====================================================
// KOMPONEN PRIVAT DASHBOARD
// =====================================================

@Composable
private fun StatsSection(
    total: Int,
    tersedia: Int,
    terjual: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kartu besar: total hewan
        TernakCard(
            modifier = Modifier
                .weight(1.1f)
                .height(148.dp),
            containerColor = DarkGreen
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceCream.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = SurfaceCream,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = total.toString(),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceCream
                    )
                    Text(
                        text = "Total Hewan",
                        style = MaterialTheme.typography.bodySmall,
                        color = SurfaceCream.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Dua kartu kecil: tersedia dan terjual
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SmallStatCard(
                value = tersedia,
                label = "Tersedia",
                icon = Icons.Rounded.CheckCircle,
                accent = GrassHighlight,
                tint = GreenTint,
                iconColor = SecondaryGreen,
                modifier = Modifier.height(68.dp)
            )
            SmallStatCard(
                value = terjual,
                label = "Terjual",
                icon = Icons.Rounded.Sell,
                accent = EarthBrown,
                tint = BrownTint,
                iconColor = WoodBrown,
                modifier = Modifier.height(68.dp)
            )
        }
    }
}

@Composable
private fun SmallStatCard(
    value: Int,
    label: String,
    icon: ImageVector,
    accent: Color,
    tint: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    TernakCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 0.dp)
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp)
            ) {
                Text(
                    text = value.toString(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(30.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun AvailabilityCard(
    total: Int,
    tersedia: Int,
    percent: Int
) {
    val progress by animateFloatAsState(
        targetValue = percent / 100f,
        label = "availabilityProgress"
    )

    TernakCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Ketersediaan Ternak",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                    Text(
                        text = "$tersedia dari $total hewan",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "$percent%",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = SecondaryGreen
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(BorderColor.copy(alpha = 0.6f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(GrassHighlight)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = availabilityNote(total, percent),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun LatestHewanItem(hewan: Hewan) {
    val isAvailable = hewan.status.equals(HewanStatus.TERSEDIA, ignoreCase = true)

    TernakCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isAvailable) GreenTint else BrownTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Pets,
                    contentDescription = null,
                    tint = if (isAvailable) SecondaryGreen else WoodBrown,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark,
                    maxLines = 1
                )
                Text(
                    text = hewan.jenis,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            StatusChip(status = hewan.status)
        }
    }
}