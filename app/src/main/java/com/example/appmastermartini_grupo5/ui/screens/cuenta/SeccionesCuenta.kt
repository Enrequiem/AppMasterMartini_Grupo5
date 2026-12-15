package com.example.appmastermartini_grupo5.ui.screens.cuenta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.Cliente
import com.example.appmastermartini_grupo5.data.model.Opciones
import com.example.appmastermartini_grupo5.ui.components.SelectorIntereses
import com.example.appmastermartini_grupo5.viewmodel.ClienteUiState

@Composable
fun DatosServidorCard(
    estado: ClienteUiState,
    datosCompletos: Boolean,
    onCompletarDatos: () -> Unit,
    onReintentar: () -> Unit,
    onEnviarDatos: () -> Unit,
    onGuardarPreferencias: (List<String>, Boolean) -> Unit,
    onCerrarMensaje: () -> Unit
) {
    var mostrarDialogo by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mis preferencias",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Guardadas en el servidor Master Martini (ms-clientes, base H2)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onReintentar) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                }
            }

            HorizontalDivider()

            val pantalla = when {
                estado.cargando || estado.guardando -> "cargando"
                estado.error != null -> "error"
                estado.cliente != null -> "datos"
                estado.noEstaEnServidor -> "sin_datos"
                else -> "cargando"
            }

            Crossfade(targetState = pantalla, label = "EstadoServidor") { actual ->
                when (actual) {
                    "cargando" -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Conectando con el servidor...")
                    }
                    "error" -> Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = estado.error ?: "",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        TextButton(onClick = onReintentar) { Text("Reintentar") }
                    }
                    "sin_datos" -> Column {
                        Text(
                            text = if (datosCompletos) {
                                "Tus datos todavía no están en el servidor de Master Martini."
                            } else {
                                "Para enviar tus datos primero completa la información de tu negocio (RUT, tipo de negocio e intereses)."
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        if (datosCompletos) {
                            Button(onClick = onEnviarDatos) { Text("Enviar mis datos") }
                        } else {
                            Button(onClick = onCompletarDatos) { Text("Completar mis datos") }
                        }
                    }
                    else -> estado.cliente?.let { cliente ->
                        DatosCliente(cliente = cliente, onEditar = { mostrarDialogo = true })
                    }
                }
            }

            AnimatedVisibility(visible = estado.mensaje != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = estado.mensaje ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onCerrarMensaje) { Text("Entendido") }
                }
            }
        }
    }

    val cliente = estado.cliente
    if (mostrarDialogo && cliente != null) {
        DialogoPreferencias(
            cliente = cliente,
            onCancelar = { mostrarDialogo = false },
            onGuardar = { intereses, invitaciones ->
                onGuardarPreferencias(intereses, invitaciones)
                mostrarDialogo = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DatosCliente(cliente: Cliente, onEditar: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "${cliente.tipoNegocio} • ${cliente.tamanoNegocio}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Temas de interés:",
            style = MaterialTheme.typography.bodyMedium
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            cliente.listaIntereses.forEach { tema ->
                AssistChip(onClick = onEditar, label = { Text(tema) })
            }
        }
        Text(
            text = if (cliente.aceptaInvitaciones) "Recibe invitaciones a eventos: Sí" else "Recibe invitaciones a eventos: No",
            style = MaterialTheme.typography.bodyMedium
        )
        cliente.fechaRegistro?.let {
            Text(
                text = "Cliente desde: $it",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(onClick = onEditar, modifier = Modifier.fillMaxWidth()) {
            Text("Cambiar mis preferencias")
        }
    }
}

@Composable
private fun DialogoPreferencias(
    cliente: Cliente,
    onCancelar: () -> Unit,
    onGuardar: (List<String>, Boolean) -> Unit
) {
    var intereses by remember { mutableStateOf(cliente.listaIntereses) }
    var invitaciones by remember { mutableStateOf(cliente.aceptaInvitaciones) }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Mis preferencias") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                SelectorIntereses(
                    opciones = Opciones.temasContenido,
                    seleccionados = intereses,
                    onCambio = { tema ->
                        intereses = if (tema in intereses) intereses - tema else intereses + tema
                    },
                    error = if (intereses.isEmpty()) "Elige al menos un tema de interés" else null
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = invitaciones, onCheckedChange = { invitaciones = it })
                    Text("Recibir invitaciones a eventos")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onGuardar(intereses, invitaciones) },
                enabled = intereses.isNotEmpty()
            ) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) { Text("Cancelar") }
        }
    )
}

@Composable
fun AccesibilidadCard(
    textoGrande: Boolean,
    onCambiar: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Letra más grande",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Agranda los textos de toda la app para leer mejor.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Switch(checked = textoGrande, onCheckedChange = onCambiar)
        }
    }
}
