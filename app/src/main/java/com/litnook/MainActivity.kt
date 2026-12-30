package com.litnook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
            var modoOscuro by rememberSaveable { mutableStateOf(temaSistema) }
            var paletaActual by rememberSaveable {
                mutableStateOf(
                    if (temaSistema) PaletaAmbiente.VIOLET_DUSK else PaletaAmbiente.MINIMAL
                )
            }
            LitNookTheme (
                darkTheme = modoOscuro,
                paleta = paletaActual
            ){
                NavegacionApp(
                    gestor = gestor,
                    preferenciasManager = preferenciasManager,
                    modoOscuro = modoOscuro,
                    alCambiarTema = {
                        modoOscuro = !modoOscuro
                    paletaActual = if (modoOscuro){
                        PaletaAmbiente.VIOLET_DUSK
                    } else {
                        PaletaAmbiente.MINIMAL
                    }
                    },
                    paletaActual = paletaActual,
                    alCambiarPaleta = { paletaActual = it }
                )
            }
        }
    }
}