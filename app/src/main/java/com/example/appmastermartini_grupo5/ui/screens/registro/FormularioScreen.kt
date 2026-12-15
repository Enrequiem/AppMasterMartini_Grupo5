package com.example.appmastermartini_grupo5.ui.screens.registro

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.Opciones
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.ui.components.CampoSelector
import com.example.appmastermartini_grupo5.ui.components.CampoTexto
import com.example.appmastermartini_grupo5.ui.components.SelectorIntereses
import com.example.appmastermartini_grupo5.ui.theme.VerdeExito
import com.example.appmastermartini_grupo5.viewmodel.FormularioViewModel

@Composable
fun FormularioScreen(
    viewModel: FormularioViewModel,
    onIrACuenta: () -> Unit,
    onVolver: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarDatosGuardados()
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = if (uiState.esEdicion) "Mis datos" else "Registro de cliente",
                subtitulo = "Master Martini Chile",
                onVolver = onVolver
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (uiState.esEdicion) {
                    "Revisa y actualiza los datos de tu negocio."
                } else {
                    "Completa tus datos para recibir cursos, recetas e invitaciones según tus intereses."
                },
                style = MaterialTheme.typography.bodyLarge
            )

            SeccionFormulario(titulo = "Datos del negocio") {
                CampoTexto(
                    valor = uiState.nombreNegocio,
                    onValorChange = viewModel::onNombreNegocioChange,
                    etiqueta = "Nombre del negocio",
                    icono = Icons.Default.Home,
                    error = uiState.errorNombreNegocio
                )
                CampoTexto(
                    valor = uiState.rutEmpresa,
                    onValorChange = viewModel::onRutChange,
                    etiqueta = "RUT de la empresa",
                    icono = Icons.Default.AccountBox,
                    error = uiState.errorRut,
                    textoAyuda = "Ej: 76.123.456-0",
                    tipoTeclado = KeyboardType.Ascii
                )
                CampoSelector(
                    valor = uiState.tipoNegocio,
                    opciones = Opciones.tiposNegocio,
                    etiqueta = "Tipo de negocio",
                    icono = Icons.Default.Info,
                    onSeleccion = viewModel::onTipoNegocioChange,
                    error = uiState.errorTipoNegocio
                )
                Text(
                    text = "Tamaño del negocio",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Opciones.tamanosNegocio.forEach { tamano ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = uiState.tamanoNegocio == tamano,
                                onClick = { viewModel.onTamanoNegocioChange(tamano) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.tamanoNegocio == tamano,
                            onClick = null
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = tamano, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                MensajeErrorCampo(error = uiState.errorTamanoNegocio)
                CampoTexto(
                    valor = uiState.direccion,
                    onValorChange = viewModel::onDireccionChange,
                    etiqueta = "Dirección del negocio",
                    icono = Icons.Default.LocationOn,
                    error = uiState.errorDireccion,
                    textoAyuda = "Calle, número y comuna"
                )
            }

            SeccionFormulario(titulo = "Datos de contacto") {
                CampoTexto(
                    valor = uiState.nombreContacto,
                    onValorChange = viewModel::onNombreContactoChange,
                    etiqueta = "Nombre de contacto",
                    icono = Icons.Default.Person,
                    error = uiState.errorNombreContacto
                )
                CampoTexto(
                    valor = uiState.correo,
                    onValorChange = viewModel::onCorreoChange,
                    etiqueta = "Correo electrónico",
                    icono = Icons.Default.Email,
                    error = uiState.errorCorreo,
                    textoAyuda = if (uiState.esEdicion) "El correo identifica tu cuenta y no se puede cambiar" else null,
                    tipoTeclado = KeyboardType.Email,
                    habilitado = !uiState.esEdicion
                )
                CampoTexto(
                    valor = uiState.telefono,
                    onValorChange = viewModel::onTelefonoChange,
                    etiqueta = "Teléfono",
                    icono = Icons.Default.Phone,
                    error = uiState.errorTelefono,
                    textoAyuda = "Ej: +56912345678",
                    tipoTeclado = KeyboardType.Phone
                )
            }

            SeccionFormulario(titulo = "¿Qué contenidos te interesan?") {
                SelectorIntereses(
                    opciones = Opciones.temasContenido,
                    seleccionados = uiState.intereses,
                    onCambio = viewModel::onInteresChange,
                    error = uiState.errorIntereses
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onAceptaInvitacionesChange(!uiState.aceptaInvitaciones) },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = uiState.aceptaInvitaciones,
                        onCheckedChange = viewModel::onAceptaInvitacionesChange
                    )
                    Text(
                        text = "Quiero recibir invitaciones a eventos y novedades",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            SeccionFormulario(titulo = "Datos de acceso") {
                CampoTexto(
                    valor = uiState.password,
                    onValorChange = viewModel::onPasswordChange,
                    etiqueta = "Contraseña (mínimo 6 caracteres)",
                    icono = Icons.Default.Lock,
                    error = uiState.errorPassword,
                    tipoTeclado = KeyboardType.Password,
                    esPassword = true
                )
                CampoTexto(
                    valor = uiState.confirmarPassword,
                    onValorChange = viewModel::onConfirmarPasswordChange,
                    etiqueta = "Repetir contraseña",
                    icono = Icons.Default.Lock,
                    error = uiState.errorConfirmarPassword,
                    tipoTeclado = KeyboardType.Password,
                    esPassword = true
                )
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.onEsCuentaProChange(!uiState.esCuentaPro) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (uiState.esCuentaPro) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = uiState.esCuentaPro,
                        onCheckedChange = viewModel::onEsCuentaProChange
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Cuenta PRO",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (uiState.esCuentaPro) {
                                "Tendrás acceso al Modo Pro y a precios preferentes."
                            } else {
                                "Cuenta Básica con acceso a todos los contenidos."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            AnimatedVisibility(visible = uiState.tieneErrores) {
                Text(
                    text = "Revisa los campos marcados en rojo.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Button(
                onClick = { viewModel.registrarCliente() },
                enabled = !uiState.guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (uiState.guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = if (uiState.esEdicion) "Guardar cambios" else "Registrar mi negocio",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            AnimatedVisibility(
                visible = uiState.registroExitoso,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
            ) {
                ResultadoRegistro(
                    sincronizado = uiState.sincronizadoConServidor,
                    mensajeServidor = uiState.mensajeServidor,
                    onIrACuenta = onIrACuenta
                )
            }
        }
    }
}

@Composable
private fun SeccionFormulario(
    titulo: String,
    contenido: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            contenido()
        }
    }
}

@Composable
private fun MensajeErrorCampo(error: String?) {
    AnimatedVisibility(visible = error != null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = error ?: "",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun ResultadoRegistro(
    sincronizado: Boolean,
    mensajeServidor: String?,
    onIrACuenta: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = if (sincronizado) Icons.Default.CheckCircle else Icons.Default.Info,
                contentDescription = null,
                tint = if (sincronizado) VerdeExito else MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(40.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "¡Datos guardados!",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            if (mensajeServidor != null) {
                Text(
                    text = mensajeServidor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = onIrACuenta) {
                Text("Ir a Mi cuenta")
            }
        }
    }
}
