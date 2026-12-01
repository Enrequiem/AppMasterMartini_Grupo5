package com.example.appmastermartini_grupo5.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.local.EstadoDataStore
import com.example.appmastermartini_grupo5.data.model.FormularioUiState
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import com.example.appmastermartini_grupo5.repository.ClienteRepository
import com.example.appmastermartini_grupo5.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FormularioViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = EstadoDataStore(application)
    private val clienteRepository = ClienteRepository()

    private val _uiState = MutableStateFlow(FormularioUiState())
    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    fun cargarDatosGuardados() {
        viewModelScope.launch {
            val usuario = dataStore.usuarioRegistradoFlow.first()
            if (usuario.estaRegistrado) {
                _uiState.value = FormularioUiState(
                    nombreNegocio = usuario.nombreNegocio,
                    rutEmpresa = usuario.rutEmpresa,
                    tipoNegocio = usuario.tipoNegocio,
                    tamanoNegocio = usuario.tamanoNegocio,
                    direccion = usuario.direccion,
                    nombreContacto = usuario.nombreContacto,
                    correo = usuario.correo,
                    telefono = usuario.telefono,
                    intereses = usuario.intereses,
                    aceptaInvitaciones = usuario.aceptaInvitaciones,
                    password = usuario.password,
                    confirmarPassword = usuario.password,
                    esCuentaPro = usuario.esCuentaPro,
                    esEdicion = true
                )
            } else {
                _uiState.value = FormularioUiState()
            }
        }
    }

    fun onNombreNegocioChange(valor: String) {
        _uiState.update {
            it.copy(nombreNegocio = valor, errorNombreNegocio = Validaciones.validarNombreNegocio(valor), registroExitoso = false)
        }
    }

    fun onRutChange(valor: String) {
        val rut = valor.filter { it.isDigit() || it in "kK.-" }.take(12)
        _uiState.update {
            it.copy(rutEmpresa = rut, errorRut = Validaciones.validarRut(rut), registroExitoso = false)
        }
    }

    fun onTipoNegocioChange(valor: String) {
        _uiState.update {
            it.copy(tipoNegocio = valor, errorTipoNegocio = Validaciones.validarSeleccion(valor, "el tipo de negocio"), registroExitoso = false)
        }
    }

    fun onTamanoNegocioChange(valor: String) {
        _uiState.update {
            it.copy(tamanoNegocio = valor, errorTamanoNegocio = Validaciones.validarSeleccion(valor, "el tamaño del negocio"), registroExitoso = false)
        }
    }

    fun onDireccionChange(valor: String) {
        _uiState.update {
            it.copy(direccion = valor, errorDireccion = Validaciones.validarDireccion(valor), registroExitoso = false)
        }
    }

    fun onNombreContactoChange(valor: String) {
        _uiState.update {
            it.copy(nombreContacto = valor, errorNombreContacto = Validaciones.validarNombreContacto(valor), registroExitoso = false)
        }
    }

    fun onCorreoChange(valor: String) {
        _uiState.update {
            it.copy(correo = valor, errorCorreo = Validaciones.validarCorreo(valor), registroExitoso = false)
        }
    }

    fun onTelefonoChange(valor: String) {
        val soloDigitos = Validaciones.limpiarTelefono(valor)
        _uiState.update {
            it.copy(telefono = soloDigitos, errorTelefono = Validaciones.validarTelefono(soloDigitos), registroExitoso = false)
        }
    }

    fun onInteresChange(tema: String) {
        _uiState.update {
            val nuevos = if (tema in it.intereses) it.intereses - tema else it.intereses + tema
            it.copy(intereses = nuevos, errorIntereses = Validaciones.validarIntereses(nuevos), registroExitoso = false)
        }
    }

    fun onAceptaInvitacionesChange(valor: Boolean) {
        _uiState.update { it.copy(aceptaInvitaciones = valor, registroExitoso = false) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update {
            it.copy(
                password = valor,
                errorPassword = Validaciones.validarPassword(valor),
                errorConfirmarPassword = if (it.confirmarPassword.isNotEmpty()) {
                    Validaciones.validarConfirmacion(valor, it.confirmarPassword)
                } else null,
                registroExitoso = false
            )
        }
    }

    fun onConfirmarPasswordChange(valor: String) {
        _uiState.update {
            it.copy(
                confirmarPassword = valor,
                errorConfirmarPassword = Validaciones.validarConfirmacion(it.password, valor),
                registroExitoso = false
            )
        }
    }

    fun onEsCuentaProChange(esPro: Boolean) {
        _uiState.update { it.copy(esCuentaPro = esPro, registroExitoso = false) }
    }

    fun validarFormulario(): Boolean {
        val estado = _uiState.value
        _uiState.update {
            it.copy(
                errorNombreNegocio = Validaciones.validarNombreNegocio(estado.nombreNegocio),
                errorRut = Validaciones.validarRut(estado.rutEmpresa),
                errorTipoNegocio = Validaciones.validarSeleccion(estado.tipoNegocio, "el tipo de negocio"),
                errorTamanoNegocio = Validaciones.validarSeleccion(estado.tamanoNegocio, "el tamaño del negocio"),
                errorDireccion = Validaciones.validarDireccion(estado.direccion),
                errorNombreContacto = Validaciones.validarNombreContacto(estado.nombreContacto),
                errorCorreo = Validaciones.validarCorreo(estado.correo),
                errorTelefono = Validaciones.validarTelefono(estado.telefono),
                errorIntereses = Validaciones.validarIntereses(estado.intereses),
                errorPassword = Validaciones.validarPassword(estado.password),
                errorConfirmarPassword = Validaciones.validarConfirmacion(estado.password, estado.confirmarPassword)
            )
        }
        return !_uiState.value.tieneErrores
    }

    fun registrarCliente() {
        if (!validarFormulario()) return

        val estado = _uiState.value
        val usuario = UsuarioRegistrado(
            nombreNegocio = estado.nombreNegocio.trim(),
            nombreContacto = estado.nombreContacto.trim(),
            rutEmpresa = Validaciones.formatearRut(estado.rutEmpresa),
            correo = estado.correo.trim().lowercase(),
            password = estado.password,
            telefono = estado.telefono.trim(),
            direccion = estado.direccion.trim(),
            tipoNegocio = estado.tipoNegocio,
            tamanoNegocio = estado.tamanoNegocio,
            intereses = estado.intereses,
            aceptaInvitaciones = estado.aceptaInvitaciones,
            esCuentaPro = estado.esCuentaPro
        )

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, registroExitoso = false, mensajeServidor = null) }
            dataStore.registrarUsuario(usuario)
            try {
                clienteRepository.registrar(usuario)
                _uiState.update {
                    it.copy(
                        guardando = false,
                        registroExitoso = true,
                        esEdicion = true,
                        sincronizadoConServidor = true,
                        mensajeServidor = "Tus datos también quedaron registrados en Master Martini."
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        guardando = false,
                        registroExitoso = true,
                        esEdicion = true,
                        sincronizadoConServidor = false,
                        mensajeServidor = "Tus datos se guardaron en el teléfono, pero no se pudo conectar con el servidor. Podrás enviarlos después desde Mi cuenta."
                    )
                }
            }
        }
    }
}
