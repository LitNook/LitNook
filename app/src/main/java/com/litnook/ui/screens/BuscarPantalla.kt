package com.litnook.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.litnook.R
import com.litnook.domain.Libro
import com.litnook.ui.components.TarjetaLibro
import com.litnook.ui.theme.LitNookTheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.litnook.ui.components.EscanerIsbnDialog

/**
 * Pantalla de búsqueda y alta de nuevos libros en la colección de LitNook.
 *
 * Permite buscar libros por título, autor o ISBN a través de Google Books API,
 * visualizar sugerencias iniciales, acceder al escáner de ISBN con cámara y desplegar
 * un formulario de alta manual para guardar ejemplares en la base de datos local.
 * También muestra estados de carga y mensajes de aviso o error.
 *
 * Sigue el patrón de elevación de estado: recibe el estado desde
 * el `ViewModel` y delega las acciones del usuario mediante callbacks.
 *
 * @param uiState Estado actual de la pantalla (consulta, sugerencias, resultados, carga y error).
 * @param onConsultaChange Callback invocado cuando cambia el texto de la barra de búsqueda.
 * @param onBuscarClick Callback que lanza la búsqueda en Google Books API.
 * @param onAgregarLibro Callback para guardar un [Libro] (procedente de la API o alta manual).
 * @param onEscanearClick Callback que abre el escáner de ISBN con cámara.
 * @param onLimpiarError Callback opcional para descartar el mensaje de error actual.
 *
 */
@Composable
fun BuscarPantalla(
    uiState: BuscarUiState,
    onConsultaChange: (String) -> Unit,
    onBuscarClick: () -> Unit,
    onAgregarLibro: (Libro) -> Unit,
    onEscanearClick: () -> Unit,
    onLimpiarError: () -> Unit = {}
) {

    //Estados para el formulario de alta manual por riesgo
    var mostrarAltaManual by remember { mutableStateOf(false) }
    var tituloManual by remember { mutableStateOf("") }
    var autorManual by remember { mutableStateOf("") }
    var paginasManual by remember { mutableStateOf("") }
    var mensajeAviso by remember { mutableStateOf<String?>(null) }
    var libroParaAgregar by remember { mutableStateOf<Libro?>(null) }

    //Escaner ISBN
    val context = LocalContext.current
    var mostrarEscaner by remember { mutableStateOf(false) }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            mostrarEscaner = true
        } else {
            mensajeAviso = "Se necesita permiso de cámara para escanear el ISBN."
        }
    }


    val listaAMostrar = if (uiState.consulta.isBlank()) {
        uiState.sugerencias
    } else {
        uiState.resultados
    }


    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = 110.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        //Cabecera
        item {
            Column {
                Text(
                    text = "AÑADIR A TU COLECCIÓN",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Buscar Libros",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        //Barra de búsqueda
        item {
            OutlinedTextField(
                value = uiState.consulta,
                onValueChange = onConsultaChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Título, autor o ISBN...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Buscar libro"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onBuscarClick() })
            )
        }

        //Accesos rápidos: Escáner ISBN y Alta Manual
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    //Implementación de escáner
                    onClick = {
                        val tienePermiso = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (tienePermiso) {
                            mostrarEscaner = true
                        } else {
                            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.qr_code),
                        contentDescription = "Escanear ISBN"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Escanear ISBN")
                }

                Button(
                    onClick = { mostrarAltaManual = !mostrarAltaManual },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.plus_circle),
                        contentDescription = "Alta manual"
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Alta manual")
                }
            }
        }

        //Mensaje temporal de feedback (solo visual para el prototipo)
        val avisoActual = uiState.error ?: mensajeAviso
        if (!avisoActual.isNullOrBlank()) {
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = avisoActual,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        //Formulario desplegable de Alta Manual
        item {
            AnimatedVisibility(visible = mostrarAltaManual) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Añadir libro manualmente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = tituloManual,
                            onValueChange = { tituloManual = it },
                            label = { Text("Título *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = autorManual,
                            onValueChange = { autorManual = it },
                            label = { Text("Autor *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = paginasManual,
                            onValueChange = { paginasManual = it.filter { c -> c.isDigit() } },
                            label = { Text("Número de páginas") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = { mostrarAltaManual = false },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Cancelar")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    if (tituloManual.isBlank() || autorManual.isBlank()) {
                                        mensajeAviso = "Introduce al menos título y autor para guardar."
                                    } else {
                                        val nuevoLibro = Libro(
                                            titulo = tituloManual.trim(),
                                            autor = autorManual.trim(),
                                            paginasTotales = paginasManual.toIntOrNull() ?: 0,
                                            paginasLeidas = 0,
                                            estadoLectura = Libro.ESTADO_POR_LEER
                                        )
                                        onAgregarLibro(nuevoLibro)
                                        mensajeAviso = "\"${nuevoLibro.titulo}\" añadido a tu biblioteca."
                                        tituloManual = ""
                                        autorManual = ""
                                        paginasManual = ""
                                        mostrarAltaManual = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Guardar")
                            }
                        }
                    }
                }
            }
        }

        //Resultados simulados de Google Books API
        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (uiState.consulta.isBlank()) "Sugerencias" else "Resultados (${listaAMostrar.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        if (listaAMostrar.isEmpty()) {
            item {
                Text(
                    text = "No se encontraron libros para \"${uiState.consulta}\". Puedes añadirlo con el botón Alta manual.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }
        } else {
            itemsIndexed(
                items = listaAMostrar,
                key = { index, libro -> "buscar_${libro.googleBookId ?: libro.isbn}_$index" }
            ) { _, libro ->
                TarjetaLibro(
                    titulo = libro.titulo,
                    autor = libro.autor,
                    portadaUrl = libro.portadaUrl,
                    paginasLeidas = 0,
                    paginasTotales = libro.paginasTotales,
                    etiquetaEstado = "Disponible",
                    mostrarProgreso = false,
                    alPulsar = {

                    },
                    alAgregar = {
                        libroParaAgregar = libro
                    }
                )
            }
        }
    }
    //mostrarEscaner
    if (mostrarEscaner) {
        EscanerIsbnDialog(
            onIsbnDetectado = { isbn ->
                mostrarEscaner = false
                onConsultaChange("isbn:$isbn")
                onBuscarClick()
            },
            onCerrar = { mostrarEscaner = false }
        )
    }

    // Diálogo para elegir en qué categoría guardar el libro
    libroParaAgregar?.let { libroSeleccionado ->
        val categorias = listOf(
            "Leyendo" to Libro.ESTADO_LEYENDO,
            "Por leer" to Libro.ESTADO_POR_LEER,
            "Leído" to Libro.ESTADO_LEIDO
        )

        AlertDialog(
            onDismissRequest = { libroParaAgregar = null },
            title = {
                Text(
                    text = "Añadir a tu biblioteca",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "¿En qué categoría quieres guardar \"${libroSeleccionado.titulo}\"?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    categorias.forEach { (etiqueta, estadoConstante) ->
                        OutlinedButton(
                            onClick = {
                                val libroConEstado = libroSeleccionado.copy(
                                    estadoLectura = estadoConstante,
                                    paginasLeidas = if (estadoConstante == Libro.ESTADO_LEIDO) {
                                        libroSeleccionado.paginasTotales
                                    } else {
                                        0
                                    }
                                )
                                onAgregarLibro(libroConEstado)
                                mensajeAviso = "\"${libroSeleccionado.titulo}\" añadido a $etiqueta."
                                libroParaAgregar = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(etiqueta)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { libroParaAgregar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }

}

@Preview(showBackground = true, name = "Buscar Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Buscar Modo Oscuro"
)
@Composable
private fun VistaPreviaBuscar() {
    LitNookTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            BuscarPantalla(
                uiState = BuscarUiState(),
                onConsultaChange = {},
                onBuscarClick = {},
                onAgregarLibro = {},
                onEscanearClick = {}
            )
        }
    }
}