package com.uteq.software.noticiasuteq.utils

import android.graphics.Color
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.uteq.software.noticiasuteq.R

/**
 * Prepara la barra verde de arriba (ly_barra.xml) y el pie verde de abajo.
 * Se llama después de setContentView en cada pantalla.
 */
fun AppCompatActivity.prepararPantalla(titulo: String, mostrarVolver: Boolean = true) {
    // Barras del sistema con íconos blancos, porque la barra y el pie son verdes
    enableEdgeToEdge(
        statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
    )

    findViewById<TextView>(R.id.txtBarraTitulo).text = titulo

    // El botón de volver cierra la pantalla y regresa a la anterior
    val btnVolver = findViewById<ImageButton>(R.id.btnVolver)
    if (mostrarVolver) {
        btnVolver.setOnClickListener { finish() }
    } else {
        btnVolver.visibility = View.INVISIBLE
    }

    // La barra verde se extiende detrás de la hora y el pie detrás de la barra de gestos
    val barra = findViewById<View>(R.id.barra)
    val pie = findViewById<View>(R.id.txtPie)
    val barraArriba = barra.paddingTop
    val pieAbajo = pie.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        barra.updatePadding(top = barraArriba + systemBars.top)
        pie.updatePadding(bottom = pieAbajo + systemBars.bottom)
        insets
    }
}
