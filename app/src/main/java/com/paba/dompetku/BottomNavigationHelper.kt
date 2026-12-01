package com.paba.dompetku

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView

fun AppCompatActivity.pasangNavigasiBawah(idAktif: Int) {
    val navigasi = findViewById<BottomNavigationView>(R.id.bottomNavigation)
    navigasi.selectedItemId = idAktif

    navigasi.setOnItemSelectedListener { item ->
        if (item.itemId != idAktif) {
            val tujuan: Class<out AppCompatActivity>? = when (item.itemId) {
                R.id.nav_dashboard -> DashboardActivity::class.java
                R.id.nav_transaksi -> TransaksiActivity::class.java
                R.id.nav_laporan -> LaporanActivity::class.java
                else -> null
            }

            if (tujuan != null) {
                startActivity(Intent(this, tujuan))
                finish()
            }
        }
        true
    }
}
