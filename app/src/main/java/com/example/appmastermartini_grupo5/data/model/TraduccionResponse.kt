package com.example.appmastermartini_grupo5.data.model

data class TraduccionResponse(
    val responseData: DatosTraduccion?,
    val responseStatus: Int?
)

data class DatosTraduccion(
    val translatedText: String?
)
