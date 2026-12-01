package com.paba.dompetku

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class SaldoActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var tvSaldo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_saldo)

        penyimpanan = Penyimpanan(this)
        tvSaldo = findViewById(R.id.tvSaldo)
        tampilkanSaldo()
    }

    override fun onResume() {
        super.onResume()
        if (::penyimpanan.isInitialized && ::tvSaldo.isInitialized) {
            tampilkanSaldo()
        }
    }

    private fun tampilkanSaldo() {
        val daftarTransaksi = penyimpanan.ambilTransaksi()
        val totalPemasukan = daftarTransaksi
            .filter { it.jenis == "PEMASUKAN" }
            .sumOf { it.jumlah }
        val totalPengeluaran = daftarTransaksi
            .filter { it.jenis == "PENGELUARAN" }
            .sumOf { it.jumlah }

        val saldo = totalPemasukan - totalPengeluaran
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvSaldo.text = formatRupiah.format(saldo)
    }
}
