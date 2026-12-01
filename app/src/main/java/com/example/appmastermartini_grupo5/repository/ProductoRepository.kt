package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.data.remote.ProductoApiService
import com.example.appmastermartini_grupo5.data.remote.RetrofitInstance

class ProductoRepository(
    private val api: ProductoApiService = RetrofitInstance.productoApi
) {

    suspend fun obtenerProductos(): List<Producto> {
        return api.obtenerProductos()
    }

    suspend fun obtenerProducto(id: Long): Producto {
        return api.obtenerProducto(id)
    }
}
