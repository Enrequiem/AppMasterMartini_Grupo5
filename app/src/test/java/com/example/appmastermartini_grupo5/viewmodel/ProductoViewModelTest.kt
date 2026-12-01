package com.example.appmastermartini_grupo5.viewmodel

import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.repository.ProductoRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ProductoViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val fakeProductos = listOf(
        Producto(1, "Cobertura Ariba Amarga 72%", "Chocolatería", null, "Caja 5 kg", 54990, 40),
        Producto(2, "Cobertura Ariba con Leche", "Chocolatería", null, "Caja 5 kg", 49990, 35),
        Producto(3, "Margarina de Empaste", "Bollería y Masas", null, "Caja 10 kg", 42990, 50)
    )

    "al crear el ViewModel se cargan los productos del microservicio" {
        val mockRepo = mockk<ProductoRepository>()
        coEvery { mockRepo.obtenerProductos() } returns fakeProductos

        runTest {
            val viewModel = ProductoViewModel(mockRepo)
            viewModel.uiState.value.productos shouldContainExactly fakeProductos
        }
    }

    "las categorías incluyen 'Todas' y no se repiten" {
        val mockRepo = mockk<ProductoRepository>()
        coEvery { mockRepo.obtenerProductos() } returns fakeProductos

        runTest {
            val viewModel = ProductoViewModel(mockRepo)
            viewModel.uiState.value.categorias shouldContainExactly
                    listOf("Todas", "Chocolatería", "Bollería y Masas")
        }
    }

    "al seleccionar una categoría solo se muestran sus productos" {
        val mockRepo = mockk<ProductoRepository>()
        coEvery { mockRepo.obtenerProductos() } returns fakeProductos

        runTest {
            val viewModel = ProductoViewModel(mockRepo)
            viewModel.seleccionarCategoria("Bollería y Masas")
            viewModel.uiState.value.productosFiltrados.map { it.id } shouldContainExactly listOf(3L)
        }
    }

    "si el microservicio está apagado se guarda un mensaje de error" {
        val mockRepo = mockk<ProductoRepository>()
        coEvery { mockRepo.obtenerProductos() } throws java.net.ConnectException("Connection refused")

        runTest {
            val viewModel = ProductoViewModel(mockRepo)
            viewModel.uiState.value.error.shouldNotBeNull()
            viewModel.uiState.value.cargando shouldBe false
        }
    }
})
