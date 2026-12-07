package com.example.ternakku.ui.screen.auth

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.theme.ErrorRed
import com.example.ternakku.ui.theme.ErrorTint
import com.example.ternakku.ui.theme.GreenTint
import com.example.ternakku.ui.theme.SecondaryGreen
import androidx.compose.foundation.layout.Arrangement

/** Aturan validasi input autentikasi. Mengembalikan pesan error, atau null jika valid. */
object AuthValidator {

    const val MIN_PASSWORD = 6
    const val MIN_USERNAME = 3

    fun username(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Username wajib diisi"
            v.length < MIN_USERNAME -> "Username minimal $MIN_USERNAME karakter"
            else -> null
        }
    }

    fun email(value: String): String? {
        val v = value.trim()
        return when {
            v.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(v).matches() -> "Format email tidak valid"
            else -> null
        }
    }

    /** Untuk login: cukup tidak kosong. */
    fun loginPassword(value: String): String? =
        if (value.isEmpty()) "Password wajib diisi" else null

    /** Untuk register: minimal 6 karakter. */
    fun newPassword(value: String): String? = when {
        value.isEmpty() -> "Password wajib diisi"
        value.length < MIN_PASSWORD -> "Password minimal $MIN_PASSWORD karakter"
        else -> null
    }

    fun confirmPassword(password: String, confirm: String): String? = when {
        confirm.isEmpty() -> "Konfirmasi password wajib diisi"
        confirm != password -> "Konfirmasi password tidak sama"
        else -> null
    }
}

/** Kotak pesan di dalam kartu: merah untuk error, hijau untuk sukses. */
@Composable
fun MessageBanner(
    text: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    val background = if (isError) ErrorTint else GreenTint
    val color = if (isError) ErrorRed else SecondaryGreen

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = color
        )
    }
}