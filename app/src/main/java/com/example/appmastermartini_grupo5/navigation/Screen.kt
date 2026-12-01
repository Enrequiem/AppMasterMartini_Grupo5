package com.example.appmastermartini_grupo5.navigation

sealed class Screen(val route: String) {

    data object Home : Screen("home")
    data object Postres : Screen("postres")
    data object Recetario : Screen("recetario")
    data object Productos : Screen("productos")
    data object Cuenta : Screen("cuenta")

    data object Registro : Screen("registro")
    data object Perfil : Screen("perfil")

    data object DetalleCurso : Screen("detalle_curso/{cursoId}") {
        fun crearRuta(cursoId: String) = "detalle_curso/$cursoId"
    }

    data object DetallePostre : Screen("detalle_postre/{postreId}") {
        fun crearRuta(postreId: String) = "detalle_postre/$postreId"
    }

    data object RecetaForm : Screen("receta_form/{recetaId}") {
        fun crearRuta(recetaId: Int = 0) = "receta_form/$recetaId"
    }
}
