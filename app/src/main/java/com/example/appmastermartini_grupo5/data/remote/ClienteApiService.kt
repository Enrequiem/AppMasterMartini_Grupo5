package com.example.appmastermartini_grupo5.data.remote

import com.example.appmastermartini_grupo5.data.model.Cliente
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ClienteApiService {

    @GET("api/v1/clientes/correo/{correo}")
    suspend fun buscarPorCorreo(@Path("correo") correo: String): Response<Cliente>

    @POST("api/v1/clientes")
    suspend fun registrar(@Body cliente: Cliente): Cliente

    @PUT("api/v1/clientes/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body cliente: Cliente): Cliente
}
