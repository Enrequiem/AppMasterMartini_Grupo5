package com.example.appmastermartini_grupo5.data.model

data class Cliente(
    val id: Long? = null,
    val nombreNegocio: String,
    val nombreContacto: String,
    val rutEmpresa: String,
    val correo: String,
    val telefono: String,
    val direccion: String,
    val tipoNegocio: String,
    val tamanoNegocio: String,
    val intereses: String,
    val aceptaInvitaciones: Boolean = false,
    val esCuentaPro: Boolean = false,
    val fechaRegistro: String? = null
) {
    val listaIntereses: List<String>
        get() = intereses.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}
