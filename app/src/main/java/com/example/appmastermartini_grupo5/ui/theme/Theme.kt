package com.example.appmastermartini_grupo5.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

private val ClaroColorScheme = lightColorScheme(
    primary = VerdeMartini,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeOscuro,
    secondary = DoradoMartini,
    onSecondary = Color.Black,
    secondaryContainer = DoradoClaro,
    onSecondaryContainer = DoradoOscuro,
    tertiary = VerdeMartini,
    onTertiary = Color.White,
    background = FondoMartini,
    onBackground = TextoMartini,
    surface = Color.White,
    onSurface = TextoMartini,
    surfaceVariant = VerdeSuave,
    onSurfaceVariant = TextoSecundario,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = VerdeSuave,
    surfaceContainerHighest = VerdeSuave,
    outline = BordeGris,
    error = RojoError
)

private val ProColorScheme = darkColorScheme(
    primary = DoradoMartini,
    onPrimary = Color.Black,
    primaryContainer = DoradoOscuro,
    onPrimaryContainer = DoradoClaro,
    secondary = VerdeClaro,
    onSecondary = VerdeOscuro,
    secondaryContainer = SuperficiePro,
    onSecondaryContainer = TextoPro,
    tertiary = BarraPro,
    onTertiary = DoradoMartini,
    background = FondoPro,
    onBackground = TextoPro,
    surface = TarjetaPro,
    onSurface = TextoPro,
    surfaceVariant = SuperficiePro,
    onSurfaceVariant = TextoGrisPro,
    surfaceContainerLowest = FondoPro,
    surfaceContainerLow = TarjetaPro,
    surfaceContainer = BarraPro,
    surfaceContainerHigh = SuperficiePro,
    surfaceContainerHighest = SuperficiePro,
    outline = TextoGrisPro,
    error = RojoErrorPro
)

@Composable
fun AppMasterMartini_Grupo5Theme(
    modoPro: Boolean = false,
    textoGrande: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (modoPro) ProColorScheme else ClaroColorScheme
    val densidad = LocalDensity.current
    val escala = if (textoGrande) 1.3f else 1f

    CompositionLocalProvider(
        LocalDensity provides Density(densidad.density, densidad.fontScale * escala)
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
