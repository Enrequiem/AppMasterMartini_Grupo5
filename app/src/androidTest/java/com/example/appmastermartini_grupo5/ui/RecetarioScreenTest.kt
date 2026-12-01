package com.example.appmastermartini_grupo5.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.appmastermartini_grupo5.data.model.RecetaPersonal
import com.example.appmastermartini_grupo5.ui.screens.recetario.ListaRecetas
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class RecetarioScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val receta = RecetaPersonal(
        id = 1,
        nombre = "Brownie de la casa",
        categoria = "Chocolatería",
        ingredientes = "Chocolate, mantequilla, huevos",
        preparacion = "Mezclar y hornear",
        porciones = 8
    )

    @Test
    fun la_receta_guardada_debe_aparecer_en_la_lista() {
        composeRule.setContent {
            ListaRecetas(recetas = listOf(receta), onEditar = {}, onEliminar = {}, onFavorita = {})
        }

        composeRule.onNodeWithText("Brownie de la casa").assertIsDisplayed()
        composeRule.onNodeWithText("8 porciones").assertIsDisplayed()
    }

    @Test
    fun el_boton_eliminar_avisa_que_receta_se_quiere_borrar() {
        var recetaEliminada: RecetaPersonal? = null
        composeRule.setContent {
            ListaRecetas(recetas = listOf(receta), onEditar = {}, onEliminar = { recetaEliminada = it }, onFavorita = {})
        }

        composeRule.onNodeWithContentDescription("Eliminar receta").performClick()

        assertEquals(receta, recetaEliminada)
    }
}
