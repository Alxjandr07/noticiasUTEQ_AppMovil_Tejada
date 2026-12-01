package com.uteq.software.noticiasuteq

import android.content.Intent
import android.content.res.ColorStateList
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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.uteq.software.noticiasuteq.data.SupabaseManager
import com.uteq.software.noticiasuteq.models.Noticia
import com.uteq.software.noticiasuteq.utils.SupabaseErrorHandler
import com.uteq.software.noticiasuteq.utils.prepararPantalla
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class NoticiasActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_noticias)
        prepararPantalla("Noticias UTEQ")

        // Encabezado verde de la lista (ly_header.xml), igual que en el proyecto del profe
        val lista = findViewById<ListView>(R.id.lvNoticias)
        val header = layoutInflater.inflate(R.layout.ly_header, lista, false)
        header.findViewById<TextView>(R.id.txtHeader).text = "Últimas 10 noticias"
        lista.addHeaderView(header, null, false)

        // Tocar cualquier parte de la tarjeta también abre la noticia
        findViewById<ListView>(R.id.lvNoticias).setOnItemClickListener { parent, _, position, _ ->
            val noticia = parent.getItemAtPosition(position) as? Map<*, *>
                ?: return@setOnItemClickListener
            abrirEnlace(noticia["url"] as String)
        }

        cargarNoticias()
    }

    private fun cargarNoticias() {
        val progress = findViewById<ProgressBar>(R.id.progressNoticias)
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            try {
                // Las últimas 10 noticias, de la más nueva a la más vieja.
                // "color" se saca del JSON datos_api para pintar la categoría.
                val noticias = SupabaseManager.client.from("noticias")
                    .select(
                        Columns.raw(
                            "id, titulo, categoria, fecha_publicacion, url, imagen, " +
                                    "color:datos_api->objCategoriaNotc->>gtColorIdentf"
                        )
                    ) {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Noticia>()

                // Cada noticia se vuelve un mapa; sus claves se enlazan con las vistas de item_noticia.xml
                val datos = noticias.map {
                    mapOf(
                        "categoria" to it.categoria.orEmpty(),
                        "color" to it.color.orEmpty(),
                        "titulo" to it.titulo.orEmpty().trim(),
                        "imagen" to it.imagen.orEmpty(),
                        "fecha" to "Publicada el: ${it.fechaPublicacion.orEmpty()}",
                        "url" to it.url.orEmpty()
                    )
                }
                // "categoria" y "color" van a la misma vista: primero se pone el texto y luego su color
                val adapter = SimpleAdapter(
                    this@NoticiasActivity, datos, R.layout.item_noticia,
                    arrayOf("categoria", "color", "titulo", "imagen", "fecha", "url"),
                    intArrayOf(
                        R.id.txtCategoria, R.id.txtCategoria, R.id.txtTitular,
                        R.id.imgPortada, R.id.txtFecha, R.id.txtEnlace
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
                                .transform(CenterCrop(), RoundedCorners(24))
                                .into(view)
                            true
                        }
                        // Color de fondo de la etiqueta de la categoría (por ejemplo "#5A884B")
                        view.id == R.id.txtCategoria && valor.startsWith("#") -> {
                            runCatching {
                                view.backgroundTintList = ColorStateList.valueOf(Color.parseColor(valor))
                            }
                            true
                        }
                        // Enlace subrayado que abre la noticia en el navegador
                        view.id == R.id.txtEnlace -> {
                            val txt = view as TextView
                            txt.text = valor
                            txt.paintFlags = txt.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                            txt.setOnClickListener { abrirEnlace(valor) }
                            true
                        }
                        else -> false
                    }
                }
                findViewById<ListView>(R.id.lvNoticias).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@NoticiasActivity, e)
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
