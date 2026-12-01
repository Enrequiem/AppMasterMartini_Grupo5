package com.example.appmastermartini_grupo5.data.remote

import com.example.appmastermartini_grupo5.data.model.TraduccionResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TraductorRespaldoApiService {

    @GET("get")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("langpair") idiomas: String = "en|es"
    ): TraduccionResponse
}
