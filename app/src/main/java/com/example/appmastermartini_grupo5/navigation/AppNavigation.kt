package com.example.appmastermartini_grupo5.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appmastermartini_grupo5.repository.CatalogoRepository
import com.example.appmastermartini_grupo5.ui.screens.cuenta.EstadoScreen
import com.example.appmastermartini_grupo5.ui.screens.curso.DetalleCursoScreen
import com.example.appmastermartini_grupo5.ui.screens.home.HomeScreen
import com.example.appmastermartini_grupo5.ui.screens.perfil.PerfilScreen
import com.example.appmastermartini_grupo5.ui.screens.postres.PostreDetalleScreen
import com.example.appmastermartini_grupo5.ui.screens.postres.PostresScreen
import com.example.appmastermartini_grupo5.ui.screens.productos.ProductosScreen
import com.example.appmastermartini_grupo5.ui.screens.recetario.RecetaFormScreen
import com.example.appmastermartini_grupo5.ui.screens.recetario.RecetarioScreen
import com.example.appmastermartini_grupo5.ui.screens.registro.FormularioScreen
import com.example.appmastermartini_grupo5.ui.utils.obtenerWindowSizeClass
import com.example.appmastermartini_grupo5.viewmodel.ClienteViewModel
import com.example.appmastermartini_grupo5.viewmodel.EstadoViewModel
import com.example.appmastermartini_grupo5.viewmodel.FormularioViewModel
import com.example.appmastermartini_grupo5.viewmodel.PerfilViewModel
import com.example.appmastermartini_grupo5.viewmodel.PostreViewModel
import com.example.appmastermartini_grupo5.viewmodel.ProductoViewModel
import com.example.appmastermartini_grupo5.viewmodel.RecetarioViewModel

private data class ItemBarraInferior(
    val screen: Screen,
    val titulo: String,
    val icono: ImageVector
)

private val itemsBarraInferior = listOf(
    ItemBarraInferior(Screen.Home, "Inicio", Icons.Default.Home),
    ItemBarraInferior(Screen.Postres, "Postres", Icons.Default.Search),
    ItemBarraInferior(Screen.Recetario, "Recetario", Icons.AutoMirrored.Filled.List),
    ItemBarraInferior(Screen.Productos, "Productos", Icons.Default.ShoppingCart),
    ItemBarraInferior(Screen.Cuenta, "Cuenta", Icons.Default.AccountCircle)
)

private fun pestanaDeRuta(ruta: String?): String? {
    return when {
        ruta == null -> null
        ruta.startsWith("detalle_curso") -> Screen.Home.route
        ruta.startsWith("detalle_postre") -> Screen.Postres.route
        ruta.startsWith("receta_form") -> Screen.Recetario.route
        ruta == Screen.Registro.route || ruta == Screen.Perfil.route -> Screen.Cuenta.route
        else -> ruta
    }
}

private fun NavHostController.navegarAPestana(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation(
    estadoViewModel: EstadoViewModel,
    formularioViewModel: FormularioViewModel = viewModel(),
    perfilViewModel: PerfilViewModel = viewModel(),
    recetarioViewModel: RecetarioViewModel = viewModel(),
    postreViewModel: PostreViewModel = viewModel(),
    productoViewModel: ProductoViewModel = viewModel(),
    clienteViewModel: ClienteViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val pestanaActual = pestanaDeRuta(navBackStackEntry?.destination?.route)

    val esModoPro by estadoViewModel.esModoPro.collectAsState()
    val sesionIniciada by estadoViewModel.sesionIniciada.collectAsState()
    val usuario by estadoViewModel.usuarioRegistrado.collectAsState()
    val imagenPerfil by perfilViewModel.imagenUri.collectAsState()
    val repository = remember { CatalogoRepository() }

    val windowSizeClass = obtenerWindowSizeClass()
    val columnas = if (windowSizeClass.widthSizeClass == WindowWidthSizeClass.Compact) 1 else 2

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
                itemsBarraInferior.forEach { item ->
                    NavigationBarItem(
                        selected = pestanaActual == item.screen.route,
                        onClick = { navController.navegarAPestana(item.screen.route) },
                        icon = { Icon(item.icono, contentDescription = item.titulo) },
                        label = { Text(item.titulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val paddingInferior = PaddingValues(bottom = innerPadding.calculateBottomPadding())

        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            enterTransition = { fadeIn(animationSpec = tween(300)) },
            exitTransition = { fadeOut(animationSpec = tween(200)) },
            modifier = Modifier
                .padding(paddingInferior)
                .consumeWindowInsets(paddingInferior)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    cursos = repository.obtenerCursos(),
                    intereses = if (sesionIniciada) usuario.intereses else emptyList(),
                    esModoPro = esModoPro,
                    sesionIniciada = sesionIniciada,
                    estaRegistrado = usuario.estaRegistrado,
                    nombreContacto = usuario.nombreContacto,
                    nombreNegocio = usuario.nombreNegocio,
                    imagenPerfil = imagenPerfil,
                    columnas = columnas,
                    onIrARegistro = { navController.navigate(Screen.Registro.route) },
                    onIrACuenta = { navController.navegarAPestana(Screen.Cuenta.route) },
                    onSeleccionarCurso = { cursoId ->
                        navController.navigate(Screen.DetalleCurso.crearRuta(cursoId))
                    }
                )
            }

            composable(
                route = Screen.DetalleCurso.route,
                arguments = listOf(navArgument("cursoId") { type = NavType.StringType })
            ) { backStackEntry ->
                val cursoId = backStackEntry.arguments?.getString("cursoId") ?: ""
                val curso = repository.obtenerCursoPorId(cursoId) ?: repository.obtenerCursos().first()

                DetalleCursoScreen(
                    curso = curso,
                    onVolver = { navController.popBackStack() },
                    onVerProductos = { categoria ->
                        productoViewModel.seleccionarCategoria(categoria)
                        navController.navegarAPestana(Screen.Productos.route)
                    }
                )
            }

            composable(Screen.Postres.route) {
                PostresScreen(
                    viewModel = postreViewModel,
                    columnas = columnas,
                    onSeleccionarPostre = { postreId ->
                        navController.navigate(Screen.DetallePostre.crearRuta(postreId))
                    }
                )
            }

            composable(
                route = Screen.DetallePostre.route,
                arguments = listOf(navArgument("postreId") { type = NavType.StringType })
            ) { backStackEntry ->
                PostreDetalleScreen(
                    postreId = backStackEntry.arguments?.getString("postreId") ?: "",
                    postreViewModel = postreViewModel,
                    recetarioViewModel = recetarioViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Screen.Recetario.route) {
                RecetarioScreen(
                    viewModel = recetarioViewModel,
                    onNuevaReceta = { navController.navigate(Screen.RecetaForm.crearRuta()) },
                    onEditarReceta = { id -> navController.navigate(Screen.RecetaForm.crearRuta(id)) }
                )
            }

            composable(
                route = Screen.RecetaForm.route,
                arguments = listOf(navArgument("recetaId") { type = NavType.IntType })
            ) { backStackEntry ->
                RecetaFormScreen(
                    recetaId = backStackEntry.arguments?.getInt("recetaId") ?: 0,
                    viewModel = recetarioViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Screen.Productos.route) {
                ProductosScreen(
                    viewModel = productoViewModel,
                    esModoPro = esModoPro,
                    columnas = columnas
                )
            }

            composable(Screen.Cuenta.route) {
                EstadoScreen(
                    viewModel = estadoViewModel,
                    clienteViewModel = clienteViewModel,
                    imagenPerfil = imagenPerfil,
                    onIrARegistro = { navController.navigate(Screen.Registro.route) },
                    onIrAPerfil = { navController.navigate(Screen.Perfil.route) }
                )
            }

            composable(Screen.Registro.route) {
                FormularioScreen(
                    viewModel = formularioViewModel,
                    onIrACuenta = { navController.navegarAPestana(Screen.Cuenta.route) },
                    onVolver = { navController.popBackStack() }
                )
            }

            composable(Screen.Perfil.route) {
                PerfilScreen(
                    viewModel = perfilViewModel,
                    onVolver = { navController.popBackStack() }
                )
            }
        }
    }
}
