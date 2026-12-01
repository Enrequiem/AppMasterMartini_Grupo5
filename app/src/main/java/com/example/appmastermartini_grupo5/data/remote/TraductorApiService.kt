package com.example.appmastermartini_grupo5.data.remote

import com.google.gson.JsonArray
import retrofit2.http.GET
import retrofit2.http.Query

interface TraductorApiService {

    @GET("translate_a/single")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("client") cliente: String = "gtx",
        @Query("sl") idiomaOrigen: String = "en",
        @Query("tl") idiomaDestino: String = "es",
        @Query("dt") tipo: String = "t"
    ): JsonArray
}
