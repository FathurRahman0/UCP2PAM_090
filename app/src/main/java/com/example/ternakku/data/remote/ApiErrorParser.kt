package com.example.ternakku.data.remote

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Mengubah respons error backend dan exception jaringan
 * menjadi pesan bahasa Indonesia yang siap ditampilkan.
 */
object ApiErrorParser {

    fun fromResponse(
        errorBody: String?,
        httpCode: Int,
        defaultMessage: String
    ): String {
        parseBody(errorBody)?.let { return it }

        return when (httpCode) {
            401 -> "Sesi berakhir atau tidak valid. Silakan login kembali."
            403 -> "Anda tidak memiliki akses."
            404 -> "Data tidak ditemukan."
            in 500..599 -> "Server sedang bermasalah. Coba lagi nanti."
            else -> defaultMessage
        }
    }

    fun fromException(e: Throwable): String {
        return when (e) {
            is SocketTimeoutException ->
                "Koneksi ke server terlalu lama. Coba lagi."
            is ConnectException, is UnknownHostException ->
                "Tidak dapat terhubung ke server. Pastikan backend aktif."
            is IOException ->
                "Terjadi gangguan jaringan. Periksa koneksi Anda."
            else ->
                e.localizedMessage ?: "Terjadi kesalahan tidak terduga."
        }
    }

    private fun parseBody(body: String?): String? {
        if (body.isNullOrBlank()) return null

        return try {
            val element = JsonParser.parseString(body)
            if (!element.isJsonObject) return null

            val obj = element.asJsonObject
            obj.stringOrNull("message")
                ?: obj.stringOrNull("error")
                ?: firstValidationMessage(obj)
        } catch (_: Exception) {
            null
        }
    }

    // Mendukung format express-validator: { "errors": [ { "msg": "..." } ] }
    private fun firstValidationMessage(obj: JsonObject): String? {
        val errors = obj.get("errors") ?: return null
        if (!errors.isJsonArray || errors.asJsonArray.size() == 0) return null

        val first = errors.asJsonArray[0]
        return when {
            first.isJsonPrimitive -> first.asString
            first.isJsonObject ->
                first.asJsonObject.stringOrNull("msg")
                    ?: first.asJsonObject.stringOrNull("message")
            else -> null
        }
    }

    private fun JsonObject.stringOrNull(key: String): String? {
        val element = get(key)
        return if (element != null && element.isJsonPrimitive) element.asString else null
    }
}