package com.example.appmastermartini_grupo5.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProductosUiState(
    val cargando: Boolean = false,
    val productos: List<Producto> = emptyList(),
    val categoriaSeleccionada: String = "Todas",
    val error: String? = null
) {
    val categorias: List<String>
        get() = listOf("Todas") + productos.map { it.categoria }.distinct()

    val productosFiltrados: List<Producto>
        get() = if (categoriaSeleccionada == "Todas") productos
        else productos.filter { it.categoria == categoriaSeleccionada }
}

class ProductoViewModel(
    private val repository: ProductoRepository = ProductoRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductosUiState())
    val uiState: StateFlow<ProductosUiState> = _uiState.asStateFlow()

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            try {
                val lista = repository.obtenerProductos()
                _uiState.update { it.copy(cargando = false, productos = lista) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "No se pudo conectar con el microservicio de productos. " +
                                "Verifica que ms-productos esté ejecutándose en el puerto 8081."
                    )
                }
            }
        }
    }

    fun seleccionarCategoria(categoria: String) {
        _uiState.update { it.copy(categoriaSeleccionada = categoria) }
    }
}
