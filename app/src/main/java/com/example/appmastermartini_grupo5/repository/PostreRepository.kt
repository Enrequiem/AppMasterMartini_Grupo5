package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.data.model.PostreDetalle
import com.example.appmastermartini_grupo5.data.remote.PostreApiService
import com.example.appmastermartini_grupo5.data.remote.RetrofitInstance

class PostreRepository(
    private val api: PostreApiService = RetrofitInstance.postreApi,
    private val traductor: TraductorRepository = TraductorRepository()
) {

    private val paises = mapOf(
        "Algerian" to "Argelia",
        "American" to "Estados Unidos",
        "Argentina" to "Argentina",
        "Australian" to "Australia",
        "British" to "Reino Unido",
        "Canadian" to "Canadá",
        "Chinese" to "China",
        "Croatian" to "Croacia",
        "Dutch" to "Países Bajos",
        "Egyptian" to "Egipto",
        "Filipino" to "Filipinas",
        "France" to "Francia",
        "French" to "Francia",
        "Greek" to "Grecia",
        "Indian" to "India",
        "Irish" to "Irlanda",
        "Italian" to "Italia",
        "Jamaican" to "Jamaica",
        "Japanese" to "Japón",
        "Kenyan" to "Kenia",
        "Malaysian" to "Malasia",
        "Mexican" to "México",
        "Moroccan" to "Marruecos",
        "Netherlands" to "Países Bajos",
        "Norway" to "Noruega",
        "Polish" to "Polonia",
        "Portuguese" to "Portugal",
        "Russian" to "Rusia",
        "Saudi Arabian" to "Arabia Saudita",
        "Slovakia" to "Eslovaquia",
        "Spanish" to "España",
        "Thai" to "Tailandia",
        "Tunisian" to "Túnez",
        "Turkish" to "Turquía",
        "Ukrainian" to "Ucrania",
        "United States" to "Estados Unidos",
        "Uruguayan" to "Uruguay",
        "Venezuela" to "Venezuela",
        "Vietnamese" to "Vietnam",
        "Unknown" to "Desconocido"
    )

    fun mayusculaInicial(texto: String): String {
        return texto.trim().replaceFirstChar { it.uppercase() }
    }

    fun limpiarInstrucciones(texto: String): String {
        return texto.replace("\r\n", "\n")
            .replace("▢", "")
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")
    }

    fun traducirPais(pais: String?): String? {
        if (pais.isNullOrBlank()) return pais
        return paises[pais] ?: pais
    }

    suspend fun obtenerPostres(): List<Postre> {
        val postres = api.obtenerPostres().meals ?: emptyList()
        if (postres.isEmpty()) return postres
        val nombres = traductor.traducirLista(postres.map { it.nombre })
        return postres.mapIndexed { indice, postre ->
            postre.copy(
                nombre = mayusculaInicial(nombres.getOrElse(indice) { postre.nombre }),
                origen = traducirPais(postre.origen)
            )
        }
    }

    suspend fun obtenerDetalle(id: String): PostreDetalle? {
        val mapa = api.obtenerDetalle(id).meals?.firstOrNull() ?: return null
        val detalle = convertirDetalle(mapa)
        return detalle.copy(
            nombre = mayusculaInicial(traductor.traducir(detalle.nombre)),
            instrucciones = traductor.traducir(detalle.instrucciones),
            ingredientes = traductor.traducirLista(detalle.ingredientes)
        )
    }

    fun convertirDetalle(mapa: Map<String, String?>): PostreDetalle {
        val ingredientes = mutableListOf<String>()
        for (i in 1..20) {
            val ingrediente = mapa["strIngredient$i"]?.trim().orEmpty()
            val medida = mapa["strMeasure$i"]?.trim().orEmpty()
            if (ingrediente.isNotEmpty()) {
                ingredientes.add(if (medida.isNotEmpty()) "$medida $ingrediente" else ingrediente)
            }
        }
        return PostreDetalle(
            id = mapa["idMeal"].orEmpty(),
            nombre = mapa["strMeal"].orEmpty(),
            imagenUrl = mapa["strMealThumb"].orEmpty(),
            categoria = if (mapa["strCategory"] == "Dessert" || mapa["strCategory"] == null) "Postre" else mapa["strCategory"].orEmpty(),
            origen = traducirPais(mapa["strArea"]) ?: "Desconocido",
            instrucciones = limpiarInstrucciones(mapa["strInstructions"].orEmpty()),
            ingredientes = ingredientes
        )
    }
}
