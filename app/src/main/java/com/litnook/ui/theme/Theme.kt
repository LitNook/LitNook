package com.litnook.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color


/**
 * Paletas de ambiente disponibles en LitNook.
 */
enum class PaletaAmbiente(
    val nombreVisible: String,
    val colorMuestra: Color,
    val colorAcento: Color,
    val esOscuraPorDefecto: Boolean = false
) {
    MINIMAL("Minimal", PrimarioCafe, FondoClaro),
    BOSQUE("Bosque", PrimarioBosque, SuperficieVarianteBosque),
    CIRUELA_BLANCO("Ciruela", PrimarioCiruela, SuperficieVarianteCiruela),
    VIOLET_DUSK("Violet Dusk", PrimarioMorado, FondoOscuro, esOscuraPorDefecto = true),
    VAMPIRO("Carmesí", PrimarioCarmesi, FondoVampiro, esOscuraPorDefecto = true),
    MEDIANOCHE("Medianoche", PrimarioMedianoche, FondoMedianoche, esOscuraPorDefecto = true)
}


private val EsquemaColoresOscuros = darkColorScheme(
    primary = PrimarioMorado,
    onPrimary = SobrePrimarioMorado,
    secondary = SecundarioRosaEmpolvado,
    onSecondary = FondoOscuro,
    tertiary = AcentoSolCalido,
    background = FondoOscuro,
    onBackground = TextoPrincipalOscuro,
    surface = SuperficieOscura,
    onSurface = TextoPrincipalOscuro,
    surfaceVariant = SuperficieVarianteOsura,
    onSurfaceVariant = TextoSecundarioOscuro,
    outline = BordeOscuro,
    error = ErrorOscuro
)

private val EsquemaColoresClaros = lightColorScheme(
    primary = PrimarioCafe,
    onPrimary = SobrePrimarioCafe,
    secondary = SecundarioTopo,
    onSecondary = SuperficieClara,
    tertiary = PrimarioCafe,
    background = FondoClaro,
    onBackground = TextoPrincipalClaro,
    surface = SuperficieClara,
    onSurface = TextoPrincipalClaro,
    surfaceVariant = SuperficieVarianteClara,
    onSurfaceVariant = TextoSecundarioClaro,
    outline = BordeClaro,
    error = ErrorClaro
)

private val EsquemaBosque = lightColorScheme(
    primary = PrimarioBosque,
    onPrimary = SobrePrimarioBosque,
    secondary = SecundarioBosque,
    onSecondary = SuperficieBosque,
    tertiary = PrimarioBosque,
    background = FondoBosque,
    onBackground = TextoPrincipalBosque,
    surface = SuperficieBosque,
    onSurface = TextoPrincipalBosque,
    surfaceVariant = SuperficieVarianteBosque,
    onSurfaceVariant = TextoSecundarioBosque,
    outline = BordeBosque,
    error = ErrorClaro
)

private val EsquemaCiruelaBlanco = lightColorScheme(
    primary = PrimarioCiruela,
    onPrimary = SobrePrimarioCiruela,
    secondary = SecundarioMauve,
    onSecondary = SuperficieBlancaPapel,
    tertiary = PrimarioCiruela,
    background = FondoBlancoPuro,
    onBackground = TextoPrincipalElderberry,
    surface = SuperficieBlancaPapel,
    onSurface = TextoPrincipalElderberry,
    surfaceVariant = SuperficieVarianteCiruela,
    onSurfaceVariant = TextoSecundarioMauve,
    outline = BordeCiruelaSuave,
    error = ErrorClaro
)

private val EsquemaMedianoche = darkColorScheme(
    primary = PrimarioMedianoche,
    onPrimary = SobrePrimarioMedianoche,
    secondary = SecundarioMedianoche,
    onSecondary = FondoMedianoche,
    tertiary = AcentoLunaMedianoche,
    background = FondoMedianoche,
    onBackground = TextoPrincipalMedianoche,
    surface = SuperficieMedianoche,
    onSurface = TextoPrincipalMedianoche,
    surfaceVariant = SuperficieVarianteMedianoche,
    onSurfaceVariant = TextoSecundarioMedianoche,
    outline = BordeMedianoche,
    error = ErrorOscuro
)
private val EsquemaVampiro = darkColorScheme(
    primary = PrimarioCarmesi,
    onPrimary = SobrePrimarioCarmesi,
    secondary = SecundarioPlataLunar,
    onSecondary = FondoVampiro,
    tertiary = AcentoPlataVampiro,
    background = FondoVampiro,
    onBackground = TextoPrincipalVampiro,
    surface = SuperficieVampiro,
    onSurface = TextoPrincipalVampiro,
    surfaceVariant = SuperficieVarianteVampiro,
    onSurfaceVariant = TextoSecundarioVampiro,
    outline = BordeVampiro,
    error = ErrorOscuro
)


@Composable
fun LitNookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    paleta: PaletaAmbiente = if (darkTheme) PaletaAmbiente.VIOLET_DUSK else PaletaAmbiente.MINIMAL,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when (paleta) {
        PaletaAmbiente.MINIMAL -> EsquemaColoresClaros
        PaletaAmbiente.BOSQUE -> EsquemaBosque
        PaletaAmbiente.CIRUELA_BLANCO -> EsquemaCiruelaBlanco
        PaletaAmbiente.VIOLET_DUSK -> EsquemaColoresOscuros
        PaletaAmbiente.MEDIANOCHE -> EsquemaMedianoche
        PaletaAmbiente.VAMPIRO -> EsquemaVampiro


    }
    val view = LocalView.current
    if (!view.isInEditMode){
        SideEffect {
            val window = (view.context as Activity).window
            // false = iconos blancos (para fondo oscuro), true = iconos negros (para fondo claro)
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}