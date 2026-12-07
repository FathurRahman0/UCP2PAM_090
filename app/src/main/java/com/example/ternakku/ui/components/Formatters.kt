package com.example.ternakku.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private val localeId: Locale = Locale.forLanguageTag("id-ID")

/** 28500000 -> "Rp 28.500.000" */
fun formatRupiah(value: Int): String {
    return "Rp " + NumberFormat.getInstance(localeId).format(value)
}

/** "2022-05-14" -> "14 Mei 2022". Null atau kosong -> "-". */
fun formatTanggal(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
        val date = parser.parse(raw.trim().take(10)) ?: return raw
        SimpleDateFormat("d MMMM yyyy", localeId).format(date)
    } catch (_: Exception) {
        raw
    }
}

/** "2022-05-14" -> milidetik UTC, untuk DatePicker Material 3. */
fun dateToMillisUtc(raw: String): Long? {
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
            isLenient = false
        }.parse(raw.trim().take(10))?.time
    } catch (_: Exception) {
        null
    }
}

/** Milidetik UTC dari DatePicker -> "2022-05-14". */
fun millisToDateUtc(millis: Long): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(java.util.Date(millis))
}