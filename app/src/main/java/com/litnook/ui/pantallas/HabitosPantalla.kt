package com.litnook.ui.pantallas

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.litnook.ui.theme.LitNookTheme

/**
 * Pantalla de Hábitos y Retos de lectura de LitNook.
 *
 * Incluye un selector tipo píldora para alternar entre las estadísticas/retos
 * de lectura y el temporizador de estudio con Nook.
 */
@Composable
fun HabitosPantalla() {
    var modoSeleccionado by remember { mutableStateOf("Lectura") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        //Cabecera editorial
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "HÁBITOS Y RETOS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tu ritmo de lectura",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        //Selector tipo píldora: Lectura | Estudio
        item {
            SelectorModoLecturaEstudio(
                modoSeleccionado = modoSeleccionado,
                alCambiarModo = { modoSeleccionado = it }
            )
        }

        //Hueco preparado para cada pestaña
        if (modoSeleccionado == "Lectura") {
            item {
                Text(
                    text = "Próximo commit: estadísticas 2x2 y retos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        } else {
            item {
                Text(
                    text = "Próximo commit: temporizador con Nook",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun SelectorModoLecturaEstudio(
    modoSeleccionado: String,
    alCambiarModo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val opciones = listOf("Lectura", "Estudio")

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 0.8.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            opciones.forEach { opcion ->
                val estaSeleccionado = modoSeleccionado == opcion

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (estaSeleccionado) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable { alCambiarModo(opcion) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = opcion,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (estaSeleccionado) FontWeight.Bold else FontWeight.Medium,
                        color = if (estaSeleccionado) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.secondary
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Hábitos - Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Hábitos - Modo Oscuro"
)
@Composable
private fun VistaPreviaHabitos() {
    LitNookTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            HabitosPantalla()
        }
    }
}