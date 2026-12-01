package com.example.appmastermartini_grupo5.data.model

data class Producto(
    val id: Long,
    val nombre: String,
    val categoria: String,
    val descripcion: String?,
    val formato: String?,
    val precio: Int,
    val stock: Int
)
