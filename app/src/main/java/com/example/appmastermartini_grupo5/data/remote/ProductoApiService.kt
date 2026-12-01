package com.example.appmastermartini_grupo5.data.remote

import com.example.appmastermartini_grupo5.data.model.Producto
import retrofit2.http.GET
import retrofit2.http.Path

interface ProductoApiService {

    @GET("api/v1/productos")
    suspend fun obtenerProductos(): List<Producto>

    @GET("api/v1/productos/{id}")
    suspend fun obtenerProducto(@Path("id") id: Long): Producto
}
