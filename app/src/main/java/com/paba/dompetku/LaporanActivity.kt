package com.paba.dompetku

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class LaporanActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var tvBulanDipilih: TextView
    private lateinit var tvTotalPemasukan: TextView
    private lateinit var tvTotalPengeluaran: TextView
    private var bulanDipilih = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_laporan)
        aturPaddingSistem(findViewById(android.R.id.content))
        pasangNavigasiBawah(R.id.nav_laporan)

        penyimpanan = Penyimpanan(this)
        tvBulanDipilih = findViewById(R.id.tvBulanDipilih)
        tvTotalPemasukan = findViewById(R.id.tvLaporanPemasukan)
        tvTotalPengeluaran = findViewById(R.id.tvLaporanPengeluaran)

        findViewById<Button>(R.id.btnPilihBulan).setOnClickListener {
            pilihBulan()
        }

        tampilkanLaporan()
    }

    private fun pilihBulan() {
        DatePickerDialog(
            this,
            { _, tahun, bulan, _ ->
                bulanDipilih = Calendar.getInstance().apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                    set(Calendar.YEAR, tahun)
                    set(Calendar.MONTH, bulan)
                }
                tampilkanLaporan()
            },
            bulanDipilih.get(Calendar.YEAR),
            bulanDipilih.get(Calendar.MONTH),
            bulanDipilih.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun tampilkanLaporan() {
        val awalBulan = (bulanDipilih.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val awalBulanBerikutnya = (awalBulan.clone() as Calendar).apply {
            add(Calendar.MONTH, 1)
        }

        val transaksiBulanIni = penyimpanan.ambilTransaksi().filter {
            it.tanggal >= awalBulan.timeInMillis &&
                it.tanggal < awalBulanBerikutnya.timeInMillis
        }
        val totalPemasukan = transaksiBulanIni
            .filter { it.jenis == "PEMASUKAN" }
            .sumOf { it.jumlah }
        val totalPengeluaran = transaksiBulanIni
            .filter { it.jenis == "PENGELUARAN" }
            .sumOf { it.jumlah }
        val formatBulan = SimpleDateFormat("MMMM yyyy", Locale("id", "ID"))
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        tvBulanDipilih.text = formatBulan.format(bulanDipilih.time)
        tvTotalPemasukan.text = formatRupiah.format(totalPemasukan)
        tvTotalPengeluaran.text = formatRupiah.format(totalPengeluaran)
    }
}
