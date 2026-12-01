package com.example.appmastermartini_grupo5.ui.screens.postres

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.ui.components.CargandoIndicador
import com.example.appmastermartini_grupo5.ui.components.MensajeError
import com.example.appmastermartini_grupo5.viewmodel.PostreViewModel

@Composable
fun PostresScreen(
    viewModel: PostreViewModel,
    columnas: Int,
    onSeleccionarPostre: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.postres.isEmpty() && !uiState.cargando) {
            viewModel.cargarPostres()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Postres del mundo",
                subtitulo = "Recetas de la API TheMealDB en español"
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                label = { Text("Buscar postre (ej: chocolate, tarta)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            val pantalla = when {
                uiState.cargando -> "cargando"
                uiState.error != null -> "error"
                else -> "lista"
            }

            Crossfade(targetState = pantalla, label = "EstadoPostres") { actual ->
                when (actual) {
                    "cargando" -> CargandoIndicador(texto = "Cargando recetas...")
                    "error" -> MensajeError(
                        mensaje = uiState.error ?: "",
                        onReintentar = { viewModel.cargarPostres() }
                    )
                    else -> ListaPostres(
                        postres = uiState.postresFiltrados,
                        columnas = columnas,
                        onSeleccionarPostre = onSeleccionarPostre
                    )
                }
            }
        }
    }
}

@Composable
fun ListaPostres(
    postres: List<Postre>,
    columnas: Int,
    onSeleccionarPostre: (String) -> Unit
) {
    if (postres.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se encontraron postres con ese nombre.")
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
        items(postres, key = { it.id }) { postre ->
            PostreCard(postre = postre, onClick = { onSeleccionarPostre(postre.id) })
        }
    }
}

@Composable
private fun PostreCard(postre: Postre, onClick: () -> Unit) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = postre.imagenUrl,
                contentDescription = postre.nombre,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = postre.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!postre.origen.isNullOrBlank()) {
                    Text(
                        text = "Origen: ${postre.origen}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Ver receta",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
