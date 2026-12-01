package com.example.appmastermartini_grupo5.repository

import com.example.appmastermartini_grupo5.data.model.Cliente
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import com.example.appmastermartini_grupo5.data.remote.ClienteApiService
import com.example.appmastermartini_grupo5.data.remote.RetrofitInstance

class ClienteRepository(
    private val api: ClienteApiService = RetrofitInstance.clienteApi
) {

    suspend fun buscarPorCorreo(correo: String): Cliente? {
        val respuesta = api.buscarPorCorreo(correo.trim().lowercase())
        return when {
            respuesta.isSuccessful -> respuesta.body()
            respuesta.code() == 404 -> null
            else -> throw Exception("Error del servidor: ${respuesta.code()}")
        }
    }

    suspend fun registrar(usuario: UsuarioRegistrado): Cliente {
        return api.registrar(crearCliente(usuario))
    }

    suspend fun actualizar(cliente: Cliente): Cliente {
        val id = cliente.id ?: throw IllegalArgumentException("El cliente no tiene id")
        return api.actualizar(id, cliente)
    }

    fun crearCliente(usuario: UsuarioRegistrado): Cliente {
        return Cliente(
            nombreNegocio = usuario.nombreNegocio,
            nombreContacto = usuario.nombreContacto,
            rutEmpresa = usuario.rutEmpresa,
            correo = usuario.correo.trim().lowercase(),
            telefono = usuario.telefono,
            direccion = usuario.direccion,
            tipoNegocio = usuario.tipoNegocio,
            tamanoNegocio = usuario.tamanoNegocio,
            intereses = usuario.intereses.joinToString(","),
            aceptaInvitaciones = usuario.aceptaInvitaciones,
            esCuentaPro = usuario.esCuentaPro
        )
    }
}
