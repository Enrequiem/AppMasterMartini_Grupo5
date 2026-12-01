package com.example.appmastermartini_grupo5.data.remote

import com.google.gson.JsonArray
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

interface TraductorApiService {

    @Headers("User-Agent: Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/130 Mobile Safari/537.36")
    @GET("translate_a/single")
    suspend fun traducir(
        @Query("q") texto: String,
        @Query("client") cliente: String = "gtx",
        @Query("sl") idiomaOrigen: String = "en",
        @Query("tl") idiomaDestino: String = "es",
        @Query("dt") tipo: String = "t"
    ): JsonArray
}
