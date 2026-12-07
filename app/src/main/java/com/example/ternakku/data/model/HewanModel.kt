package com.example.ternakku.data.model

import com.google.gson.annotations.SerializedName

// Data hewan dari backend
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,

    val harga: Int,
    val status: String
)

// Data untuk menambahkan hewan
data class HewanRequest(
    val nama: String,
    val jenis: String,

    @SerializedName("tanggal_lahir")
    val tanggalLahir: String? = null,

    val harga: Int,
    val status: String = "tersedia"
)

// Respons daftar hewan
data class HewanListResponse(
    val message: String,
    val data: List<Hewan>
)

// Respons satu data hewan
data class HewanResponse(
    val message: String,
    val data: Hewan
)
