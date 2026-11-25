package com.paba.dompetku

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.google.gson.Gson

class Penyimpanan(context: Context) {
    private val preferences = context.getSharedPreferences("data_dompetku", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun ambilKategori(): ArrayList<Kategori> {
        val json = preferences.getString("daftar_kategori", null)
            ?: return arrayListOf()

        val tipeDaftar = object : TypeToken<ArrayList<Kategori>>() {}.type
        return gson.fromJson(json, tipeDaftar)
    }

    fun simpanKategori(daftar: ArrayList<Kategori>) {
        val json = gson.toJson(daftar)
        preferences.edit().putString("daftar_kategori", json).apply()
    }

    fun ambilTransaksi(): ArrayList<Transaksi> {
        val json = preferences.getString("daftar_transaksi", null)
            ?: return arrayListOf()

        val tipeDaftar = object : TypeToken<ArrayList<Transaksi>>() {}.type
        return gson.fromJson(json, tipeDaftar) ?: arrayListOf()
    }

    fun simpanTransaksi(daftar: ArrayList<Transaksi>) {
        val json = gson.toJson(daftar)
        preferences.edit().putString("daftar_transaksi", json).apply()
    }
}