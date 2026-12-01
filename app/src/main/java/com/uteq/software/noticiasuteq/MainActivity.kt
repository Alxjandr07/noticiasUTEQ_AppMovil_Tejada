package com.uteq.software.noticiasuteq

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barras del sistema claras (íconos oscuros) porque el fondo es blanco
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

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
