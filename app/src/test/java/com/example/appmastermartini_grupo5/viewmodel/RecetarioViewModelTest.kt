package com.example.appmastermartini_grupo5.viewmodel

import android.app.Application
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import com.example.appmastermartini_grupo5.repository.RecetaPersonalRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class RecetarioViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    fun crearViewModel(repo: RecetaPersonalRepository): RecetarioViewModel {
        val application = mockk<Application>(relaxed = true)
        return RecetarioViewModel(application, repo)
    }

    fun crearRepoFalso(): RecetaPersonalRepository {
        val repo = mockk<RecetaPersonalRepository>()
        every { repo.obtenerTodas() } returns flowOf(emptyList())
        coEvery { repo.insertar(any()) } just runs
        coEvery { repo.actualizar(any()) } just runs
        return repo
    }

    "si el formulario está vacío no se guarda nada y se muestran los errores" {
        val repo = crearRepoFalso()

        runTest {
            val viewModel = crearViewModel(repo)
            viewModel.guardarReceta()

            viewModel.formState.value.errorNombre.shouldNotBeNull()
            viewModel.formState.value.errorPorciones.shouldNotBeNull()
            viewModel.formState.value.guardadoExitoso shouldBe false
        }
        coVerify(exactly = 0) { repo.insertar(any()) }
    }

    "con datos válidos se inserta una receta nueva en Room" {
        val repo = crearRepoFalso()

        runTest {
            val viewModel = crearViewModel(repo)
            viewModel.onNombreChange("Brownie de la casa")
            viewModel.onCategoriaChange("Chocolatería")
            viewModel.onIngredientesChange("Chocolate, mantequilla, huevos")
            viewModel.onPreparacionChange("Mezclar y hornear 25 minutos a 180 grados")
            viewModel.onPorcionesChange("8")
            viewModel.guardarReceta()

            viewModel.formState.value.guardadoExitoso shouldBe true
        }
        coVerify(exactly = 1) {
            repo.insertar(
                RecetaPersonal(
                    id = 0,
                    nombre = "Brownie de la casa",
                    categoria = "Chocolatería",
                    ingredientes = "Chocolate, mantequilla, huevos",
                    preparacion = "Mezclar y hornear 25 minutos a 180 grados",
                    porciones = 8,
                    favorita = false
                )
            )
        }
    }

    "al editar una receta existente se usa @Update y no @Insert" {
        val existente = RecetaPersonal(5, "Berlines", "Bollería y Masas", "Harina, levadura, azúcar", "Amasar, fermentar y freír", 12)
        val repo = crearRepoFalso()
        coEvery { repo.obtenerPorId(5) } returns existente

        runTest {
            val viewModel = crearViewModel(repo)
            viewModel.cargarReceta(5)
            viewModel.onPorcionesChange("20")
            viewModel.guardarReceta()
        }
        coVerify(exactly = 1) { repo.actualizar(existente.copy(porciones = 20)) }
        coVerify(exactly = 0) { repo.insertar(any()) }
    }

    "en porciones solo se aceptan números" {
        val repo = crearRepoFalso()

        runTest {
            val viewModel = crearViewModel(repo)
            viewModel.onPorcionesChange("1a2b")
            viewModel.formState.value.porciones shouldBe "12"
        }
    }
})
