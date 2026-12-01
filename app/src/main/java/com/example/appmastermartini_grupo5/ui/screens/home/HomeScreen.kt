package com.example.appmastermartini_grupo5.ui.screens.home

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appmastermartini_grupo5.R
import com.example.appmastermartini_grupo5.data.model.Curso
import com.example.appmastermartini_grupo5.ui.components.ImagenInteligente
import kotlinx.coroutines.delay

private val banners = listOf(
    R.drawable.banner_chocolates,
    R.drawable.banner_cremas,
    R.drawable.banner_bolleria
)

@Composable
fun HomeScreen(
    cursos: List<Curso>,
    intereses: List<String>,
    esModoPro: Boolean,
    sesionIniciada: Boolean,
    estaRegistrado: Boolean,
    nombreContacto: String,
    nombreNegocio: String,
    imagenPerfil: Uri?,
    columnas: Int,
    onIrARegistro: () -> Unit,
    onIrACuenta: () -> Unit,
    onSeleccionarCurso: (String) -> Unit
) {
    var categoriaSeleccionada by rememberSaveable { mutableStateOf("Todos") }
    val categorias = listOf("Todos") + cursos.map { it.categoria }.distinct()

    val cursosOrdenados = cursos.sortedByDescending { it.categoria in intereses }
    val cursosFiltrados = if (categoriaSeleccionada == "Todos") cursosOrdenados
    else cursosOrdenados.filter { it.categoria == categoriaSeleccionada }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columnas),
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            EncabezadoMarca(esModoPro = esModoPro)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Saludo(
                sesionIniciada = sesionIniciada,
                nombreContacto = nombreContacto,
                nombreNegocio = nombreNegocio,
                imagenPerfil = imagenPerfil,
                onIrACuenta = onIrACuenta
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            CarruselBanners()
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Button(
                onClick = onIrARegistro,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(56.dp),
                shape = RoundedCornerShape(28.dp)
            ) {
                Text(
                    text = if (estaRegistrado) "Ver y actualizar mis datos" else "Registrar mi negocio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(modifier = Modifier.padding(top = 8.dp)) {
                Text(
                    text = "Cursos y videos técnicos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = "Elige un tema para ver el video y sus puntos clave.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categorias) { categoria ->
                        FilterChip(
                            selected = categoria == categoriaSeleccionada,
                            onClick = { categoriaSeleccionada = categoria },
                            label = { Text(categoria) }
                        )
                    }
                }
            }
        }

        items(cursosFiltrados, key = { it.id }) { curso ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                CursoCard(
                    curso = curso,
                    recomendado = curso.categoria in intereses,
                    onClick = { onSeleccionarCurso(curso.id) }
                )
            }
        }
    }
}

@Composable
private fun EncabezadoMarca(esModoPro: Boolean) {
    Surface(
        color = if (esModoPro) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_master_martini),
                    contentDescription = "Logo Master Martini",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .height(64.dp)
                        .aspectRatio(180f / 110f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Insumos italianos de primera calidad",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (esModoPro) {
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "MODO PRO",
                            color = MaterialTheme.colorScheme.onPrimary,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Saludo(
    sesionIniciada: Boolean,
    nombreContacto: String,
    nombreNegocio: String,
    imagenPerfil: Uri?,
    onIrACuenta: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (sesionIniciada) {
            ImagenInteligente(imagenUri = imagenPerfil, tamano = 52.dp)
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (sesionIniciada) "Hola, ${nombreContacto.ifBlank { "chef" }}" else "Bienvenido",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (sesionIniciada) nombreNegocio else "Cursos, recetas y productos para tu negocio",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (!sesionIniciada) {
            OutlinedButton(onClick = onIrACuenta) {
                Text("Ingresar")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CarruselBanners() {
    val estadoPager = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(estadoPager) {
        while (true) {
            delay(4000)
            estadoPager.animateScrollToPage((estadoPager.currentPage + 1) % banners.size)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = estadoPager,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp
        ) { pagina ->
            Image(
                painter = painterResource(id = banners[pagina]),
                contentDescription = "Banner Master Martini",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(800f / 500f)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
        Row(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(banners.size) { indice ->
                val seleccionado = estadoPager.currentPage == indice
                val ancho by animateDpAsState(
                    targetValue = if (seleccionado) 22.dp else 8.dp,
                    label = "AnchoIndicador"
                )
                val color by animateColorAsState(
                    targetValue = if (seleccionado) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outline,
                    label = "ColorIndicador"
                )
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .width(ancho)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
private fun CursoCard(
    curso: Curso,
    recomendado: Boolean,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = curso.categoria,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                if (recomendado) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "Para ti",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = curso.titulo,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = curso.descripcionCorta,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClick,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.align(Alignment.End)
            ) {
                Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ver video")
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
