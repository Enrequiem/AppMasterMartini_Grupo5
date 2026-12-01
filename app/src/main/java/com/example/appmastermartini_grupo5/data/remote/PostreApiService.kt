package com.example.appmastermartini_grupo5.data.remote

import com.example.appmastermartini_grupo5.data.model.PostreDetalleResponse
import com.example.appmastermartini_grupo5.data.model.PostreResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PostreApiService {

    @GET("filter.php")
    suspend fun obtenerPostres(@Query("c") categoria: String = "Dessert"): PostreResponse

    @GET("lookup.php")
    suspend fun obtenerDetalle(@Query("i") id: String): PostreDetalleResponse
}
