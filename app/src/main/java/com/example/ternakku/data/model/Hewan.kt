package com.example.ternakku.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Data satu ternak yang dikirim ke dan diterima dari server
@Serializable
data class Hewan(
    // Dibuat oleh database, jadi boleh kosong saat tambah data
    val id: Int? = null,
    val nama: String,
    val jenis: String,
    // Nama di JSON adalah tanggal_lahir, di Kotlin dibuat tanggalLahir
    @SerialName("tanggal_lahir")
    val tanggalLahir: String,
    val harga: Int,
    // Jika tidak diisi, otomatis "tersedia"
    val status: String = "tersedia",
    // Dibuat otomatis oleh database
    val createdAt: String? = null,
    val updatedAt: String? = null
)