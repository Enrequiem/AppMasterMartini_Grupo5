package com.example.appmastermartini_grupo5.ui.screens.recetario

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.data.model.Opciones
import com.example.appmastermartini_grupo5.ui.components.BarraSuperior
import com.example.appmastermartini_grupo5.ui.components.CampoSelector
import com.example.appmastermartini_grupo5.ui.components.CampoTexto
import com.example.appmastermartini_grupo5.viewmodel.RecetarioViewModel

@Composable
fun RecetaFormScreen(
    recetaId: Int,
    viewModel: RecetarioViewModel,
    onVolver: () -> Unit
) {
    val formState by viewModel.formState.collectAsState()
    val categorias = Opciones.temasContenido + listOf("Postre internacional", "Otra")

    LaunchedEffect(recetaId) {
        if (recetaId == 0) viewModel.nuevaReceta() else viewModel.cargarReceta(recetaId)
    }

    LaunchedEffect(formState.guardadoExitoso) {
        if (formState.guardadoExitoso) {
            viewModel.limpiarGuardado()
            onVolver()
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = if (formState.esEdicion) "Editar receta" else "Nueva receta",
                onVolver = onVolver
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CampoTexto(
                valor = formState.nombre,
                onValorChange = viewModel::onNombreChange,
                etiqueta = "Nombre de la receta",
                icono = Icons.Default.Create,
                error = formState.errorNombre
            )

            CampoSelector(
                valor = formState.categoria,
                opciones = categorias,
                etiqueta = "Categoría",
                icono = Icons.AutoMirrored.Filled.List,
                onSeleccion = viewModel::onCategoriaChange
            )

            CampoTexto(
                valor = formState.ingredientes,
                onValorChange = viewModel::onIngredientesChange,
                etiqueta = "Ingredientes (uno por línea)",
                icono = Icons.Default.ShoppingCart,
                error = formState.errorIngredientes,
                lineasMinimas = 3
            )

            CampoTexto(
                valor = formState.preparacion,
                onValorChange = viewModel::onPreparacionChange,
                etiqueta = "Preparación",
                icono = Icons.Default.Edit,
                error = formState.errorPreparacion,
                lineasMinimas = 4
            )

            CampoTexto(
                valor = formState.porciones,
                onValorChange = viewModel::onPorcionesChange,
                etiqueta = "Porciones",
                icono = Icons.Default.Person,
                error = formState.errorPorciones,
                tipoTeclado = KeyboardType.Number
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.onFavoritaChange(!formState.favorita) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = formState.favorita,
                    onCheckedChange = viewModel::onFavoritaChange
                )
                Text("Marcar como favorita", style = MaterialTheme.typography.bodyLarge)
            }

            Button(
                onClick = { viewModel.guardarReceta() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = if (formState.esEdicion) "Guardar cambios" else "Guardar receta",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
