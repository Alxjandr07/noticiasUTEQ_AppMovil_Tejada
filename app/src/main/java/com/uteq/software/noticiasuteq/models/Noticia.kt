package com.uteq.software.noticiasuteq.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Noticia(
    val id: Long,
    val titulo: String? = null,
    val categoria: String? = null,
    @SerialName("fecha_publicacion") val fechaPublicacion: String? = null,
    val url: String? = null,
    val imagen: String? = null,
    // Color de la categoría; viene dentro de datos_api (ver la consulta en NoticiasActivity)
    val color: String? = null
)
