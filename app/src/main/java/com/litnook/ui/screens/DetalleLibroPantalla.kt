package com.litnook.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.litnook.ui.theme.LitNookTheme
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.ui.Alignment

/**
 * Pantalla de detalle de un libro en LitNook.
 *
 * Muestra la ficha completa del ejemplar seleccionado (portada, título, autor y total de páginas),
 * el progreso de lectura con opción de incremento rápido o registro de sesión (páginas y minutos),
 * la valoración con estrellas y los chips interactivos para asignarlo o quitarlo de estanterías.
 *
 * Sigue el patrón de elevación de estado: observa el estado reactivo
 * expuesto por `DetalleLibroViewModel` y delega las acciones del usuario mediante callbacks.
 *
 * @param uiState Estado actual de la pantalla (libro cargado, estanterías disponibles y asignadas,
 * sesiones registradas, indicador de carga y posibles errores).
 * @param alVolver Callback que se ejecuta al pulsar el botón de retroceso en la barra superior.
 * @param alActualizarPaginas Callback para actualizar directamente el número de páginas leídas.
 * @param alRegistrarSesion Callback para guardar una nueva sesión de lectura con minutos y páginas avanzadas.
 * @param alCambiarValoracion Callback para actualizar la valoración del libro (de 1 a 5 estrellas).
 * @param alAlternarEstanteria Callback para vincular o desvincular el libro de una estantería por su ID.
 */
@Composable
fun DetalleLibroPantalla(
    uiState: DetalleLibroUiState = DetalleLibroUiState(),
    alVolver: () -> Unit = {},
    alActualizarPaginas: (Int) -> Unit = {},
    alRegistrarSesion: (minutos: Int, paginas: Int) -> Unit = { _, _ -> },
    alCambiarValoracion: (Float) -> Unit = {},
    alAlternarEstanteria: (Int) -> Unit = {}
) {
    val libro = uiState.libro


    //Barra progreso
    var mostrarDialogoProgreso by remember { mutableStateOf(false) }
    var inputPaginas by remember { mutableStateOf("") }
    var inputMinutos by remember { mutableStateOf("") }
    var errorProgreso by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Detalle del libro",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Volver",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                windowInsets = WindowInsets(0.dp)
            )
        }
    ) { paddingInterno ->

        // Mensaje añadido mientras que carga el libro
        if (libro == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingInterno),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.cargando) "Cargando libro..." else "Libro no encontrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            return@Scaffold
        }

        val paginasLeidas = libro.paginasLeidas
        val valoracionActual =
            libro.valoracion.toInt() // temporal mientras las estrellas de la pantalla sean de 1 a 5

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            //Cabecera del libro (portada + titulo + autor)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Contenedor de la portada o icono alternativo si la URL está vacía
                    Box(
                        modifier = Modifier
                            .width(96.dp)
                            .height(140.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!libro.portadaUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = libro.portadaUrl,
                                contentDescription = "Portada de ${libro.titulo}",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Book,
                                contentDescription = "Sin portada",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // Información textual del ejemplar
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = libro.titulo,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = libro.autor,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${libro.paginasTotales} páginas",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Progreso de lectura
            item {
                val progreso = if (libro.paginasTotales > 0) {
                    (paginasLeidas.toFloat() / libro.paginasTotales.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val porcentaje = (progreso * 100).toInt()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )

                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Progreso de lectura",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$porcentaje%",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progreso },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {}
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pág. $paginasLeidas de ${libro.paginasTotales}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(
                                    onClick = {
                                        inputPaginas = ""
                                        inputMinutos = ""
                                        errorProgreso = null
                                        mostrarDialogoProgreso = true
                                    }
                                ) {
                                    Text("Actualizar", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = {
                                        val nuevas = if (libro.paginasTotales > 0) {
                                            (paginasLeidas + 15).coerceAtMost(libro.paginasTotales)
                                        } else {
                                            paginasLeidas + 15
                                        }

                                        val paginasAvanzadas = (nuevas - paginasLeidas).coerceAtLeast(0)
                                        if (paginasAvanzadas > 0) {
                                            alRegistrarSesion(20, paginasAvanzadas)
                                        }

                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(
                                        horizontal = 12.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("15 págs", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
            //Valoración con estrellas
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tu valoración",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${valoracionActual}/5",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (estrella in 1..5) {
                                IconButton(
                                    onClick = { alCambiarValoracion(estrella.toFloat()) },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (estrella <= valoracionActual) {
                                            Icons.Rounded.Star
                                        } else {
                                            Icons.Outlined.StarOutline
                                        },
                                        contentDescription = "Valorar con $estrella estrellas",
                                        tint = if (estrella <= valoracionActual) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.secondary.copy(
                                                alpha = 0.5f
                                            )
                                        },
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            //Seleccionar estanterías
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    border = BorderStroke(
                        0.5.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Estanterías",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (uiState.todasLasEstanterias.isEmpty()) {
                            Text(
                                text = "Aún no tienes estanterías creadas.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        } else {


                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(
                                    items = uiState.todasLasEstanterias,
                                    key = { it.idEstanteria }
                                ) { estanteria ->
                                    val seleccionada =
                                        uiState.idsEstanteriasDelLibro.contains(estanteria.idEstanteria)
                                    FilterChip(
                                        selected = seleccionada,
                                        onClick = { alAlternarEstanteria(estanteria.idEstanteria) },
                                        label = { Text(estanteria.nombre) },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = seleccionada,
                                            borderColor = MaterialTheme.colorScheme.outline.copy(
                                                alpha = 0.4f
                                            )
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        //Diálogo para añadir páginas
        if (mostrarDialogoProgreso) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoProgreso = false },
                title = {
                    Text(
                        text = "Registrar progreso",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val paginasRestantes =
                            (libro.paginasTotales - paginasLeidas).coerceAtLeast(0)
                        OutlinedTextField(
                            value = inputPaginas,
                            onValueChange = {
                                inputPaginas = it.filter { c -> c.isDigit() }
                                errorProgreso = null
                            },
                            label = { Text("Páginas leídas hoy (quedan $paginasRestantes)") },
                            singleLine = true,
                            isError = errorProgreso != null,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = inputMinutos,
                            onValueChange = {
                                inputMinutos = it.filter { c -> c.isDigit() }
                            },
                            label = { Text("Minutos leídos (opcional)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (errorProgreso != null) {
                            Text(
                                text = errorProgreso ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val paginasNuevas = inputPaginas.toIntOrNull()
                            val minutosNuevos = inputMinutos.toIntOrNull() ?: 0
                            val totalResultante = paginasLeidas + (paginasNuevas ?: 0)

                            when {
                                paginasNuevas == null || paginasNuevas <= 0 -> {
                                    errorProgreso = "Introduce un número mayor que 0"
                                }

                                libro.paginasTotales in 1..<totalResultante -> {
                                    errorProgreso =
                                        "Supera el total. Solo quedan ${libro.paginasTotales - paginasLeidas} págs."
                                }

                                else -> {
                                    alRegistrarSesion(minutosNuevos, paginasNuevas)
                                    mostrarDialogoProgreso = false
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoProgreso = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}


@Preview(showBackground = true, name = "Detalle - Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Detalle - Modo Oscuro"
)
@Composable
private fun VistaPreviaDetalleLibro() {
    LitNookTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            DetalleLibroPantalla()
        }
    }
}