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
import com.litnook.data.LitNookGestor
import com.litnook.data.local.LitNookDatabase
import com.litnook.ui.navigation.NavegacionApp
import com.litnook.ui.theme.LitNookTheme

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

        setContent {
            val temaSistema = isSystemInDarkTheme() //Detecta de que tema está el movil al inciar
            var modoOscuro by rememberSaveable { mutableStateOf(temaSistema) }

            LitNookTheme (darkTheme = modoOscuro){
                NavegacionApp(
                    gestor = gestor,
                    modoOscuro = modoOscuro,
                    alCambiarTema = { modoOscuro = !modoOscuro}
                )
            }
        }
    }
}