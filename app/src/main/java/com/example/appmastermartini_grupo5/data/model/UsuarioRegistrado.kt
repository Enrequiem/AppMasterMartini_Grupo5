package com.example.appmastermartini_grupo5.data.model

data class UsuarioRegistrado(
    val nombreNegocio: String = "",
    val nombreContacto: String = "",
    val rutEmpresa: String = "",
    val correo: String = "",
    val password: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val tipoNegocio: String = "",
    val tamanoNegocio: String = "",
    val intereses: List<String> = emptyList(),
    val aceptaInvitaciones: Boolean = false,
    val esCuentaPro: Boolean = false
) {
    val estaRegistrado: Boolean
        get() = correo.isNotBlank() && password.isNotBlank()
}
