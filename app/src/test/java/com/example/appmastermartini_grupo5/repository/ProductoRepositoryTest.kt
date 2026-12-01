package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.data.remote.ProductoApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class ProductoRepositoryTest : StringSpec({

    val fakeProductos = listOf(
        Producto(1, "Cobertura Ariba Amarga 72%", "Chocolatería", "desc", "Caja 5 kg", 54990, 40),
        Producto(2, "Margarina de Empaste", "Bollería y Masas", "desc", "Caja 10 kg", 42990, 50)
    )

    "obtenerProductos() devuelve lo que responde el microservicio" {
        val mockApi = mockk<ProductoApiService>()
        coEvery { mockApi.obtenerProductos() } returns fakeProductos
        val repo = ProductoRepository(api = mockApi)

        runTest {
            repo.obtenerProductos() shouldContainExactly fakeProductos
        }
        coVerify(exactly = 1) { mockApi.obtenerProductos() }
    }

    "obtenerProducto(id) llama al endpoint con el id correcto" {
        val mockApi = mockk<ProductoApiService>()
        coEvery { mockApi.obtenerProducto(2) } returns fakeProductos[1]
        val repo = ProductoRepository(api = mockApi)

        runTest {
            repo.obtenerProducto(2).nombre shouldBe "Margarina de Empaste"
        }
    }
})
