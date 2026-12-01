package com.example.appmastermartini_grupo5.ui.screens.postres

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.appmastermartini_grupo5.data.model.PostreDetalle
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.ui.components.CargandoIndicador
import com.example.appmastermartini_grupo5.ui.components.MensajeError
import com.example.appmastermartini_grupo5.viewmodel.PostreViewModel
import com.example.appmastermartini_grupo5.viewmodel.RecetarioViewModel

@Composable
fun PostreDetalleScreen(
    postreId: String,
    postreViewModel: PostreViewModel,
    recetarioViewModel: RecetarioViewModel,
    onVolver: () -> Unit
) {
    val uiState by postreViewModel.uiState.collectAsState()
    val mensaje by recetarioViewModel.mensaje.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(postreId) {
        postreViewModel.cargarDetalle(postreId)
    }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            recetarioViewModel.limpiarMensaje()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(titulo = "Receta internacional", onVolver = onVolver)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val pantalla = when {
            uiState.cargandoDetalle -> "cargando"
            uiState.errorDetalle != null -> "error"
            uiState.detalle != null -> "detalle"
            else -> "cargando"
        }

        Box(modifier = Modifier.padding(innerPadding)) {
            Crossfade(targetState = pantalla, label = "EstadoDetalle") { actual ->
                when (actual) {
                    "cargando" -> CargandoIndicador(texto = "Cargando receta...")
                    "error" -> MensajeError(
                        mensaje = uiState.errorDetalle ?: "",
                        onReintentar = { postreViewModel.cargarDetalle(postreId) }
                    )
                    else -> uiState.detalle?.let { detalle ->
                        DetallePostre(
                            detalle = detalle,
                            onGuardar = { recetarioViewModel.guardarDesdePostre(it) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetallePostre(
    detalle: PostreDetalle,
    onGuardar: (PostreDetalle) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = detalle.imagenUrl,
            contentDescription = detalle.nombre,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
        )

        Text(
            text = detalle.nombre,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(onClick = {}, label = { Text(detalle.categoria) })
            AssistChip(onClick = {}, label = { Text(detalle.origen) })
        }

        Button(
            onClick = { onGuardar(detalle) },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Guardar en Mi Recetario")
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Ingredientes (${detalle.ingredientes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                detalle.ingredientes.forEach { ingrediente ->
                    Text(text = "• $ingrediente", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Preparación",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = detalle.instrucciones, style = MaterialTheme.typography.bodyLarge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Receta traducida automáticamente al español desde la API TheMealDB.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
