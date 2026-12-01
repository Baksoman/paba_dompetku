package com.paba.dompetku

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class TransaksiActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var adapterTransaksi: AdapterTransaksi
    private lateinit var inputCari: EditText
    private lateinit var filterJenis: Spinner
    private lateinit var filterKategori: Spinner
    private lateinit var pilihanUrutan: Spinner

    private val semuaTransaksi = arrayListOf<Transaksi>()
    private val daftarTampil = arrayListOf<Transaksi>()
    private val daftarKategori = arrayListOf<Kategori>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaksi)
        aturPaddingSistem(findViewById(android.R.id.content))
        pasangNavigasiBawah(R.id.nav_transaksi)

        penyimpanan = Penyimpanan(this)
        semuaTransaksi.addAll(penyimpanan.ambilTransaksi())
        daftarKategori.addAll(penyimpanan.ambilKategori())

        inputCari = findViewById(R.id.etCariTransaksi)
        filterJenis = findViewById(R.id.spFilterJenis)
        filterKategori = findViewById(R.id.spFilterKategori)
        pilihanUrutan = findViewById(R.id.spUrutkan)

        isiPilihanSpinner()

        adapterTransaksi = AdapterTransaksi(
            daftarTampil,
            daftarKategori,
            saatUbah = { posisi -> bukaFormUbah(daftarTampil[posisi]) },
            saatHapus = { posisi -> konfirmasiHapus(daftarTampil[posisi]) }
        )

        findViewById<RecyclerView>(R.id.rvSemuaTransaksi).apply {
            layoutManager = LinearLayoutManager(this@TransaksiActivity)
            adapter = adapterTransaksi
        }

        inputCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) = Unit

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) = Unit

            override fun afterTextChanged(s: Editable?) {
                tampilkanHasilFilter()
            }
        })

        pasangListenerSpinner(filterJenis)
        pasangListenerSpinner(filterKategori)
        pasangListenerSpinner(pilihanUrutan)
        tampilkanHasilFilter()
    }

    private fun isiPilihanSpinner() {
        pasangPilihan(
            filterJenis,
            listOf("Semua jenis", "Pemasukan", "Pengeluaran")
        )

        val namaKategori = mutableListOf("Semua kategori")
        namaKategori.addAll(daftarKategori.map { it.nama })
        pasangPilihan(filterKategori, namaKategori)

        pasangPilihan(
            pilihanUrutan,
            listOf(
                "Tanggal terbaru",
                "Tanggal terlama",
                "Nominal terbesar",
                "Nominal terkecil"
            )
        )
    }

    private fun pasangPilihan(spinner: Spinner, pilihan: List<String>) {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            pilihan
        )
        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        spinner.adapter = adapter
    }

    private fun pasangListenerSpinner(spinner: Spinner) {
        spinner.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    tampilkanHasilFilter()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }
    }

    private fun tampilkanHasilFilter() {
        val kataKunci = inputCari.text.toString().trim()
        val jenisDipilih = filterJenis.selectedItemPosition
        val kategoriDipilih = filterKategori.selectedItemPosition

        val hasil = semuaTransaksi.filter { transaksi ->
            val namaKategori = daftarKategori
                .find { it.id == transaksi.kategoriId }
                ?.nama
                .orEmpty()

            val cocokJenis = when (jenisDipilih) {
                1 -> transaksi.jenis == "PEMASUKAN"
                2 -> transaksi.jenis == "PENGELUARAN"
                else -> true
            }

            val cocokKategori = kategoriDipilih == 0 ||
                    transaksi.kategoriId == daftarKategori[kategoriDipilih - 1].id

            val cocokPencarian = kataKunci.isEmpty() ||
                    transaksi.catatan.contains(kataKunci, ignoreCase = true) ||
                    transaksi.jumlah.toString().contains(kataKunci) ||
                    namaKategori.contains(kataKunci, ignoreCase = true)

            cocokJenis && cocokKategori && cocokPencarian
        }

        val hasilUrut = when (pilihanUrutan.selectedItemPosition) {
            1 -> hasil.sortedBy { it.tanggal }
            2 -> hasil.sortedByDescending { it.jumlah }
            3 -> hasil.sortedBy { it.jumlah }
            else -> hasil.sortedByDescending { it.tanggal }
        }

        daftarTampil.clear()
        daftarTampil.addAll(hasilUrut)
        adapterTransaksi.notifyDataSetChanged()
    }

    private fun bukaFormUbah(transaksi: Transaksi) {
        val tujuan = if (transaksi.jenis == "PEMASUKAN") {
            IncomeActivity::class.java
        } else {
            ExpenseActivity::class.java
        }

        val intent = Intent(this, tujuan)
        intent.putExtra("id_transaksi_untuk_diubah", transaksi.id)
        startActivity(intent)
    }

    private fun konfirmasiHapus(transaksi: Transaksi) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Hapus transaksi ini?")
            .setPositiveButton("Hapus") { _, _ ->
                semuaTransaksi.removeAll { it.id == transaksi.id }
                penyimpanan.simpanTransaksi(semuaTransaksi)
                tampilkanHasilFilter()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onResume() {
        super.onResume()

        if (::penyimpanan.isInitialized && ::adapterTransaksi.isInitialized) {
            semuaTransaksi.clear()
            semuaTransaksi.addAll(penyimpanan.ambilTransaksi())
            tampilkanHasilFilter()
        }
    }
}
