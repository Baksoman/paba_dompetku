package com.paba.dompetku

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdapterKategori(
    private val daftarKategori: ArrayList<Kategori>,
    private val saatUbah: (Int) -> Unit,
    private val saatHapus: (Int) -> Unit
) : RecyclerView.Adapter<AdapterKategori.KategoriViewHolder>() {

    class KategoriViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvNamaKategori: TextView =
            itemView.findViewById(R.id.tvNamaKategori)
        val btnUbahKategori: Button =
            itemView.findViewById(R.id.btnUbahKategori)
        val btnHapusKategori: Button =
            itemView.findViewById(R.id.btnHapusKategori)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): KategoriViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kategori, parent, false)
        return KategoriViewHolder(view)
    }

    override fun onBindViewHolder(holder: KategoriViewHolder, position: Int) {
        val kategori = daftarKategori[position]
        holder.tvNamaKategori.text = kategori.nama

        holder.btnUbahKategori.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) {
                saatUbah(posisi)
            }
        }

        holder.btnHapusKategori.setOnClickListener {
            val posisi = holder.bindingAdapterPosition
            if (posisi != RecyclerView.NO_POSITION) {
                saatHapus(posisi)
            }
        }
    }

    override fun getItemCount(): Int = daftarKategori.size
}