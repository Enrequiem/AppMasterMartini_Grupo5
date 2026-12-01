package com.example.appmastermartini_grupo5.data.model

data class FormularioUiState(
    val nombreNegocio: String = "",
    val rutEmpresa: String = "",
    val tipoNegocio: String = "",
    val tamanoNegocio: String = "",
    val direccion: String = "",
    val nombreContacto: String = "",
    val correo: String = "",
    val telefono: String = "",
    val intereses: List<String> = emptyList(),
    val aceptaInvitaciones: Boolean = true,
    val password: String = "",
    val confirmarPassword: String = "",
    val esCuentaPro: Boolean = false,
    val errorNombreNegocio: String? = null,
    val errorRut: String? = null,
    val errorTipoNegocio: String? = null,
    val errorTamanoNegocio: String? = null,
    val errorDireccion: String? = null,
    val errorNombreContacto: String? = null,
    val errorCorreo: String? = null,
    val errorTelefono: String? = null,
    val errorIntereses: String? = null,
    val errorPassword: String? = null,
    val errorConfirmarPassword: String? = null,
    val esEdicion: Boolean = false,
    val guardando: Boolean = false,
    val registroExitoso: Boolean = false,
    val sincronizadoConServidor: Boolean = false,
    val mensajeServidor: String? = null
) {
    val tieneErrores: Boolean
        get() = listOf(
            errorNombreNegocio, errorRut, errorTipoNegocio, errorTamanoNegocio, errorDireccion,
            errorNombreContacto, errorCorreo, errorTelefono, errorIntereses, errorPassword,
            errorConfirmarPassword
        ).any { it != null }
}
