package com.example.appmastermartini_grupo5.viewmodel

import com.example.appmastermartini_grupo5.data.model.Cliente
import com.example.appmastermartini_grupo5.repository.ClienteRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ClienteViewModelTest : StringSpec({

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    val cliente = Cliente(
        id = 3,
        nombreNegocio = "Panadería El Trigal",
        nombreContacto = "Luis Soto",
        rutEmpresa = "76123456-0",
        correo = "luis@eltrigal.cl",
        telefono = "+56922223333",
        direccion = "Calle Larga 45, Rancagua",
        tipoNegocio = "Panadería",
        tamanoNegocio = "Pequeño (2 a 10 personas)",
        intereses = "Bollería y masas de hoja",
        aceptaInvitaciones = false
    )

    "cargarPerfil() guarda el cliente que entrega ms-clientes" {
        val mockRepo = mockk<ClienteRepository>()
        coEvery { mockRepo.buscarPorCorreo("luis@eltrigal.cl") } returns cliente

        runTest {
            val viewModel = ClienteViewModel(mockRepo)
            viewModel.cargarPerfil("luis@eltrigal.cl")

            viewModel.uiState.value.cliente shouldBe cliente
            viewModel.uiState.value.noEstaEnServidor shouldBe false
        }
    }

    "si el correo no está en el servidor se avisa para enviar los datos" {
        val mockRepo = mockk<ClienteRepository>()
        coEvery { mockRepo.buscarPorCorreo(any()) } returns null

        runTest {
            val viewModel = ClienteViewModel(mockRepo)
            viewModel.cargarPerfil("nuevo@negocio.cl")

            viewModel.uiState.value.noEstaEnServidor shouldBe true
            viewModel.uiState.value.cliente.shouldBeNull()
        }
    }

    "si el microservicio está apagado se muestra un error" {
        val mockRepo = mockk<ClienteRepository>()
        coEvery { mockRepo.buscarPorCorreo(any()) } throws java.net.ConnectException("Connection refused")

        runTest {
            val viewModel = ClienteViewModel(mockRepo)
            viewModel.cargarPerfil("luis@eltrigal.cl")

            viewModel.uiState.value.error.shouldNotBeNull()
            viewModel.uiState.value.cargando shouldBe false
        }
    }

    "actualizarIntereses() hace el PUT con los nuevos intereses" {
        val mockRepo = mockk<ClienteRepository>()
        coEvery { mockRepo.buscarPorCorreo(any()) } returns cliente
        coEvery { mockRepo.actualizar(any()) } answers { firstArg() }

        runTest {
            val viewModel = ClienteViewModel(mockRepo)
            viewModel.cargarPerfil("luis@eltrigal.cl")
            viewModel.actualizarIntereses(listOf("Heladería", "Galletas"), true)

            viewModel.uiState.value.cliente?.intereses shouldBe "Heladería,Galletas"
            viewModel.uiState.value.mensaje.shouldNotBeNull()
        }
        coVerify {
            mockRepo.actualizar(cliente.copy(intereses = "Heladería,Galletas", aceptaInvitaciones = true))
        }
    }
})
