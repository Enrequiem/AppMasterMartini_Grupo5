package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.DatosTraduccion
import com.example.appmastermartini_grupo5.data.model.TraduccionResponse
import com.example.appmastermartini_grupo5.data.remote.TraductorApiService
import com.example.appmastermartini_grupo5.data.remote.TraductorRespaldoApiService
import com.google.gson.JsonParser
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class TraductorRepositoryTest : StringSpec({

    fun respaldoQueFalla(): TraductorRespaldoApiService {
        val respaldo = mockk<TraductorRespaldoApiService>()
        coEvery { respaldo.traducir(any(), any()) } throws java.net.UnknownHostException()
        return respaldo
    }

    fun googleQueFalla(): TraductorApiService {
        val api = mockk<TraductorApiService>()
        coEvery { api.traducir(any(), any(), any(), any(), any()) } throws java.net.UnknownHostException()
        return api
    }

    "traducir() une las oraciones que devuelve el servicio" {
        val respuesta = JsonParser.parseString(
            """[[["Precalentar el horno. ","Preheat the oven. "],["Mezclar todo.","Mix everything."]],null,"en"]"""
        ).asJsonArray
        val mockApi = mockk<TraductorApiService>()
        coEvery { mockApi.traducir(any(), any(), any(), any(), any()) } returns respuesta
        val repo = TraductorRepository(api = mockApi, apiRespaldo = respaldoQueFalla())

        runTest {
            repo.traducir("Preheat the oven. Mix everything.") shouldBe "Precalentar el horno. Mezclar todo."
        }
    }

    "si Google falla se usa el traductor de respaldo" {
        val respaldo = mockk<TraductorRespaldoApiService>()
        coEvery { respaldo.traducir("Chocolate cake", any()) } returns
                TraduccionResponse(DatosTraduccion("Pastel de chocolate"), 200)
        val repo = TraductorRepository(api = googleQueFalla(), apiRespaldo = respaldo)

        runTest {
            repo.traducir("Chocolate cake") shouldBe "Pastel de chocolate"
            repo.traducirLista(listOf("Chocolate cake")) shouldBe listOf("Pastel de chocolate")
        }
    }

    "si los dos servicios fallan se devuelve el texto original" {
        val repo = TraductorRepository(api = googleQueFalla(), apiRespaldo = respaldoQueFalla())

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
        val repo = TraductorRepository(api = mockApi, apiRespaldo = respaldoQueFalla())

        runTest {
            repo.traducirLista(listOf("Chocolate cake", "Lemon tart")) shouldBe
                    listOf("Pastel de chocolate", "Tarta de limón")
        }
    }

    "un texto vacío no se envía al servicio" {
        val repo = TraductorRepository(api = mockk(), apiRespaldo = mockk())

        runTest {
            repo.traducir("") shouldBe ""
        }
    }
})
