package com.litnook.ui.screens


import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.litnook.ui.components.TarjetaLibro
import com.litnook.ui.theme.LitNookTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import com.litnook.domain.Estanteria
import com.litnook.domain.Libro
import com.litnook.util.LibroUtils


/**
 * Pantalla principal de la biblioteca personal del usuario en LitNook.
 *
 * Muestra la colección de libros con un buscador por título o autor, filtros por
 * estado de lectura, un bloque agrupado de estanterías personalizadas y el listado
 * de libros filtrados mediante [TarjetaLibro].
 *
 * Sigue el patrón de elevación de estado: observa el estado reactivo
 * expuesto por el `ViewModel` y delega todas las acciones del usuario mediante callbacks.
 *
 * @param uiState Estado actual de la biblioteca (libros, estanterías, texto de búsqueda y filtro activo).
 * @param alCambiarTextoBusqueda Callback invocado cuando cambia el texto en el buscador local.
 * @param alCambiarFiltroEstado Callback invocado al seleccionar un filtro de estado de lectura.
 * @param alCrearEstanteria Callback para insertar una nueva estantería con su nombre y color/icono.
 * @param alActualizarEstanteria Callback para guardar los cambios de una [Estanteria] existente.
 * @param alEliminarEstanteria Callback para eliminar una [Estanteria] de la base de datos.
 * @param alAbrirEstanteria Callback para navegar al detalle de la [Estanteria] seleccionada.
 * @param alAbrirLibro Callback para navegar a la ficha de detalle del [Libro] seleccionado.
 */
@Composable
fun BibliotecaPantalla(
    uiState: BibliotecaUiState = BibliotecaUiState(),
    alCambiarTextoBusqueda: (String) -> Unit = {},
    alCambiarFiltroEstado: (String) -> Unit = {},
    alCrearEstanteria: (nombre: String, colorIcono: String) -> Unit = { _, _ -> },
    alActualizarEstanteria: (Estanteria) -> Unit = {},
    alEliminarEstanteria: (Estanteria) -> Unit = {},
    alAbrirEstanteria: (Estanteria) -> Unit = {},   //Estanterias en detalle
    alAbrirLibro: (Libro) -> Unit = {} , //Detalles de Libros
    alEliminarLibro: (Libro) -> Unit = {} //Eliminar libro

) {

    //Buscador y filtro seleccionado
    var textoBusqueda by remember { mutableStateOf("") }
    var estadoSeleccionado by remember { mutableStateOf("Todos") }
    val filtrosEstado = listOf(
        "Todos" to "TODOS",
        "Leyendo" to Libro.ESTADO_LEYENDO,
        "Por leer" to Libro.ESTADO_POR_LEER,
        "Leídos" to Libro.ESTADO_LEIDO
    )

    // Estados para el diálogo de crear / editar estanterías
    var mostrarDialogoEstanteria by remember { mutableStateOf(false) }
    var estanteriaEnEdicion by remember { mutableStateOf<Estanteria?>(null) }
    var nombreEstanteriaInput by remember { mutableStateOf("") }
    var libroParaEliminar by remember { mutableStateOf<Libro?>(null) }

    //Lista filtrada según el texto de búsqueda
    val librosFiltrados = uiState.libros.filter { libro ->
        val coincideEstado =
            uiState.filtroEstado == "TODOS" || libro.estadoLectura == uiState.filtroEstado
        val coincideTexto = uiState.textoBusqueda.isBlank() ||
                libro.titulo.contains(uiState.textoBusqueda, ignoreCase = true) ||
                libro.autor.contains(uiState.textoBusqueda, ignoreCase = true)
        coincideEstado && coincideTexto
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 16.dp,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //Cabecera
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "COLECCIÓN PERSONAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Tu Estantería",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)

                ) {
                    Text(
                        text = if (uiState.libros.size == 1) "1 libro" else "${uiState.libros.size} libros",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        //Barra de búsqueda
        item {
            OutlinedTextField(
                value = uiState.textoBusqueda,
                onValueChange = alCambiarTextoBusqueda,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar libro o autor...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Buscar",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent
                )
            )
        }

        //Filtro por estado de lectura
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 16.dp)
            ) {
                items(filtrosEstado) { (etiqueta, valorEstado) ->
                    FilterChip(
                        selected = uiState.filtroEstado == valorEstado,
                        onClick = { alCambiarFiltroEstado(valorEstado) },
                        label = { Text(etiqueta) },
                        shape = RoundedCornerShape(20.dp),
                        border = null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }
        }

        //Sección de estanterías personalizadas con ItemEstanteria
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estanterías",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Surface(
                    onClick = {
                        estanteriaEnEdicion = null
                        nombreEstanteriaInput = ""
                        mostrarDialogoEstanteria = true
                    },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Nueva",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    uiState.estanterias.forEachIndexed { index, estanteriaConLibros ->
                        val estanteria = estanteriaConLibros.estanteria
                        val cantidadLibros = estanteriaConLibros.libros.size

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    alAbrirEstanteria(estanteria)
                                } // En Sprint 3 se conectará al filtrado
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Folder, // FIXME: icono raro
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = estanteria.nombre,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            //Editar estanterías
                            IconButton(
                                onClick = {
                                    estanteriaEnEdicion = estanteria
                                    nombreEstanteriaInput = estanteria.nombre
                                    mostrarDialogoEstanteria = true
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Editar ${estanteria.nombre}",
                                    tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = "$cantidadLibros",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        if (index < uiState.estanterias.lastIndex) {

                            HorizontalDivider(
                                modifier = Modifier.padding(start = 64.dp),
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
                            )
                        }
                    }
                }
            }
        }
        //Sección de listados de libros usando TarjetaLibro
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tus libros",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        if (librosFiltrados.isEmpty()) {
            item {
                Text(
                    text = "No hay libros que coincidan con este filtro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(librosFiltrados, key = { "libro_${it.idLibro}" }) { libro ->
                TarjetaLibro(
                    titulo = libro.titulo,
                    autor = libro.autor,
                    portadaUrl = libro.portadaUrl,
                    paginasLeidas = libro.paginasLeidas,
                    paginasTotales = libro.paginasTotales,
                    etiquetaEstado = LibroUtils.formatearEstadoLectura(libro.estadoLectura),
                    alPulsar = {
                        alAbrirLibro(libro)
                    },
                    alEliminar = { libroParaEliminar = libro }
                )
            }
        }
    }

    // Diálogo de confirmación para eliminar un libro
    libroParaEliminar?.let { libro ->
        AlertDialog(
            onDismissRequest = { libroParaEliminar = null },
            title = {
                Text(
                    text = "Eliminar libro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres eliminar \"${libro.titulo}\" de tu biblioteca?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        alEliminarLibro(libro)
                        libroParaEliminar = null
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { libroParaEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }



// Diálogo modal para crear, renombrar o eliminar una estantería (fuera del LazyColumn)
    if (mostrarDialogoEstanteria) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoEstanteria = false },
            title = {
                Text(
                    text = if (estanteriaEnEdicion == null) "Nueva estantería" else "Editar estantería",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                OutlinedTextField(
                    value = nombreEstanteriaInput,
                    onValueChange = { nombreEstanteriaInput = it },
                    label = { Text("Nombre de la estantería") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val nombreLimpio = nombreEstanteriaInput.trim()
                        if (nombreLimpio.isNotEmpty()) {
                            val editando = estanteriaEnEdicion
                            if (editando == null) {
                                alCrearEstanteria(nombreLimpio, "#8D6E63")
                            } else {
                                alActualizarEstanteria(editando.copy(nombre = nombreLimpio))
                            }

                            mostrarDialogoEstanteria = false
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (estanteriaEnEdicion != null) {
                        TextButton(
                            onClick = {
                                estanteriaEnEdicion?.let { alEliminarEstanteria(it) }
                                mostrarDialogoEstanteria = false
                            }
                        ) {
                            Text(
                                text = "Eliminar",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    TextButton(onClick = { mostrarDialogoEstanteria = false }) {
                        Text("Cancelar")
                    }
                }
            }
        )
    }
}

@Preview(showBackground = true, name = "Biblioteca Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Biblioteca Modo Oscuro"
)
@Composable
private fun VistaPreviaBiblioteca() {
    LitNookTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BibliotecaPantalla()
        }
    }
}