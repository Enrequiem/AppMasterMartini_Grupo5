package com.example.appmastermartini_grupo5.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.appmastermartini_grupo5.data.model.Producto
import com.example.appmastermartini_grupo5.ui.screens.productos.ListaProductos
import org.junit.Rule
import org.junit.Test

class ProductosScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val fakeProductos = listOf(
        Producto(1, "Cobertura Ariba Amarga 72%", "Chocolatería", "Para templado", "Caja 5 kg", 54990, 40)
    )

    @Test
    fun el_producto_y_su_precio_deben_aparecer_en_pantalla() {
        composeRule.setContent {
            ListaProductos(productos = fakeProductos, esModoPro = false, columnas = 1)
        }

        composeRule.onNodeWithText("Cobertura Ariba Amarga 72%").assertIsDisplayed()
        composeRule.onNodeWithText("$54.990").assertIsDisplayed()
    }

    @Test
    fun en_modo_pro_se_muestra_el_precio_con_descuento() {
        composeRule.setContent {
            ListaProductos(productos = fakeProductos, esModoPro = true, columnas = 1)
        }

        composeRule.onNodeWithText("$49.491").assertIsDisplayed()
    }
}
