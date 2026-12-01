package com.example.appmastermartini_grupo5.viewmodel

import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.repository.PostreRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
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
class PostreViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val fakePostres = listOf(
        Postre(id = "1", nombre = "Chocolate Brownie", imagenUrl = "url1", origen = "American"),
        Postre(id = "2", nombre = "Lemon Tart", imagenUrl = "url2", origen = "French")
    )

    "postres debe contener los datos esperados después de cargarPostres()" {
        val mockRepo = mockk<PostreRepository>()
        coEvery { mockRepo.obtenerPostres() } returns fakePostres

        runTest {
            val viewModel = PostreViewModel(mockRepo)
            viewModel.uiState.value.postres shouldContainExactly fakePostres
            viewModel.uiState.value.cargando shouldBe false
            viewModel.uiState.value.error.shouldBeNull()
        }
    }

    "si la API falla se muestra un mensaje de error y no se cae la app" {
        val mockRepo = mockk<PostreRepository>()
        coEvery { mockRepo.obtenerPostres() } throws RuntimeException("Sin internet")

        runTest {
            val viewModel = PostreViewModel(mockRepo)
            viewModel.uiState.value.error.shouldNotBeNull()
            viewModel.uiState.value.postres shouldBe emptyList()
        }
    }

    "el buscador filtra los postres por nombre sin importar mayúsculas" {
        val mockRepo = mockk<PostreRepository>()
        coEvery { mockRepo.obtenerPostres() } returns fakePostres

        runTest {
            val viewModel = PostreViewModel(mockRepo)
            viewModel.onBusquedaChange("brownie")
            viewModel.uiState.value.postresFiltrados.map { it.id } shouldContainExactly listOf("1")
        }
    }
})
