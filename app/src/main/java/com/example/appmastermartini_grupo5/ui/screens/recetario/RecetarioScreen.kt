package com.example.appmastermartini_grupo5.ui.screens.recetario

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ElevatedCard
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.viewmodel.RecetarioViewModel

@Composable
fun RecetarioScreen(
    viewModel: RecetarioViewModel,
    onNuevaReceta: () -> Unit,
    onEditarReceta: (Int) -> Unit
) {
    val recetas by viewModel.recetas.collectAsState()
    val mensaje by viewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var recetaAEliminar by remember { mutableStateOf<RecetaPersonal?>(null) }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Mi Recetario",
                subtitulo = "Recetas guardadas en este teléfono"
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNuevaReceta,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nueva receta") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            ListaRecetas(
                recetas = recetas,
                onEditar = { onEditarReceta(it.id) },
                onEliminar = { recetaAEliminar = it },
                onFavorita = { viewModel.alternarFavorita(it) }
            )
        }
    }

    recetaAEliminar?.let { receta ->
        AlertDialog(
            onDismissRequest = { recetaAEliminar = null },
            title = { Text("Eliminar receta") },
            text = { Text("¿Seguro que quieres eliminar \"${receta.nombre}\"? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminarReceta(receta)
                    recetaAEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { recetaAEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListaRecetas(
    recetas: List<RecetaPersonal>,
    onEditar: (RecetaPersonal) -> Unit,
    onEliminar: (RecetaPersonal) -> Unit,
    onFavorita: (RecetaPersonal) -> Unit
) {
    if (recetas.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aún no tienes recetas guardadas.\nToca \"Nueva receta\" o guarda una desde Postres del mundo.",
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(recetas, key = { it.id }) { receta ->
            RecetaCard(
                receta = receta,
                onEditar = { onEditar(receta) },
                onEliminar = { onEliminar(receta) },
                onFavorita = { onFavorita(receta) },
                modifier = Modifier.animateItemPlacement()
            )
        }
    }
}

@Composable
private fun RecetaCard(
    receta: RecetaPersonal,
    onEditar: () -> Unit,
    onEliminar: () -> Unit,
    onFavorita: () -> Unit,
    modifier: Modifier = Modifier
) {
    val escalaCorazon by animateFloatAsState(
        targetValue = if (receta.favorita) 1.2f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "EscalaCorazon"
    )
    val colorCorazon by animateColorAsState(
        targetValue = if (receta.favorita) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
        label = "ColorCorazon"
    )

    ElevatedCard(
        onClick = onEditar,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = receta.categoria,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = receta.nombre,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onFavorita) {
                    Icon(
                        imageVector = if (receta.favorita) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (receta.favorita) "Quitar de favoritas" else "Marcar como favorita",
                        tint = colorCorazon,
                        modifier = Modifier.scale(escalaCorazon)
                    )
                }
            }
            Text(
                text = receta.ingredientes,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${receta.porciones} porciones",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEditar) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar receta")
                }
                IconButton(onClick = onEliminar) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar receta",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}
