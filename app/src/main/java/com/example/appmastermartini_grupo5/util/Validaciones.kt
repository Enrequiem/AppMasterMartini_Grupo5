package com.example.appmastermartini_grupo5.util

object Validaciones {

    private val regexCorreo = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[a-zA-Z]{2,}$")

    fun validarNombreNegocio(valor: String): String? {
        return if (valor.trim().length < 3) {
            "El nombre del negocio debe tener al menos 3 caracteres"
        } else null
    }

    fun validarNombreContacto(valor: String): String? {
        val limpio = valor.trim()
        return when {
            limpio.length < 3 -> "Ingresa el nombre de la persona de contacto"
            !limpio.all { it.isLetter() || it == ' ' } -> "El nombre solo puede tener letras"
            else -> null
        }
    }

    fun validarCorreo(valor: String): String? {
        return if (!regexCorreo.matches(valor.trim())) {
            "Ingresa un correo válido (ej: chef@pasteleria.cl)"
        } else null
    }

    fun validarPassword(valor: String): String? {
        return if (valor.length < 6) {
            "La contraseña debe tener al menos 6 caracteres"
        } else null
    }

    fun validarConfirmacion(password: String, confirmacion: String): String? {
        return when {
            confirmacion.isEmpty() -> "Repite la contraseña"
            password != confirmacion -> "Las contraseñas no coinciden"
            else -> null
        }
    }

    fun limpiarTelefono(valor: String): String {
        return valor.filter { it.isDigit() || it == '+' }
    }

    fun validarTelefono(valor: String): String? {
        return if (limpiarTelefono(valor).length < 8) {
            "Ingresa un teléfono válido de al menos 8 dígitos"
        } else null
    }

    fun validarDireccion(valor: String): String? {
        return if (valor.trim().length < 5) {
            "Ingresa la dirección del negocio (calle, número y comuna)"
        } else null
    }

    fun validarSeleccion(valor: String, campo: String): String? {
        return if (valor.isBlank()) "Selecciona $campo" else null
    }

    fun validarIntereses(intereses: List<String>): String? {
        return if (intereses.isEmpty()) "Elige al menos un tema de interés" else null
    }

    fun limpiarRut(valor: String): String {
        return valor.uppercase().filter { it.isDigit() || it == 'K' }
    }

    fun formatearRut(valor: String): String {
        val limpio = limpiarRut(valor).take(9)
        if (limpio.length < 2) return limpio
        return limpio.dropLast(1) + "-" + limpio.last()
    }

    fun calcularDigitoVerificador(cuerpo: String): Char {
        var suma = 0
        var multiplicador = 2
        for (digito in cuerpo.reversed()) {
            suma += digito.digitToInt() * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }
        return when (val resultado = 11 - (suma % 11)) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.digitToChar()
        }
    }

    fun validarRut(valor: String): String? {
        val limpio = limpiarRut(valor)
        if (limpio.length !in 8..9) {
            return "Ingresa un RUT válido (ej: 76123456-0)"
        }
        val cuerpo = limpio.dropLast(1)
        if (!cuerpo.all { it.isDigit() }) {
            return "Ingresa un RUT válido (ej: 76123456-0)"
        }
        return if (calcularDigitoVerificador(cuerpo) == limpio.last()) {
            null
        } else {
            "El dígito verificador del RUT no es correcto"
        }
    }

    fun validarNombreReceta(valor: String): String? {
        return if (valor.trim().length < 3) {
            "El nombre debe tener al menos 3 caracteres"
        } else null
    }

    fun validarTextoLargo(valor: String, campo: String): String? {
        return if (valor.trim().length < 10) {
            "$campo debe tener al menos 10 caracteres"
        } else null
    }

    fun validarPorciones(valor: String): String? {
        val numero = valor.trim().toIntOrNull()
        return if (numero == null || numero !in 1..100) {
            "Ingresa un número de porciones entre 1 y 100"
        } else null
    }
}
