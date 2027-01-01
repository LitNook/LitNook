package com.litnook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.lifecycleScope
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager
import com.litnook.data.local.DatosDemo
import com.litnook.data.local.LitNookDatabase
import com.litnook.ui.navigation.NavegacionApp
import com.litnook.ui.theme.LitNookTheme
import kotlinx.coroutines.launch
import com.litnook.ui.theme.PaletaAmbiente

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = LitNookDatabase.getDatabase(this)
        val gestor = LitNookGestor(
            libroDao = database.libroDao(),
            estanteriaDao = database.estanteriaDao(),
            sesionLecturaDao = database.sesionLecturaDao(),
            mascotaDao = database.mascotaDao(),
            retoDao = database.retoDao()
        )
        val preferenciasManager = PreferenciasManager(this)

        // Temporal para tener datos de prueba en la base de datos
        lifecycleScope.launch {
            DatosDemo.cargarSiVacia(gestor)
        }

        setContent {
            val temaSistema = isSystemInDarkTheme() //Detecta de que tema está el movil al inciar
            val paletaPorDefecto = if (temaSistema) {
                PaletaAmbiente.VIOLET_DUSK
            } else {
                PaletaAmbiente.MINIMAL
            }

            // Observa el tema guardado en preferencias
            val nombreTemaGuardado by preferenciasManager.tema.collectAsState(
                initial = null
            )
            val paletaActual = nombreTemaGuardado?.let { nombre ->
                PaletaAmbiente.entries.find { it.name.equals(nombre, ignoreCase = true) }
            } ?: paletaPorDefecto

            // Determina si la paleta activa es modo oscuro
            val modoOscuro = paletaActual.esOscuraPorDefecto
            val scope = rememberCoroutineScope()

            LitNookTheme (
                darkTheme = modoOscuro,
                paleta = paletaActual
            ){
                NavegacionApp(
                    gestor = gestor,
                    preferenciasManager = preferenciasManager,
                    modoOscuro = modoOscuro,
                    alCambiarTema = {
                        val siguientePaleta = if (modoOscuro) {
                            PaletaAmbiente.MINIMAL
                        } else {
                            PaletaAmbiente.VIOLET_DUSK
                        }
                        scope.launch {
                            preferenciasManager.guardarTema(siguientePaleta.name)
                        }
                    },
                    paletaActual = paletaActual,
                    alCambiarPaleta = { nuevaPaleta ->
                        scope.launch {
                            preferenciasManager.guardarTema(nuevaPaleta.name)
                        }
                    }
                )
            }
        }
    }
}