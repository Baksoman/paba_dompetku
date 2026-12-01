
package com.paba.dompetku

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.UUID
import android.content.Intent

class MainActivity : AppCompatActivity() {

    private lateinit var penyimpanan: Penyimpanan
    private lateinit var adapterKategori: AdapterKategori
    private val daftarKategori = arrayListOf<Kategori>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        penyimpanan = Penyimpanan(this)
        daftarKategori.addAll(penyimpanan.ambilKategori())

        val rvKategori = findViewById<RecyclerView>(R.id.rvKategori)
        rvKategori.layoutManager = LinearLayoutManager(this)

        adapterKategori = AdapterKategori(
            daftarKategori,
            saatUbah = { posisi ->
                tampilkanDialogKategori(daftarKategori[posisi])
            },
            saatHapus = { posisi ->
                konfirmasiHapusKategori(posisi)
            }
        )
        rvKategori.adapter = adapterKategori

        findViewById<Button>(R.id.btnTambahKategori).setOnClickListener {
            tampilkanDialogKategori()
        }

        findViewById<Button>(R.id.btnBukaIncome).setOnClickListener {
            startActivity(Intent(this, IncomeActivity::class.java))
        }

        findViewById<Button>(R.id.btnBukaExpense).setOnClickListener {
            startActivity(Intent(this, ExpenseActivity::class.java))
        }

        findViewById<Button>(R.id.btnBukaTransaksi).setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }

        findViewById<Button>(R.id.btnBukaSaldo).setOnClickListener {
            startActivity(Intent(this, SaldoActivity::class.java))
        }
    }

    private fun tampilkanDialogKategori(kategori: Kategori? = null) {
        val inputNama = EditText(this).apply {
            hint = "Nama kategori"
            setText(kategori?.nama.orEmpty())
        }

        val judul = if (kategori == null) "Tambah Kategori" else "Ubah Kategori"

        AlertDialog.Builder(this)
            .setTitle(judul)
            .setView(inputNama)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = inputNama.text.toString().trim()

                if (nama.isEmpty()) {
                    Toast.makeText(this, "Nama kategori harus diisi", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (kategori == null) {
                    daftarKategori.add(
                        Kategori(
                            id = UUID.randomUUID().toString(),
                            nama = nama
                        )
                    )
                } else {
                    val posisi = daftarKategori.indexOfFirst { it.id == kategori.id }
                    if (posisi != -1) {
                        daftarKategori[posisi] = kategori.copy(nama = nama)
                    }
                }

                simpanDanPerbaruiDaftar()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun konfirmasiHapusKategori(posisi: Int) {
        val kategori = daftarKategori[posisi]

        AlertDialog.Builder(this)
            .setTitle("Hapus Kategori")
            .setMessage("Hapus kategori ${kategori.nama}?")
            .setPositiveButton("Hapus") { _, _ ->
                daftarKategori.removeAt(posisi)
                simpanDanPerbaruiDaftar()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun simpanDanPerbaruiDaftar() {
        penyimpanan.simpanKategori(daftarKategori)
        adapterKategori.notifyDataSetChanged()
    }
}
