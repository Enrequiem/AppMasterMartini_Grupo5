package com.example.appmastermartini_grupo5.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    private const val URL_THEMEALDB = "https://www.themealdb.com/api/json/v1/1/"
    private const val URL_MS_PRODUCTOS = "http://10.0.2.2:8081/"
    private const val URL_MS_CLIENTES = "http://10.0.2.2:8082/"
    private const val URL_TRADUCTOR = "https://translate.googleapis.com/"
    private const val URL_TRADUCTOR_RESPALDO = "https://api.mymemory.translated.net/"

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun crearRetrofit(baseUrl: String): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val postreApi: PostreApiService by lazy {
        crearRetrofit(URL_THEMEALDB).create(PostreApiService::class.java)
    }

    val productoApi: ProductoApiService by lazy {
        crearRetrofit(URL_MS_PRODUCTOS).create(ProductoApiService::class.java)
    }

    val clienteApi: ClienteApiService by lazy {
        crearRetrofit(URL_MS_CLIENTES).create(ClienteApiService::class.java)
    }

    val traductorApi: TraductorApiService by lazy {
        crearRetrofit(URL_TRADUCTOR).create(TraductorApiService::class.java)
    }

    val traductorRespaldoApi: TraductorRespaldoApiService by lazy {
        crearRetrofit(URL_TRADUCTOR_RESPALDO).create(TraductorRespaldoApiService::class.java)
    }
}
