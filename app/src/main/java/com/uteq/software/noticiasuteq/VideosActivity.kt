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
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.uteq.software.noticiasuteq.data.SupabaseManager
import com.uteq.software.noticiasuteq.models.Video
import com.uteq.software.noticiasuteq.utils.SupabaseErrorHandler
import com.uteq.software.noticiasuteq.utils.prepararPantalla
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class VideosActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_videos)
        prepararPantalla("UTEQ Noticias")
        // Logo de YouTube al lado del título, como en el diseño de referencia
        findViewById<TextView>(R.id.txtBarraTitulo)
            .setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_youtube, 0, 0, 0)

        // Encabezado verde de la lista (ly_header.xml), igual que en el proyecto del profe
        val lista = findViewById<ListView>(R.id.lvVideos)
        val header = layoutInflater.inflate(R.layout.ly_header, lista, false)
        header.findViewById<TextView>(R.id.txtHeader).text = "Resúmenes semanales en YouTube"
        lista.addHeaderView(header, null, false)

        // Tocar cualquier parte de la tarjeta también abre el video
        findViewById<ListView>(R.id.lvVideos).setOnItemClickListener { parent, _, position, _ ->
            val video = parent.getItemAtPosition(position) as? Map<*, *>
                ?: return@setOnItemClickListener
            abrirEnlace(video["url"] as String)
        }

        cargarVideos()
    }

    private fun cargarVideos() {
        val progress = findViewById<ProgressBar>(R.id.progressVideos)
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            try {
                // Los últimos 10 videos, del más nuevo al más viejo
                val videos = SupabaseManager.client.from("videos_youtube")
                    .select {
                        order("fecha_publicacion", Order.DESCENDING)
                        limit(10)
                    }
                    .decodeList<Video>()

                // La portada guarda la URL del video para poder abrirlo al tocarla;
                // por eso "imagen" y "url" van juntos en una sola clave
                val datos = videos.map {
                    mapOf(
                        "titulo" to it.titulo.orEmpty().trim(),
                        "portada" to (it.imagen.orEmpty() to it.url.orEmpty()),
                        "fecha" to "Publicado el: ${it.fechaPublicacion.orEmpty()}",
                        "url" to it.url.orEmpty()
                    )
                }
                val adapter = SimpleAdapter(
                    this@VideosActivity, datos, R.layout.item_video,
                    arrayOf("titulo", "portada", "fecha", "url"),
                    intArrayOf(
                        R.id.txtTituloVideo, R.id.imgPortadaVideo,
                        R.id.txtFechaVideo, R.id.txtEnlaceVideo
                    )
                )
                adapter.viewBinder = SimpleAdapter.ViewBinder { view, data, _ ->
                    when {
                        // Glide carga la portada; al tocarla se abre el video
                        view is ImageView -> {
                            val (imagen, url) = data as Pair<*, *>
                            val gris = ColorDrawable(Color.LTGRAY)
                            Glide.with(view)
                                .load((imagen as String).ifEmpty { null })
                                .placeholder(gris)
                                .error(gris)
                                .transform(CenterCrop(), RoundedCorners(24))
                                .into(view)
                            view.setOnClickListener { abrirEnlace(url as String) }
                            true
                        }
                        // Enlace subrayado que abre el video en YouTube o el navegador
                        view.id == R.id.txtEnlaceVideo -> {
                            val txt = view as TextView
                            val url = data as String
                            txt.text = url
                            txt.paintFlags = txt.paintFlags or Paint.UNDERLINE_TEXT_FLAG
                            txt.setOnClickListener { abrirEnlace(url) }
                            true
                        }
                        else -> false
                    }
                }
                findViewById<ListView>(R.id.lvVideos).adapter = adapter
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                SupabaseErrorHandler.show(this@VideosActivity, e)
            } finally {
                progress.visibility = View.GONE
            }
        }
    }

    // Abre el video en la app de YouTube si está instalada, o si no en el navegador
    private fun abrirEnlace(url: String) {
        if (url.isBlank()) return
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    }
}
