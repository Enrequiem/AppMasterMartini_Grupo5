package com.example.appmastermartini_grupo5.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.appmastermartini_grupo5.data.model.Postre
import com.example.appmastermartini_grupo5.ui.screens.postres.ListaPostres
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PostresScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val fakePostres = listOf(
        Postre(id = "1", nombre = "Chocolate Brownie", imagenUrl = "", origen = "American"),
        Postre(id = "2", nombre = "Lemon Tart", imagenUrl = "", origen = "French")
    )

    @Test
    fun los_nombres_de_los_postres_deben_aparecer_en_pantalla() {
        composeRule.setContent {
            ListaPostres(postres = fakePostres, columnas = 1, onSeleccionarPostre = {})
        }

        composeRule.onNodeWithText("Chocolate Brownie").assertIsDisplayed()
        composeRule.onNodeWithText("Lemon Tart").assertIsDisplayed()
        composeRule.onNodeWithText("Origen: French").assertIsDisplayed()
    }

    @Test
    fun al_tocar_un_postre_se_envia_su_id() {
        var idSeleccionado = ""
        composeRule.setContent {
            ListaPostres(postres = fakePostres, columnas = 1, onSeleccionarPostre = { idSeleccionado = it })
        }

        composeRule.onNodeWithText("Lemon Tart").performClick()

        assertEquals("2", idSeleccionado)
    }

    @Test
    fun con_lista_vacia_se_muestra_un_mensaje() {
        composeRule.setContent {
            ListaPostres(postres = emptyList(), columnas = 1, onSeleccionarPostre = {})
        }

        composeRule.onNodeWithText("No se encontraron postres con ese nombre.").assertIsDisplayed()
    }
}
