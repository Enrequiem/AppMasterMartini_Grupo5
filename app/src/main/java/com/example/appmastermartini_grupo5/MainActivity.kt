package com.example.appmastermartini_grupo5

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmastermartini_grupo5.navigation.AppNavigation
import com.example.appmastermartini_grupo5.ui.theme.AppMasterMartini_Grupo5Theme
import com.example.appmastermartini_grupo5.viewmodel.EstadoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val estadoViewModel: EstadoViewModel = viewModel()
            val esModoPro by estadoViewModel.esModoPro.collectAsState()
            val textoGrande by estadoViewModel.textoGrande.collectAsState()

            LaunchedEffect(esModoPro) {
                val estilo = if (esModoPro) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = estilo, navigationBarStyle = estilo)
            }

            AppMasterMartini_Grupo5Theme(modoPro = esModoPro, textoGrande = textoGrande) {
                AppNavigation(estadoViewModel = estadoViewModel)
            }
        }
    }
}
