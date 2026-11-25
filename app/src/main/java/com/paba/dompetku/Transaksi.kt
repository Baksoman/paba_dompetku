package com.paba.dompetku

data class Transaksi(
    val id: String,
    val jenis: String,
    val kategoriId: String,
    val jumlah: Long,
    val tanggal: Long,
    val catatan: String
)
