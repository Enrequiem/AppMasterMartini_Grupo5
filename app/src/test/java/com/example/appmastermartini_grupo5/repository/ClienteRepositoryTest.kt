package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Cliente
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import com.example.appmastermartini_grupo5.data.remote.ClienteApiService
import io.kotest.assertions.throwables.shouldThrowAny
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class ClienteRepositoryTest : StringSpec({

    val usuario = UsuarioRegistrado(
        nombreNegocio = "Pastelería Las Rosas",
        nombreContacto = "Ana Pérez",
        rutEmpresa = "76123456-0",
        correo = "Ana@Pasteleria.cl",
        password = "secreto1",
        telefono = "+56911112222",
        direccion = "Av. Matta 123, Santiago",
        tipoNegocio = "Pastelería",
        tamanoNegocio = "Pequeño (2 a 10 personas)",
        intereses = listOf("Chocolatería", "Heladería"),
        aceptaInvitaciones = true
    )

    "crearCliente() junta los intereses separados por coma y deja el correo en minúsculas" {
        val repo = ClienteRepository(api = mockk())
        val cliente = repo.crearCliente(usuario)

        cliente.intereses shouldBe "Chocolatería,Heladería"
        cliente.correo shouldBe "ana@pasteleria.cl"
        cliente.listaIntereses shouldBe listOf("Chocolatería", "Heladería")
    }

    "buscarPorCorreo() devuelve null cuando el servidor responde 404" {
        val mockApi = mockk<ClienteApiService>()
        coEvery { mockApi.buscarPorCorreo(any()) } returns Response.error(404, "".toResponseBody())
        val repo = ClienteRepository(api = mockApi)

        runTest {
            repo.buscarPorCorreo("ana@pasteleria.cl").shouldBeNull()
        }
    }

    "buscarPorCorreo() lanza un error si el servidor falla" {
        val mockApi = mockk<ClienteApiService>()
        coEvery { mockApi.buscarPorCorreo(any()) } returns Response.error(500, "".toResponseBody())
        val repo = ClienteRepository(api = mockApi)

        runTest {
            shouldThrowAny { repo.buscarPorCorreo("ana@pasteleria.cl") }
        }
    }

    "registrar() envía el POST con los datos del usuario" {
        val mockApi = mockk<ClienteApiService>()
        coEvery { mockApi.registrar(any()) } answers { firstArg<Cliente>().copy(id = 1) }
        val repo = ClienteRepository(api = mockApi)

        runTest {
            repo.registrar(usuario).id shouldBe 1L
        }
        coVerify { mockApi.registrar(repo.crearCliente(usuario)) }
    }
})
