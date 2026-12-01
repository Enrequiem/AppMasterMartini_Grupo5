package com.example.appmastermartini_grupo5.data.model

data class Curso(
    val id: String,
    val categoria: String,
    val categoriaProducto: String,
    val titulo: String,
    val descripcionCorta: String,
    val introduccion: String,
    val youtubeVideoId: String,
    val puntosClave: List<String>
)
