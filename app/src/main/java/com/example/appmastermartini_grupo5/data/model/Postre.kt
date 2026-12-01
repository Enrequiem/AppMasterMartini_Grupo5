package com.example.appmastermartini_grupo5.data.model

import com.google.gson.annotations.SerializedName

data class PostreResponse(
    val meals: List<Postre>?
)

data class Postre(
    @SerializedName("idMeal") val id: String,
    @SerializedName("strMeal") val nombre: String,
    @SerializedName("strMealThumb") val imagenUrl: String,
    @SerializedName("strArea") val origen: String? = null
)

data class PostreDetalleResponse(
    val meals: List<Map<String, String?>>?
)

data class PostreDetalle(
    val id: String,
    val nombre: String,
    val imagenUrl: String,
    val categoria: String,
    val origen: String,
    val instrucciones: String,
    val ingredientes: List<String>
)
