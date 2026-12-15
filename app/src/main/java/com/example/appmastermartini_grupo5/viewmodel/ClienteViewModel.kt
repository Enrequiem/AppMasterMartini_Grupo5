package com.example.appmastermartini_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.model.Cliente
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import com.example.appmastermartini_grupo5.repository.ClienteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClienteUiState(
    val cargando: Boolean = false,
    val cliente: Cliente? = null,
    val noEstaEnServidor: Boolean = false,
    val error: String? = null,
    val guardando: Boolean = false,
    val mensaje: String? = null
)

class ClienteViewModel(
    private val repository: ClienteRepository = ClienteRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClienteUiState())
    val uiState: StateFlow<ClienteUiState> = _uiState.asStateFlow()

    fun cargarPerfil(correo: String) {
        if (correo.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null, mensaje = null) }
            try {
                val cliente = repository.buscarPorCorreo(correo)
                _uiState.update {
                    it.copy(cargando = false, cliente = cliente, noEstaEnServidor = cliente == null)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No se pudo conectar con el servidor de clientes. Verifica que ms-clientes esté encendido."
                    )
                }
            }
        }
    }

    fun enviarDatos(usuario: UsuarioRegistrado) {
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            try {
                val cliente = repository.registrar(usuario)
                _uiState.update {
                    it.copy(guardando = false, cliente = cliente, noEstaEnServidor = false, mensaje = "Datos enviados a Master Martini")
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(guardando = false, error = "No se pudieron enviar los datos. Intenta más tarde.")
                }
            }
        }
    }

    fun actualizarIntereses(
        intereses: List<String>,
        aceptaInvitaciones: Boolean,
        onExito: () -> Unit = {}
    ) {
        val actual = _uiState.value.cliente ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null, mensaje = null) }
            try {
                val actualizado = repository.actualizar(
                    actual.copy(intereses = intereses.joinToString(","), aceptaInvitaciones = aceptaInvitaciones)
                )
                _uiState.update {
                    it.copy(guardando = false, cliente = actualizado, mensaje = "Preferencias actualizadas")
                }
                onExito()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(guardando = false, error = "No se pudieron actualizar tus preferencias.")
                }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.update { it.copy(mensaje = null) }
    }
}
