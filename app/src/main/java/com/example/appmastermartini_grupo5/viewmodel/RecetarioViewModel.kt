package com.example.appmastermartini_grupo5.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.local.AppDatabase
import com.example.appmastermartini_grupo5.data.model.PostreDetalle
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import com.example.appmastermartini_grupo5.repository.RecetaPersonalRepository
import com.example.appmastermartini_grupo5.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RecetaFormUiState(
    val id: Int = 0,
    val nombre: String = "",
    val categoria: String = "Chocolatería",
    val ingredientes: String = "",
    val preparacion: String = "",
    val porciones: String = "",
    val favorita: Boolean = false,
    val errorNombre: String? = null,
    val errorIngredientes: String? = null,
    val errorPreparacion: String? = null,
    val errorPorciones: String? = null,
    val guardadoExitoso: Boolean = false
) {
    val esEdicion: Boolean
        get() = id != 0
}

class RecetarioViewModel(
    application: Application,
    private val repository: RecetaPersonalRepository
) : AndroidViewModel(application) {

    constructor(application: Application) : this(
        application,
        RecetaPersonalRepository(AppDatabase.getDatabase(application).recetaPersonalDao())
    )

    val recetas: StateFlow<List<RecetaPersonal>> = repository.obtenerTodas().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _formState = MutableStateFlow(RecetaFormUiState())
    val formState: StateFlow<RecetaFormUiState> = _formState.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun nuevaReceta() {
        _formState.value = RecetaFormUiState()
    }

    fun cargarReceta(id: Int) {
        viewModelScope.launch {
            val receta = repository.obtenerPorId(id)
            if (receta != null) {
                _formState.value = RecetaFormUiState(
                    id = receta.id,
                    nombre = receta.nombre,
                    categoria = receta.categoria,
                    ingredientes = receta.ingredientes,
                    preparacion = receta.preparacion,
                    porciones = receta.porciones.toString(),
                    favorita = receta.favorita
                )
            }
        }
    }

    fun onNombreChange(valor: String) {
        _formState.update { it.copy(nombre = valor, errorNombre = Validaciones.validarNombreReceta(valor)) }
    }

    fun onCategoriaChange(valor: String) {
        _formState.update { it.copy(categoria = valor) }
    }

    fun onIngredientesChange(valor: String) {
        _formState.update {
            it.copy(ingredientes = valor, errorIngredientes = Validaciones.validarTextoLargo(valor, "Los ingredientes"))
        }
    }

    fun onPreparacionChange(valor: String) {
        _formState.update {
            it.copy(preparacion = valor, errorPreparacion = Validaciones.validarTextoLargo(valor, "La preparación"))
        }
    }

    fun onPorcionesChange(valor: String) {
        val soloNumeros = valor.filter { it.isDigit() }.take(3)
        _formState.update { it.copy(porciones = soloNumeros, errorPorciones = Validaciones.validarPorciones(soloNumeros)) }
    }

    fun onFavoritaChange(valor: Boolean) {
        _formState.update { it.copy(favorita = valor) }
    }

    fun validarFormulario(): Boolean {
        val estado = _formState.value
        val errorNombre = Validaciones.validarNombreReceta(estado.nombre)
        val errorIngredientes = Validaciones.validarTextoLargo(estado.ingredientes, "Los ingredientes")
        val errorPreparacion = Validaciones.validarTextoLargo(estado.preparacion, "La preparación")
        val errorPorciones = Validaciones.validarPorciones(estado.porciones)

        _formState.update {
            it.copy(
                errorNombre = errorNombre,
                errorIngredientes = errorIngredientes,
                errorPreparacion = errorPreparacion,
                errorPorciones = errorPorciones
            )
        }
        return errorNombre == null && errorIngredientes == null &&
                errorPreparacion == null && errorPorciones == null
    }

    fun guardarReceta() {
        if (!validarFormulario()) return
        val estado = _formState.value
        val receta = RecetaPersonal(
            id = estado.id,
            nombre = estado.nombre.trim(),
            categoria = estado.categoria,
            ingredientes = estado.ingredientes.trim(),
            preparacion = estado.preparacion.trim(),
            porciones = estado.porciones.toInt(),
            favorita = estado.favorita
        )
        viewModelScope.launch {
            if (estado.esEdicion) {
                repository.actualizar(receta)
                _mensaje.value = "Receta actualizada"
            } else {
                repository.insertar(receta)
                _mensaje.value = "Receta guardada en tu recetario"
            }
            _formState.update { it.copy(guardadoExitoso = true) }
        }
    }

    fun eliminarReceta(receta: RecetaPersonal) {
        viewModelScope.launch {
            repository.eliminar(receta)
            _mensaje.value = "Receta \"${receta.nombre}\" eliminada"
        }
    }

    fun alternarFavorita(receta: RecetaPersonal) {
        viewModelScope.launch {
            repository.alternarFavorita(receta)
        }
    }

    fun guardarDesdePostre(detalle: PostreDetalle) {
        viewModelScope.launch {
            repository.insertar(
                RecetaPersonal(
                    nombre = detalle.nombre,
                    categoria = "Postre internacional",
                    ingredientes = detalle.ingredientes.joinToString("\n"),
                    preparacion = detalle.instrucciones,
                    porciones = 4
                )
            )
            _mensaje.value = "\"${detalle.nombre}\" se guardó en Mi Recetario"
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }

    fun limpiarGuardado() {
        _formState.update { it.copy(guardadoExitoso = false) }
    }
}
