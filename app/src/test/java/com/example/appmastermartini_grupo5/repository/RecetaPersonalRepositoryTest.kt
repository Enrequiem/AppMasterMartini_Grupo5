package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.local.RecetaPersonalDao
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class RecetaPersonalRepositoryTest : StringSpec({

    val receta = RecetaPersonal(
        id = 1,
        nombre = "Brownie",
        categoria = "Chocolatería",
        ingredientes = "Chocolate, mantequilla, huevos",
        preparacion = "Mezclar todo y hornear 25 minutos",
        porciones = 8,
        favorita = false
    )

    "obtenerTodas() devuelve las recetas que entrega el DAO" {
        val mockDao = mockk<RecetaPersonalDao>()
        every { mockDao.obtenerTodas() } returns flowOf(listOf(receta))
        val repo = RecetaPersonalRepository(mockDao)

        runTest {
            repo.obtenerTodas().first() shouldContainExactly listOf(receta)
        }
    }

    "insertar() llama a @Insert del DAO" {
        val mockDao = mockk<RecetaPersonalDao>()
        coEvery { mockDao.insertar(any()) } just runs
        val repo = RecetaPersonalRepository(mockDao)

        runTest { repo.insertar(receta) }

        coVerify(exactly = 1) { mockDao.insertar(receta) }
    }

    "alternarFavorita() hace un @Update con favorita invertida" {
        val mockDao = mockk<RecetaPersonalDao>()
        coEvery { mockDao.actualizar(any()) } just runs
        val repo = RecetaPersonalRepository(mockDao)

        runTest { repo.alternarFavorita(receta) }

        coVerify { mockDao.actualizar(receta.copy(favorita = true)) }
    }

    "eliminar() llama a @Delete del DAO" {
        val mockDao = mockk<RecetaPersonalDao>()
        coEvery { mockDao.eliminar(any()) } just runs
        val repo = RecetaPersonalRepository(mockDao)

        runTest { repo.eliminar(receta) }

        coVerify(exactly = 1) { mockDao.eliminar(receta) }
    }
})
