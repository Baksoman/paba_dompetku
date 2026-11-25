package com.paba.dompetku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdapterTransaksi(
    private val daftarTransaksi: ArrayList<Transaksi>,
    private val daftarKategori: ArrayList<Kategori>,
    private val saatUbah: (Int) -> Unit,
    private val saatHapus: (Int) -> Unit
) : RecyclerView.Adapter<AdapterTransaksi.TransaksiViewHolder>() {

    class TransaksiViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategoriTransaksi)
        val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlahTransaksi)
        val tvCatatan: TextView = itemView.findViewById(R.id.tvCatatanTransaksi)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggalTransaksi)
        val btnUbah: Button = itemView.findViewById(R.id.btnUbahTransaksi)
        val btnHapus: Button = itemView.findViewById(R.id.btnHapusTransaksi)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TransaksiViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaksi, parent, false)
        return TransaksiViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransaksiViewHolder, position: Int) {
        val transaksi = daftarTransaksi[position]
        val kategori = daftarKategori.find { it.id == transaksi.kategoriId }

        holder.tvKategori.text = kategori?.nama ?: "Kategori tidak ditemukan"
        holder.tvJumlah.text = NumberFormat
            .getCurrencyInstance(Locale("id", "ID"))
            .format(transaksi.jumlah)
        holder.tvCatatan.text = transaksi.catatan.ifBlank { "Tanpa catatan" }
        holder.tvTanggal.text = SimpleDateFormat(
            "dd MMM yyyy",
            Locale("id", "ID")
        ).format(Date(transaksi.tanggal))

        holder.btnUbah.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) {
                saatUbah(posisi)
            }
        }

        holder.btnHapus.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) {
                saatHapus(posisi)
            }
        }
    }

    override fun getItemCount(): Int = daftarTransaksi.size
}