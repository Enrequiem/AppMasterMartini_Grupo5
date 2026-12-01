package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.remote.RetrofitInstance
import com.example.appmastermartini_grupo5.data.remote.TraductorApiService
import com.example.appmastermartini_grupo5.data.remote.TraductorRespaldoApiService

class TraductorRepository(
    private val api: TraductorApiService = RetrofitInstance.traductorApi,
    private val apiRespaldo: TraductorRespaldoApiService = RetrofitInstance.traductorRespaldoApi
) {

    private val largoMaximo = 1500
    private val largoMaximoRespaldo = 450

    suspend fun traducir(texto: String): String {
        if (texto.isBlank()) return texto
        val limpio = texto.replace("\r\n", "\n")
        return dividirEnPartes(limpio, largoMaximo).map { traducirParte(it) }.joinToString("\n")
    }

    suspend fun traducirLista(textos: List<String>): List<String> {
        val resultado = mutableListOf<String>()
        textos.chunked(40).forEach { grupo ->
            val unido = grupo.joinToString("\n")
            val traducidos = traducirConGoogle(unido)?.split("\n")?.map { it.trim() }
            when {
                traducidos != null && traducidos.size == grupo.size -> resultado.addAll(traducidos)
                grupo.size <= 25 -> grupo.forEach { resultado.add(traducirConRespaldo(it) ?: it) }
                else -> resultado.addAll(grupo)
            }
        }
        return resultado
    }

    private suspend fun traducirParte(texto: String): String {
        return traducirConGoogle(texto) ?: traducirConRespaldoLargo(texto) ?: texto
    }

    private suspend fun traducirConGoogle(texto: String): String? {
        return try {
            val respuesta = api.traducir(texto)
            val oraciones = respuesta[0].asJsonArray
            oraciones.joinToString("") { it.asJsonArray[0].asString }
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun traducirConRespaldoLargo(texto: String): String? {
        val partes = dividirEnPartes(texto, largoMaximoRespaldo)
        val traducidas = partes.map { traducirConRespaldo(it) ?: return null }
        return traducidas.joinToString("\n")
    }

    private suspend fun traducirConRespaldo(texto: String): String? {
        if (texto.isBlank()) return texto
        return try {
            val respuesta = apiRespaldo.traducir(texto)
            val traducido = respuesta.responseData?.translatedText
            if (respuesta.responseStatus == 200 && !traducido.isNullOrBlank()) traducido else null
        } catch (e: Exception) {
            null
        }
    }

    private fun dividirEnPartes(texto: String, largo: Int): List<String> {
        if (texto.length <= largo) return listOf(texto)
        val partes = mutableListOf<String>()
        var actual = StringBuilder()
        val trozos = texto.split("\n").flatMap { linea ->
            if (linea.length <= largo) listOf(linea)
            else linea.split(Regex("(?<=[.!?])\\s+"))
        }
        for (trozo in trozos) {
            if (actual.length + trozo.length + 1 > largo && actual.isNotEmpty()) {
                partes.add(actual.toString())
                actual = StringBuilder()
            }
            if (actual.isNotEmpty()) actual.append("\n")
            actual.append(trozo)
        }
        if (actual.isNotEmpty()) partes.add(actual.toString())
        return partes
    }
}
