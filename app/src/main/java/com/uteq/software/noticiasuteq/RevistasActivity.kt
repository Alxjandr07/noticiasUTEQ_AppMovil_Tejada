package com.uteq.software.noticiasuteq

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ListView
import android.widget.ProgressBar
import android.widget.SimpleAdapter
import android.widget.TextView
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.uteq.software.noticiasuteq.data.SupabaseManager
import com.uteq.software.noticiasuteq.models.Revista
import com.uteq.software.noticiasuteq.utils.SupabaseErrorHandler
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class RevistasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barras del sistema claras (íconos oscuros) porque el fondo es blanco
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_revistas)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Tocar cualquier parte de la tarjeta también abre la revista
        findViewById<ListView>(R.id.lvRevistas).setOnItemClickListener { parent, _, position, _ ->
            val revista = parent.getItemAtPosition(position) as? Map<*, *>
                ?: return@setOnItemClickListener
            abrirEnlace(revista["url"] as String)
        }

        cargarRevistas()
    }

    private fun cargarRevistas() {
        val progress = findViewById<ProgressBar>(R.id.progressRevistas)
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            try {
                // Las últimas 10 ediciones: primero por año y luego por mes, de la más nueva a la más vieja
                val revistas = SupabaseManager.client.from("revistas")
                    .select {
                        order("anio", Order.DESCENDING)
                        order("mes", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Revista>()

                // Cada revista se vuelve un mapa; sus claves se enlazan con las vistas de item_revista.xml
                val datos = revistas.map {
                    mapOf(
                        "portada" to it.imagen.orEmpty(),
                        "titulo" to it.titulo.orEmpty(),
                        "fecha" to "Año: ${it.anio ?: "-"} Mes ${it.mes ?: "-"}",
                        "url" to it.url.orEmpty()
                    )
                }
                val adapter = SimpleAdapter(
                    this@RevistasActivity, datos, R.layout.item_revista,
                    arrayOf("portada", "titulo", "fecha", "url"),
                    intArrayOf(
                        R.id.imgPortadaRevista, R.id.txtTituloRevista,
                        R.id.txtFechaRevista, R.id.txtEnlaceRevista
                    )
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    val valor = data as? String ?: ""
                    when {
                        // SimpleAdapter no sabe descargar imágenes de internet: la portada la carga Glide
                        view is ImageView -> {
                            val gris = ColorDrawable(Color.LTGRAY)
                            Glide.with(view)
                                .load(valor.ifEmpty { null })
                                .placeholder(gris)
                                .error(gris)
                                .into(view)
                            true
                        }
                        // Enlace subrayado que abre la revista en el navegador
                        view.id == R.id.txtEnlaceRevista -> {
                            val txt = view as TextView
                            txt.text = valor
                            txt.paintFlags = txt.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                            txt.setOnClickListener { abrirEnlace(valor) }
                            true
                        }
                        else -> false
                    }
                }
                findViewById<ListView>(R.id.lvRevistas).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@RevistasActivity, e)
            } finally {
                progress.visibility = View.GONE
            }
        }
    }

    // Abre el enlace en el navegador del celular
    private fun abrirEnlace(url: String) {
        if (url.isBlank()) return
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
