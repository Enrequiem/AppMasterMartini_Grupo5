package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.data.model.PostreDetalleResponse
import com.example.appmastermartini_grupo5.data.model.PostreResponse
import com.example.appmastermartini_grupo5.data.remote.PostreApiService
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest

class PostreRepositoryTest : StringSpec({

    fun traductorFalso(): TraductorRepository {
        val traductor = mockk<TraductorRepository>()
        coEvery { traductor.traducirLista(any()) } answers { firstArg<List<String>>().map { "ES $it" } }
        coEvery { traductor.traducir(any()) } answers { "ES ${firstArg<String>()}" }
        return traductor
    }

    "obtenerPostres() traduce los nombres y el país de origen" {
        val fakePostres = listOf(
            Postre(id = "1", nombre = "Brownie", imagenUrl = "url1", origen = "American"),
            Postre(id = "2", nombre = "Cheesecake", imagenUrl = "url2", origen = "France")
        )
        val mockApi = mockk<PostreApiService>()
        coEvery { mockApi.obtenerPostres(any()) } returns PostreResponse(meals = fakePostres)
        val repo = PostreRepository(api = mockApi, traductor = traductorFalso())

        runTest {
            val resultado = repo.obtenerPostres()
            resultado.map { it.nombre } shouldBe listOf("ES Brownie", "ES Cheesecake")
            resultado.map { it.origen } shouldBe listOf("Estados Unidos", "Francia")
        }
    }

    "si la API responde meals = null se devuelve una lista vacía" {
        val mockApi = mockk<PostreApiService>()
        coEvery { mockApi.obtenerPostres(any()) } returns PostreResponse(meals = null)
        val repo = PostreRepository(api = mockApi, traductor = traductorFalso())

        runTest {
            repo.obtenerPostres().shouldBeEmpty()
        }
    }

    "obtenerDetalle() arma los ingredientes con su medida y los traduce" {
        val jsonComoMapa = mapOf(
            "idMeal" to "52768",
            "strMeal" to "Apple Frangipan Tart",
            "strMealThumb" to "url",
            "strCategory" to "Dessert",
            "strArea" to "British",
            "strInstructions" to "Preheat the oven",
            "strIngredient1" to "butter",
            "strMeasure1" to "75g",
            "strIngredient2" to "eggs",
            "strMeasure2" to "",
            "strIngredient3" to "",
            "strMeasure3" to null
        )
        val mockApi = mockk<PostreApiService>()
        coEvery { mockApi.obtenerDetalle("52768") } returns PostreDetalleResponse(meals = listOf(jsonComoMapa))
        val repo = PostreRepository(api = mockApi, traductor = traductorFalso())

        runTest {
            val detalle = repo.obtenerDetalle("52768")
            detalle?.nombre shouldBe "ES Apple Frangipan Tart"
            detalle?.categoria shouldBe "Postre"
            detalle?.origen shouldBe "Reino Unido"
            detalle?.instrucciones shouldBe "ES Preheat the oven"
            detalle?.ingredientes shouldBe listOf("ES 75g butter", "ES eggs")
        }
    }

    "las instrucciones se limpian de símbolos y líneas vacías" {
        val repo = PostreRepository(api = mockk(), traductor = traductorFalso())
        repo.limpiarInstrucciones("▢ Mix flour\r\n\r\n▢ Bake") shouldBe "Mix flour\n\nBake"
        repo.mayusculaInicial("alfajores") shouldBe "Alfajores"
    }

    "un país que no está en el diccionario se deja igual" {
        val repo = PostreRepository(api = mockk(), traductor = traductorFalso())
        repo.traducirPais("Peruvian") shouldBe "Peruvian"
        repo.traducirPais("Italian") shouldBe "Italia"
    }
})
