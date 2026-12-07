package com.example.ternakku.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.ui.theme.BrownTint
import com.example.ternakku.ui.theme.PrimaryGreen
import com.example.ternakku.ui.theme.SurfaceCream

/** Mengambil maksimal dua huruf awal dari nama. Contoh: "Andi Pratama" -> "AP". */
fun userInitials(name: String?): String {
    val parts = name
        ?.trim()
        ?.split(Regex("\\s+"))
        ?.filter { it.isNotEmpty() }
        .orEmpty()

    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

@Composable
fun UserAvatar(
    name: String?,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    fontSize: TextUnit = 15.sp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(BrownTint)
            .border(BorderStroke(2.dp, SurfaceCream.copy(alpha = 0.6f)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = userInitials(name),
            color = PrimaryGreen,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold
        )
    }
}