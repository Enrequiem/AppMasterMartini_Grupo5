package com.example.appmastermartini_grupo5.util

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ValidacionesTest : StringSpec({

    "un correo con formato correcto no tiene error" {
        Validaciones.validarCorreo("chef@pasteleria.cl").shouldBeNull()
    }

    "un correo sin arroba o sin dominio devuelve error" {
        Validaciones.validarCorreo("chefpasteleria.cl").shouldNotBeNull()
        Validaciones.validarCorreo("chef@pasteleria").shouldNotBeNull()
    }

    "la contraseña debe tener al menos 6 caracteres" {
        Validaciones.validarPassword("12345").shouldNotBeNull()
        Validaciones.validarPassword("123456").shouldBeNull()
    }

    "la confirmación debe ser igual a la contraseña" {
        Validaciones.validarConfirmacion("secreto1", "").shouldNotBeNull()
        Validaciones.validarConfirmacion("secreto1", "secreto2") shouldBe "Las contraseñas no coinciden"
        Validaciones.validarConfirmacion("secreto1", "secreto1").shouldBeNull()
    }

    "el nombre del negocio no puede tener menos de 3 letras" {
        Validaciones.validarNombreNegocio("  ab ").shouldNotBeNull()
        Validaciones.validarNombreNegocio("Pastelería Dulce").shouldBeNull()
    }

    "el nombre de contacto solo acepta letras y espacios" {
        Validaciones.validarNombreContacto("Ana").shouldBeNull()
        Validaciones.validarNombreContacto("Ana María Pérez").shouldBeNull()
        Validaciones.validarNombreContacto("Ana123").shouldNotBeNull()
        Validaciones.validarNombreContacto("A").shouldNotBeNull()
    }

    "limpiarTelefono deja solo números y el signo +" {
        Validaciones.limpiarTelefono("+56 9 1234-5678") shouldBe "+56912345678"
    }

    "un teléfono con menos de 8 dígitos es inválido" {
        Validaciones.validarTelefono("12345").shouldNotBeNull()
        Validaciones.validarTelefono("+56912345678").shouldBeNull()
    }

    "la dirección necesita al menos 5 caracteres" {
        Validaciones.validarDireccion("Av").shouldNotBeNull()
        Validaciones.validarDireccion("Av. Matta 123, Santiago").shouldBeNull()
    }

    "se debe elegir al menos un interés" {
        Validaciones.validarIntereses(emptyList()).shouldNotBeNull()
        Validaciones.validarIntereses(listOf("Heladería")).shouldBeNull()
    }

    "formatearRut quita los puntos y agrega el guion" {
        Validaciones.formatearRut("76.123.456-0") shouldBe "76123456-0"
        Validaciones.formatearRut("10000013k") shouldBe "10000013-K"
    }

    "el dígito verificador se calcula con el módulo 11" {
        Validaciones.calcularDigitoVerificador("76123456") shouldBe '0'
        Validaciones.calcularDigitoVerificador("12345678") shouldBe '5'
        Validaciones.calcularDigitoVerificador("10000013") shouldBe 'K'
    }

    "un RUT con dígito verificador correcto es válido" {
        Validaciones.validarRut("76123456-0").shouldBeNull()
        Validaciones.validarRut("11.111.111-1").shouldBeNull()
        Validaciones.validarRut("10000013-K").shouldBeNull()
    }

    "un RUT con dígito incorrecto o muy corto es inválido" {
        Validaciones.validarRut("76123456-9") shouldBe "El dígito verificador del RUT no es correcto"
        Validaciones.validarRut("123-4").shouldNotBeNull()
        Validaciones.validarRut("").shouldNotBeNull()
    }

    "las porciones deben ser un número entre 1 y 100" {
        Validaciones.validarPorciones("").shouldNotBeNull()
        Validaciones.validarPorciones("0").shouldNotBeNull()
        Validaciones.validarPorciones("abc").shouldNotBeNull()
        Validaciones.validarPorciones("101").shouldNotBeNull()
        Validaciones.validarPorciones("8").shouldBeNull()
    }

    "los ingredientes y la preparación necesitan al menos 10 caracteres" {
        Validaciones.validarTextoLargo("Harina", "Los ingredientes") shouldBe
                "Los ingredientes debe tener al menos 10 caracteres"
        Validaciones.validarTextoLargo("Harina, huevos y azúcar", "Los ingredientes").shouldBeNull()
    }
})
