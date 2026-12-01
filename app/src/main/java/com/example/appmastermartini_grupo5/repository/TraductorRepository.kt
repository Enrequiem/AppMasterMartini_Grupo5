package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.remote.RetrofitInstance
import com.example.appmastermartini_grupo5.data.remote.TraductorApiService

class TraductorRepository(
    private val api: TraductorApiService = RetrofitInstance.traductorApi
) {

    private val largoMaximo = 1500

    suspend fun traducir(texto: String): String {
        if (texto.isBlank()) return texto
        val limpio = texto.replace("\r\n", "\n")
        if (limpio.length <= largoMaximo) {
            return traducirParte(limpio)
        }
        val partes = mutableListOf<String>()
        var actual = StringBuilder()
        for (linea in limpio.split("\n")) {
            if (actual.length + linea.length + 1 > largoMaximo && actual.isNotEmpty()) {
                partes.add(actual.toString())
                actual = StringBuilder()
            }
            if (actual.isNotEmpty()) actual.append("\n")
            actual.append(linea)
        }
        if (actual.isNotEmpty()) partes.add(actual.toString())
        return partes.map { traducirParte(it) }.joinToString("\n")
    }

    suspend fun traducirLista(textos: List<String>): List<String> {
        val resultado = mutableListOf<String>()
        textos.chunked(40).forEach { grupo ->
            val traducidos = traducirParte(grupo.joinToString("\n")).split("\n").map { it.trim() }
            if (traducidos.size == grupo.size) {
                resultado.addAll(traducidos)
            } else {
                resultado.addAll(grupo)
            }
        }
        return resultado
    }

    private suspend fun traducirParte(texto: String): String {
        return try {
            val respuesta = api.traducir(texto)
            val oraciones = respuesta[0].asJsonArray
            oraciones.joinToString("") { it.asJsonArray[0].asString }
        } catch (e: Exception) {
            texto
        }
    }
}
