package com.example.appmastermartini_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.data.model.PostreDetalle
import com.example.appmastermartini_grupo5.repository.PostreRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PostresUiState(
    val cargando: Boolean = false,
    val postres: List<Postre> = emptyList(),
    val busqueda: String = "",
    val error: String? = null,
    val cargandoDetalle: Boolean = false,
    val detalle: PostreDetalle? = null,
    val errorDetalle: String? = null
) {
    val postresFiltrados: List<Postre>
        get() = if (busqueda.isBlank()) postres
        else postres.filter { it.nombre.contains(busqueda.trim(), ignoreCase = true) }
}

class PostreViewModel(
    private val repository: PostreRepository = PostreRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostresUiState())
    val uiState: StateFlow<PostresUiState> = _uiState.asStateFlow()

    init {
        cargarPostres()
    }

    fun cargarPostres() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val lista = repository.obtenerPostres()
                _uiState.update { it.copy(cargando = false, postres = lista) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No se pudieron cargar los postres. Revisa tu conexión a internet."
                    )
                }
            }
        }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busqueda = texto) }
    }

    fun cargarDetalle(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoDetalle = true, detalle = null, errorDetalle = null) }
            try {
                val detalle = repository.obtenerDetalle(id)
                _uiState.update {
                    it.copy(
                        cargandoDetalle = false,
                        detalle = detalle,
                        errorDetalle = if (detalle == null) "No se encontró el postre." else null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargandoDetalle = false,
                        errorDetalle = "No se pudo cargar el detalle. Revisa tu conexión a internet."
                    )
                }
            }
        }
    }
}
