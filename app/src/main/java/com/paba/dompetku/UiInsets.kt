package com.paba.dompetku

import android.app.Activity
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun Activity.aturPaddingSistem(view: View) {
    val paddingKiri = view.paddingLeft
    val paddingAtas = view.paddingTop
    val paddingKanan = view.paddingRight
    val paddingBawah = view.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(view) { target, insets ->
        val ruangAman = insets.getInsets(
            WindowInsetsCompat.Type.systemBars() or
                WindowInsetsCompat.Type.displayCutout()
        )
        target.setPadding(
            paddingKiri + ruangAman.left,
            paddingAtas + ruangAman.top,
            paddingKanan + ruangAman.right,
            paddingBawah + ruangAman.bottom
        )
        insets
    }

    ViewCompat.requestApplyInsets(view)
}
