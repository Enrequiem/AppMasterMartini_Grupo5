package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.remote.TraductorApiService
import com.google.gson.JsonParser
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class TraductorRepositoryTest : StringSpec({

    "traducir() une las oraciones que devuelve el servicio" {
        val respuesta = JsonParser.parseString(
            """[[["Precalentar el horno. ","Preheat the oven. "],["Mezclar todo.","Mix everything."]],null,"en"]"""
        ).asJsonArray
        val mockApi = mockk<TraductorApiService>()
        coEvery { mockApi.traducir(any(), any(), any(), any(), any()) } returns respuesta
        val repo = TraductorRepository(api = mockApi)

        runTest {
            repo.traducir("Preheat the oven. Mix everything.") shouldBe "Precalentar el horno. Mezclar todo."
        }
    }

    "si el servicio falla se devuelve el texto original" {
        val mockApi = mockk<TraductorApiService>()
        coEvery { mockApi.traducir(any(), any(), any(), any(), any()) } throws java.net.UnknownHostException()
        val repo = TraductorRepository(api = mockApi)

        runTest {
            repo.traducir("Chocolate cake") shouldBe "Chocolate cake"
            repo.traducirLista(listOf("Brownie", "Tart")) shouldBe listOf("Brownie", "Tart")
        }
    }

    "traducirLista() mantiene el orden de los elementos" {
        val respuesta = JsonParser.parseString(
            """[[["Pastel de chocolate\n","Chocolate cake\n"],["Tarta de limón","Lemon tart"]],null,"en"]"""
        ).asJsonArray
        val mockApi = mockk<TraductorApiService>()
        coEvery { mockApi.traducir(any(), any(), any(), any(), any()) } returns respuesta
        val repo = TraductorRepository(api = mockApi)

        runTest {
            repo.traducirLista(listOf("Chocolate cake", "Lemon tart")) shouldBe
                    listOf("Pastel de chocolate", "Tarta de limón")
        }
    }

    "un texto vacío no se envía al servicio" {
        val repo = TraductorRepository(api = mockk())

        runTest {
            repo.traducir("") shouldBe ""
        }
    }
})
