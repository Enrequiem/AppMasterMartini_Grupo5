package com.example.appmastermartini_grupo5.ui.screens.productos

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.ui.components.CargandoIndicador
import com.example.appmastermartini_grupo5.ui.components.MensajeError
import com.example.appmastermartini_grupo5.viewmodel.ProductoViewModel

@Composable
fun ProductosScreen(
    viewModel: ProductoViewModel,
    esModoPro: Boolean,
    columnas: Int
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.productos.isEmpty() && !uiState.cargando) {
            viewModel.cargarProductos()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Productos Master Martini",
                subtitulo = "Catálogo desde el microservicio ms-productos",
                acciones = {
                    IconButton(onClick = { viewModel.cargarProductos() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar productos")
                    }
                }
            )
        }
    ) { innerPadding ->
        val pantalla = when {
            uiState.cargando -> "cargando"
            uiState.error != null -> "error"
            else -> "lista"
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = pantalla, label = "EstadoProductos") { actual ->
                when (actual) {
                    "cargando" -> CargandoIndicador(texto = "Conectando con el catálogo...")
                    "error" -> MensajeError(
                        mensaje = uiState.error ?: "",
                        onReintentar = { viewModel.cargarProductos() }
                    )
                    else -> Column {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.categorias) { categoria ->
                                FilterChip(
                                    selected = categoria == uiState.categoriaSeleccionada,
                                    onClick = { viewModel.seleccionarCategoria(categoria) },
                                    label = { Text(categoria) }
                                )
                            }
                        }
                        ListaProductos(
                            productos = uiState.productosFiltrados,
                            esModoPro = esModoPro,
                            columnas = columnas
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ListaProductos(
    productos: List<Producto>,
    esModoPro: Boolean,
    columnas: Int
) {
    if (productos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay productos para mostrar.")
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columnas),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(productos, key = { it.id }) { producto ->
            ProductoCard(producto = producto, esModoPro = esModoPro)
        }
    }
}

@Composable
private fun ProductoCard(producto: Producto, esModoPro: Boolean) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = producto.categoria,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            producto.descripcion?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = producto.formato ?: "",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = if (producto.stock > 0) "Stock: ${producto.stock}" else "Sin stock",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (producto.stock > 0) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.error
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (esModoPro) {
                        Text(
                            text = formatearPrecio(producto.precio),
                            style = MaterialTheme.typography.labelMedium,
                            textDecoration = TextDecoration.LineThrough,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formatearPrecio(producto.precio * 90 / 100),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else {
                        Text(
                            text = formatearPrecio(producto.precio),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

fun formatearPrecio(precio: Int): String {
    val conPuntos = precio.toString().reversed().chunked(3).joinToString(".").reversed()
    return "$$conPuntos"
}
