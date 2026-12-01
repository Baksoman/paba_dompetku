package com.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var tvTotalPemasukan: TextView
    private lateinit var tvTotalPengeluaran: TextView
    private lateinit var tvSaldo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        penyimpanan = Penyimpanan(this)
        tvTotalPemasukan = findViewById(R.id.tvTotalPemasukan)
        tvTotalPengeluaran = findViewById(R.id.tvTotalPengeluaran)
        tvSaldo = findViewById(R.id.tvDashboardSaldo)

        findViewById<Button>(R.id.btnDashboardKategori).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
        findViewById<Button>(R.id.btnDashboardIncome).setOnClickListener {
            startActivity(Intent(this, IncomeActivity::class.java))
        }
        findViewById<Button>(R.id.btnDashboardExpense).setOnClickListener {
            startActivity(Intent(this, ExpenseActivity::class.java))
        }
        findViewById<Button>(R.id.btnDashboardTransaksi).setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }
        findViewById<Button>(R.id.btnDashboardSaldo).setOnClickListener {
            startActivity(Intent(this, SaldoActivity::class.java))
        }
        findViewById<Button>(R.id.btnDashboardLaporan).setOnClickListener {
            startActivity(Intent(this, LaporanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (::penyimpanan.isInitialized) {
            tampilkanRingkasan()
        }
    }

    private fun tampilkanRingkasan() {
        val transaksi = penyimpanan.ambilTransaksi()
        val totalPemasukan = transaksi
            .filter { it.jenis == "PEMASUKAN" }
            .sumOf { it.jumlah }
        val totalPengeluaran = transaksi
            .filter { it.jenis == "PENGELUARAN" }
            .sumOf { it.jumlah }
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        tvTotalPemasukan.text = formatRupiah.format(totalPemasukan)
        tvTotalPengeluaran.text = formatRupiah.format(totalPengeluaran)
        tvSaldo.text = formatRupiah.format(totalPemasukan - totalPengeluaran)
    }
}
