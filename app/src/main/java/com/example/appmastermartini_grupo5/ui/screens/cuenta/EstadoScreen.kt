package com.example.appmastermartini_grupo5.ui.screens.cuenta

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.UsuarioRegistrado
import com.example.appmastermartini_grupo5.ui.components.CampoTexto
import com.example.appmastermartini_grupo5.ui.components.ImagenInteligente
import com.example.appmastermartini_grupo5.viewmodel.ClienteViewModel
import com.example.appmastermartini_grupo5.viewmodel.EstadoViewModel

@Composable
fun EstadoScreen(
    viewModel: EstadoViewModel,
    clienteViewModel: ClienteViewModel,
    imagenPerfil: Uri?,
    onIrARegistro: () -> Unit,
    onIrAPerfil: () -> Unit
) {
    val esModoPro by viewModel.esModoPro.collectAsState()
    val sesionIniciada by viewModel.sesionIniciada.collectAsState()
    val usuario by viewModel.usuarioRegistrado.collectAsState()
    val errorLogin by viewModel.mensajeErrorLogin.collectAsState()
    val textoGrande by viewModel.textoGrande.collectAsState()
    val clienteState by clienteViewModel.uiState.collectAsState()

    LaunchedEffect(sesionIniciada, usuario.correo) {
        if (sesionIniciada) {
            clienteViewModel.cargarPerfil(usuario.correo)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (esModoPro) "Panel Pro" else "Mi cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (sesionIniciada) "Sesión iniciada: ${usuario.nombreNegocio}" else "Ingresa con tu cuenta registrada",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = if (sesionIniciada && usuario.esCuentaPro) Icons.Default.Star else Icons.Default.Lock,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp)
            )
        }

        if (!sesionIniciada) {
            FormularioLogin(
                estaRegistrado = usuario.estaRegistrado,
                errorLogin = errorLogin,
                onIngresar = { correo, password -> viewModel.iniciarSesion(correo, password) },
                onEscribir = { viewModel.limpiarError() },
                onIrARegistro = onIrARegistro
            )
        } else {
            TarjetaCuenta(
                usuario = usuario,
                imagenPerfil = imagenPerfil,
                esModoPro = esModoPro,
                onCambiarModoPro = { viewModel.alternarModoPro(it) },
                onIrARegistro = onIrARegistro,
                onIrAPerfil = onIrAPerfil
            )

            AnimatedVisibility(
                visible = esModoPro && usuario.esCuentaPro,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                BeneficiosPro(usuario = usuario)
            }

            DatosServidorCard(
                estado = clienteState,
                datosCompletos = usuario.rutEmpresa.isNotBlank() && usuario.tipoNegocio.isNotBlank() &&
                        usuario.tamanoNegocio.isNotBlank() && usuario.direccion.isNotBlank() &&
                        usuario.intereses.isNotEmpty(),
                onCompletarDatos = onIrARegistro,
                onReintentar = { clienteViewModel.cargarPerfil(usuario.correo) },
                onEnviarDatos = { clienteViewModel.enviarDatos(usuario) },
                onGuardarPreferencias = { intereses, invitaciones ->
                    clienteViewModel.actualizarIntereses(intereses, invitaciones) {
                        viewModel.actualizarIntereses(intereses, invitaciones)
                    }
                },
                onCerrarMensaje = { clienteViewModel.limpiarMensaje() }
            )
        }

        AccesibilidadCard(
            textoGrande = textoGrande,
            onCambiar = { viewModel.cambiarTextoGrande(it) }
        )

        if (sesionIniciada) {
            OutlinedButton(
                onClick = { viewModel.cerrarSesion() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Text(text = "Cerrar sesión", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FormularioLogin(
    estaRegistrado: Boolean,
    errorLogin: String?,
    onIngresar: (String, String) -> Unit,
    onEscribir: () -> Unit,
    onIrARegistro: () -> Unit
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .animateContentSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Iniciar sesión",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (!estaRegistrado) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Todavía no hay una cuenta en este teléfono.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            CampoTexto(
                valor = correo,
                onValorChange = {
                    correo = it
                    onEscribir()
                },
                etiqueta = "Correo electrónico",
                icono = Icons.Default.Email,
                tipoTeclado = KeyboardType.Email
            )
            CampoTexto(
                valor = password,
                onValorChange = {
                    password = it
                    onEscribir()
                },
                etiqueta = "Contraseña",
                icono = Icons.Default.Lock,
                tipoTeclado = KeyboardType.Password,
                esPassword = true
            )

            AnimatedVisibility(visible = errorLogin != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = errorLogin ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Button(
                onClick = { onIngresar(correo, password) },
                enabled = correo.isNotBlank() && password.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "Ingresar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            TextButton(
                onClick = onIrARegistro,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("¿No tienes cuenta? Registra tu negocio")
            }
        }
    }
}

@Composable
private fun TarjetaCuenta(
    usuario: UsuarioRegistrado,
    imagenPerfil: Uri?,
    esModoPro: Boolean,
    onCambiarModoPro: (Boolean) -> Unit,
    onIrARegistro: () -> Unit,
    onIrAPerfil: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (esModoPro) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ImagenInteligente(imagenUri = imagenPerfil, tamano = 72.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = usuario.nombreNegocio,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = usuario.nombreContacto,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = usuario.correo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        color = if (usuario.esCuentaPro) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (usuario.esCuentaPro) "CUENTA PRO" else "CUENTA BÁSICA",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (usuario.esCuentaPro) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onIrAPerfil, modifier = Modifier.weight(1f)) {
                    Text(if (imagenPerfil == null) "Agregar foto" else "Cambiar foto")
                }
                OutlinedButton(onClick = onIrARegistro, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mis datos")
                }
            }

            HorizontalDivider()

            if (usuario.esCuentaPro) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Pro",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (esModoPro) "Activo: tema oscuro con detalles dorados y precios preferentes."
                            else "Actívalo para cambiar el diseño de toda la app.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(checked = esModoPro, onCheckedChange = onCambiarModoPro)
                }
            } else {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tu cuenta es Básica. Si quieres el Modo Pro, marca la opción Cuenta PRO en Mis datos.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun BeneficiosPro(usuario: UsuarioRegistrado) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Beneficios Pro • ${usuario.nombreNegocio}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            listOf(
                "10% de descuento en el catálogo de productos",
                "Diseño Pro en todas las pantallas",
                "Atención directa con asesores Master Martini"
            ).forEach { beneficio ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = beneficio, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
