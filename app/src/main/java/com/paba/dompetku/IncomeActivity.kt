package com.paba.dompetku

import android.os.Bundle
import android.text.InputType
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.UUID

class IncomeActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var adapterTransaksi: AdapterTransaksi

    private val daftarKategori = arrayListOf<Kategori>()
    private val semuaTransaksi = arrayListOf<Transaksi>()
    private val daftarPemasukan = arrayListOf<Transaksi>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_income)
        aturPaddingSistem(findViewById(android.R.id.content))
        findViewById<Button>(R.id.btnKembali).setOnClickListener { finish() }

        penyimpanan = Penyimpanan(this)
        daftarKategori.addAll(penyimpanan.ambilKategori())
        semuaTransaksi.addAll(penyimpanan.ambilTransaksi())
        daftarPemasukan.addAll(
            semuaTransaksi.filter { it.jenis == "PEMASUKAN" }
        )

        adapterTransaksi = AdapterTransaksi(
            daftarPemasukan,
            daftarKategori,
            saatUbah = { posisi ->
                tampilkanFormPemasukan(daftarPemasukan[posisi])
            },
            saatHapus = { posisi ->
                konfirmasiHapus(posisi)
            }
        )

        findViewById<RecyclerView>(R.id.rvPemasukan).apply {
            layoutManager = LinearLayoutManager(this@IncomeActivity)
            adapter = adapterTransaksi
        }

        findViewById<android.widget.Button>(R.id.btnTambahPemasukan)
            .setOnClickListener {
                tampilkanFormPemasukan()
            }

        val idUntukDiubah = intent.getStringExtra("id_transaksi_untuk_diubah")
        if (idUntukDiubah != null) {
            val transaksi = daftarPemasukan.find { it.id == idUntukDiubah }
            if (transaksi != null) {
                tampilkanFormPemasukan(transaksi)
            }
        }
    }

    private fun tampilkanFormPemasukan(transaksi: Transaksi? = null) {
        if (daftarKategori.isEmpty()) {
            Toast.makeText(
                this,
                "Buat kategori terlebih dahulu",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val pilihanKategori = Spinner(this)
        val adapterKategori = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            daftarKategori.map { it.nama }
        )
        adapterKategori.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )
        pilihanKategori.adapter = adapterKategori

        val inputJumlah = EditText(this).apply {
            hint = "Nominal pemasukan"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(transaksi?.jumlah?.toString().orEmpty())
        }

        val inputCatatan = EditText(this).apply {
            hint = "Catatan (opsional)"
            setText(transaksi?.catatan.orEmpty())
        }

        val form = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 8, 48, 0)
            addView(pilihanKategori)
            addView(inputJumlah)
            addView(inputCatatan)
        }

        if (transaksi != null) {
            val posisiKategori = daftarKategori.indexOfFirst {
                it.id == transaksi.kategoriId
            }
            if (posisiKategori >= 0) {
                pilihanKategori.setSelection(posisiKategori)
            }
        }

        val judul = if (transaksi == null) {
            "Tambah Pemasukan"
        } else {
            "Ubah Pemasukan"
        }

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setView(form)
            .setPositiveButton("Simpan") { _, _ ->
                val jumlah = inputJumlah.text.toString().toLongOrNull()

                if (jumlah == null || jumlah <= 0) {
                    Toast.makeText(
                        this,
                        "Nominal harus lebih dari 0",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val kategori = daftarKategori[pilihanKategori.selectedItemPosition]
                val transaksiBaru = Transaksi(
                    id = transaksi?.id ?: UUID.randomUUID().toString(),
                    jenis = "PEMASUKAN",
                    kategoriId = kategori.id,
                    jumlah = jumlah,
                    tanggal = transaksi?.tanggal ?: System.currentTimeMillis(),
                    catatan = inputCatatan.text.toString().trim()
                )

                if (transaksi == null) {
                    semuaTransaksi.add(transaksiBaru)
                    daftarPemasukan.add(transaksiBaru)
                } else {
                    val posisiSemua = semuaTransaksi.indexOfFirst {
                        it.id == transaksi.id
                    }
                    if (posisiSemua >= 0) {
                        semuaTransaksi[posisiSemua] = transaksiBaru
                    }

                    val posisiPemasukan = daftarPemasukan.indexOfFirst {
                        it.id == transaksi.id
                    }
                    if (posisiPemasukan >= 0) {
                        daftarPemasukan[posisiPemasukan] = transaksiBaru
                    }
                }

                simpanDanPerbarui()
                if (intent.hasExtra("id_transaksi_untuk_diubah")) {
                    finish()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiHapus(posisi: Int) {
        val transaksi = daftarPemasukan[posisi]

        AlertDialog.Builder(this)
            .setTitle("Hapus Pemasukan")
            .setMessage("Hapus pemasukan ini?")
            .setPositiveButton("Hapus") { _, _ ->
                semuaTransaksi.removeAll { it.id == transaksi.id }
                daftarPemasukan.removeAt(posisi)
                simpanDanPerbarui()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun simpanDanPerbarui() {
        penyimpanan.simpanTransaksi(semuaTransaksi)
        adapterTransaksi.notifyDataSetChanged()
    }
}
