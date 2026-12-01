package com.uteq.software.noticiasuteq

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.uteq.software.noticiasuteq.utils.prepararPantalla

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        // En el inicio no hay a dónde volver, por eso se oculta el botón
        prepararPantalla("Comunicación UTEQ", mostrarVolver = false)

        // Cada botón abre su pantalla
        findViewById<MaterialButton>(R.id.btnNoticias).setOnClickListener {
            startActivity(Intent(this, NoticiasActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnVideos).setOnClickListener {
            startActivity(Intent(this, VideosActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnRevistas).setOnClickListener {
            startActivity(Intent(this, RevistasActivity::class.java))
        }
    }
}
