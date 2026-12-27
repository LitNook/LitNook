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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import com.litnook.R
import kotlinx.coroutines.delay
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Fireplace
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem

/**
 * Pantalla de Hábitos y Retos de lectura de LitNook.
 *
 * Incluye un selector tipo píldora para alternar entre las estadísticas/retos
 * de lectura y el temporizador de estudio con Nook.
 */

//Datos ficticios
private data class RetoLecturaPrueba(
    val id: Int,
    val titulo: String,
    val periodo: String,    // "Anual", "Mensual", "Semanal", "Libre"
    val tipoMeta: String,   // "Libros", "Páginas", "Minutos"
    val actual: Int,
    val objetivo: Int
)
@Composable
fun HabitosPantalla() {
    var modoSeleccionado by remember { mutableStateOf("Lectura") }

    // Lista dinámica de retos en memoria (luego se conectará al Flow de Room)
    val listaRetos = remember {
        mutableStateListOf(
            RetoLecturaPrueba(
                id = 1,
                titulo = "Reto anual 2026",
                periodo = "Anual",
                tipoMeta = "Libros",
                actual = 12,
                objetivo = 24
            ),
            RetoLecturaPrueba(
                id = 2,
                titulo = "Meta mensual de diciembre",
                periodo = "Mensual",
                tipoMeta = "Páginas",
                actual = 252,
                objetivo = 400
            )
        )
    }

    // Estados del diálogo para crear / editar / eliminar retos
    var mostrarDialogoReto by remember { mutableStateOf(false) }
    var retoEnEdicion by remember { mutableStateOf<RetoLecturaPrueba?>(null) }
    var tituloRetoInput by remember { mutableStateOf("") }
    var periodoRetoInput by remember { mutableStateOf("Mensual") }
    var tipoMetaRetoInput by remember { mutableStateOf("Libros") }
    var objetivoRetoInput by remember { mutableStateOf("") }
    var errorReto by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TarjetaEstadistica(
                            valor = "12",
                            etiqueta = "Libros leídos",
                            icono = Icons.AutoMirrored.Outlined.MenuBook,
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaEstadistica(
                            valor = "3.420",
                            etiqueta = "Páginas totales",
                            icono = Icons.Outlined.AutoStories,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TarjetaEstadistica(
                            valor = "18h 40m",
                            etiqueta = "Tiempo total",
                            icono = Icons.Outlined.Schedule,
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaEstadistica(
                            valor = "14 días",
                            etiqueta = "Mejor racha",
                            icono = Icons.Outlined.LocalFireDepartment,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

            }
            //Estadística semanal
            item {
                TarjetaActividadSemanal()
            }

            //Retos por usuario
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tus retos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        // Píldora "+ Nuevo" igual que en BibliotecaPantalla
                        Surface(
                            onClick = {
                                retoEnEdicion = null
                                tituloRetoInput = ""
                                periodoRetoInput = "Mensual"
                                tipoMetaRetoInput = "Libros"
                                objetivoRetoInput = ""
                                errorReto = null
                                mostrarDialogoReto = true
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
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Nuevo",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                        }
                    }

                    if (listaRetos.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                0.6.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant.copy(
                                                alpha = 0.7f
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Flag,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "Aún no tienes retos",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Crea una meta semanal, mensual o anual para seguir tu progreso.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Button(
                                    onClick = {
                                        retoEnEdicion = null
                                        tituloRetoInput = ""
                                        periodoRetoInput = "Mensual"
                                        tipoMetaRetoInput = "Libros"
                                        objetivoRetoInput = ""
                                        errorReto = null
                                        mostrarDialogoReto = true
                                    },
                                    shape = RoundedCornerShape(50),
                                    contentPadding = PaddingValues(
                                        horizontal = 18.dp,
                                        vertical = 8.dp
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Crear mi primer reto",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    } else {
                        listaRetos.forEach { reto ->
                            val unidad = reto.tipoMeta.lowercase()
                            TarjetaRetoLectura(
                                titulo = reto.titulo,
                                subtitulo = "${reto.periodo} · ${reto.actual} de ${reto.objetivo} $unidad",
                                actual = reto.actual,
                                objetivo = reto.objetivo,
                                modifier = Modifier.clickable {
                                    retoEnEdicion = reto
                                    tituloRetoInput = reto.titulo
                                    periodoRetoInput = reto.periodo
                                    tipoMetaRetoInput = reto.tipoMeta
                                    objetivoRetoInput = reto.objetivo.toString()
                                    errorReto = null
                                    mostrarDialogoReto = true
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Estado compartido para el modo Estudio (luego se conectará a Room)
            item {
                var sesionesHoy by remember { mutableIntStateOf(2) }
                var minutosHoy by remember { mutableIntStateOf(50) }
                var libroSeleccionado by remember { mutableStateOf("El nombre del viento") }
                var ambienteSeleccionado by remember { mutableStateOf("Silencio") }

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Selector discreto de libro
                    SelectorLibroEstudio(
                        libroSeleccionado = libroSeleccionado,
                        alSeleccionarLibro = { libroSeleccionado = it }
                    )

                    //Tu tarjeta del temporizador (actualizada con callback al completar)
                    TarjetaTemporizadorEnfoque(
                        alCompletarSesion = { min ->
                            sesionesHoy += 1
                            minutosHoy += min
                        }
                    )

                    //Mini-tarjeta de "Sesiones de hoy"
                    TarjetaResumenHoyEstudio(
                        sesiones = sesionesHoy,
                        minutos = minutosHoy
                    )

                    //Selector de ambiente / sonido
                    SelectorAmbienteEstudio(
                        ambienteSeleccionado = ambienteSeleccionado,
                        alSeleccionarAmbiente = { ambienteSeleccionado = it }
                    )
                }
            }

        }
    }
        if (mostrarDialogoReto) {
            val periodos = listOf("Anual", "Mensual", "Semanal", "Libre")
            val tiposMeta = listOf("Libros", "Páginas", "Minutos")

            AlertDialog(
                onDismissRequest = { mostrarDialogoReto = false },
                title = {
                    Text(
                        text = if (retoEnEdicion == null) "Nuevo reto" else "Editar reto",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = tituloRetoInput,
                            onValueChange = {
                                tituloRetoInput = it
                                errorReto = null
                            },
                            label = { Text("Título del reto") },
                            placeholder = { Text("Ej. Leer 3 clásicos este mes") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Período",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(periodos) { periodo ->
                                    FilterChip(
                                        selected = periodoRetoInput == periodo,
                                        onClick = { periodoRetoInput = periodo },
                                        label = { Text(periodo) },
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

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Tipo de meta",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(tiposMeta) { tipo ->
                                    FilterChip(
                                        selected = tipoMetaRetoInput == tipo,
                                        onClick = { tipoMetaRetoInput = tipo },
                                        label = { Text(tipo) },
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

                        OutlinedTextField(
                            value = objetivoRetoInput,
                            onValueChange = {
                                objetivoRetoInput = it.filter { c -> c.isDigit() }
                                errorReto = null
                            },
                            label = { Text("Objetivo (${tipoMetaRetoInput.lowercase()})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (errorReto != null) {
                            Text(
                                text = errorReto ?: "",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val tituloLimpio = tituloRetoInput.trim()
                            val objetivoNum = objetivoRetoInput.toIntOrNull()
                            when {
                                tituloLimpio.isEmpty() -> {
                                    errorReto = "Escribe un título para el reto."
                                }

                                objetivoNum == null || objetivoNum <= 0 -> {
                                    errorReto = "El objetivo debe ser mayor que 0."
                                }

                                else -> {
                                    val editando = retoEnEdicion
                                    if (editando == null) {
                                        val nuevoId = (listaRetos.maxOfOrNull { it.id } ?: 0) + 1
                                        listaRetos.add(
                                            RetoLecturaPrueba(
                                                id = nuevoId,
                                                titulo = tituloLimpio,
                                                periodo = periodoRetoInput,
                                                tipoMeta = tipoMetaRetoInput,
                                                actual = 0,
                                                objetivo = objetivoNum
                                            )
                                        )
                                    } else {
                                        val idx = listaRetos.indexOfFirst { it.id == editando.id }
                                        if (idx != -1) {
                                            listaRetos[idx] = editando.copy(
                                                titulo = tituloLimpio,
                                                periodo = periodoRetoInput,
                                                tipoMeta = tipoMetaRetoInput,
                                                objetivo = objetivoNum
                                            )
                                        }
                                    }
                                    mostrarDialogoReto = false
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (retoEnEdicion != null) {
                            TextButton(
                                onClick = {
                                    listaRetos.removeAll { it.id == retoEnEdicion?.id }
                                    mostrarDialogoReto = false
                                }
                            ) {
                                Text(
                                    text = "Eliminar",
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        TextButton(onClick = { mostrarDialogoReto = false }) {
                            Text("Cancelar")
                        }
                    }
                }
            )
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

    //Tarjeta modo estudio
    @Composable
    private fun TarjetaTemporizadorEnfoque(
        alCompletarSesion: (Int) -> Unit = {},
        modifier: Modifier = Modifier
    ) {
        val presetsMinutos = listOf(15, 25, 45, 5)
        var minutosSeleccionados by remember { mutableIntStateOf(25) }
        var segundosRestantes by remember { mutableIntStateOf(minutosSeleccionados * 60) }
        var temporizadorActivo by remember { mutableStateOf(false) }

        val totalSegundos = minutosSeleccionados * 60
        val progreso = if (totalSegundos > 0) {
            segundosRestantes.toFloat() / totalSegundos.toFloat()
        } else 0f

        LaunchedEffect(temporizadorActivo, segundosRestantes) {
            if (temporizadorActivo && segundosRestantes > 0) {
                delay(1000L)
                segundosRestantes -= 1
            } else if (segundosRestantes == 0) {
                temporizadorActivo = false
                alCompletarSesion(minutosSeleccionados)
            }
        }

        val minutos = segundosRestantes / 60
        val segundos = segundosRestantes % 60
        val tiempoFormateado = "%02d:%02d".format(minutos, segundos)

        //Nook animación
        val transicionInfinita = rememberInfiniteTransition(label = "flotacionNookEstudio")
        val fase by transicionInfinita.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 4800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "faseNookEstudio"
        )
        val desplazamientoY = sin(fase) * 6f
        val desplazamientoX = cos(fase) * 2.5f
        val balanceo = sin(fase) * 1.5f
        val respiracion = 1f + sin(fase) * 0.01f

        //Animaciones NOOK en temporizador
        var estadoNook by remember { mutableStateOf("BASE") }
        LaunchedEffect(temporizadorActivo) {
            if (temporizadorActivo) {
                while (true) {
                    estadoNook = "MESA_ESTUDIANDO"
                    delay(3500L)
                    estadoNook = "MESA_OJOS_ABIERTOS"
                    delay(1800L)
                    estadoNook = "MESA_ESTUDIANDO"
                    delay(2500L)
                    estadoNook = "MESA_CAFE"
                    delay(2200L)
                }
            } else {
                while (true) {
                    estadoNook = "BASE"
                    delay(3200L)
                    estadoNook = "OJOS_CERRADOS"
                    delay(160L)
                    estadoNook = "BASE"
                    delay(2000L)
                    estadoNook = "CAFE_1"
                    delay(1300L)
                    estadoNook = "CAFE_2"
                    delay(2000L)
                    estadoNook = "CAFE_1"
                    delay(1300L)


                }
            }
        }

        val imagenNook = when (estadoNook) {
            "CAFE_1" -> R.drawable.nook_coffee
            "CAFE_2" -> R.drawable.nook_drinking
            "OJOS_CERRADOS" -> R.drawable.nook_close
            "MIRANDO" -> R.drawable.nook_lado
            "MESA_ESTUDIANDO" -> R.drawable.nook_estudiando_base
            "MESA_OJOS_ABIERTOS" -> R.drawable.nook_estudiando_ojos
            "MESA_CAFE" -> R.drawable.nook_estudiando_cafe
            else -> R.drawable.nook_base
        }

        val colorPista = MaterialTheme.colorScheme.surfaceVariant

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                //Píldora con mensaje de Nook
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        0.8.dp,
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = if (temporizadorActivo) {
                            "Nook está leyendo contigo en silencio"
                        } else {
                            "Nook está listo para leer sin distracciones"
                        },
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                //Anillo circular  con Nook más grande y el contador
                val colorPrimario = MaterialTheme.colorScheme.primary
                val colorTerciario = MaterialTheme.colorScheme.tertiary
                val colorSuperficie = MaterialTheme.colorScheme.surface

                Box(
                    modifier = Modifier.size(296.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val grosor = 14.dp.toPx()

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colorSuperficie.copy(alpha = 0.9f),
                                    colorPista.copy(alpha = 0.35f)
                                )
                            ),
                            radius = (size.minDimension - grosor) / 2f
                        )

                        drawArc(
                            color = colorPista.copy(alpha = 0.45f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = grosor, cap = StrokeCap.Round)
                        )

                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.7f),
                                    Color.White.copy(alpha = 0.05f)
                                )
                            ),
                            radius = (size.minDimension) / 2f - 1.dp.toPx(),
                            style = Stroke(width = 1.2.dp.toPx())
                        )

                        drawArc(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    colorPrimario.copy(alpha = 0.85f),
                                    colorTerciario.copy(alpha = 0.9f),
                                    colorPrimario.copy(alpha = 0.85f)
                                )
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * progreso,
                            useCenter = false,
                            style = Stroke(width = grosor, cap = StrokeCap.Round)
                        )
                    }

                    Column(
                        modifier = Modifier.padding(bottom = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy((-8).dp)
                    ) {
                        Box(
                            modifier = Modifier.size(164.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            //Sombra suave difuminada detrás de Nook
                            Canvas(
                                modifier = Modifier
                                    .size(132.dp)
                                    .graphicsLayer {
                                        translationX = (desplazamientoX * 0.5f).dp.toPx()
                                        translationY = (desplazamientoY * 0.5f + 8f).dp.toPx()
                                        scaleX = respiracion
                                        scaleY = respiracion
                                    }
                            ) {
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            colorPrimario.copy(alpha = 0.22f),
                                            colorPrimario.copy(alpha = 0.08f),
                                            Color.Transparent
                                        )
                                    )
                                )
                            }

                            //Ilustración animada de Nook encima de la sombra
                            Image(
                                painter = painterResource(id = imagenNook),
                                contentDescription = "Nook leyendo",
                                modifier = Modifier
                                    .size(164.dp)
                                    .graphicsLayer {
                                        translationX = desplazamientoX.dp.toPx()
                                        translationY = desplazamientoY.dp.toPx()
                                        transformOrigin = TransformOrigin(0.5f, 0.25f)
                                        rotationZ = balanceo
                                        scaleX = respiracion
                                        scaleY = respiracion
                                    },
                                contentScale = ContentScale.Fit
                            )
                        }
                        Text(
                            text = tiempoFormateado,
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (minutosSeleccionados == 5) "Descanso corto" else "Bloque de enfoque",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // Chips de duración (15m, 25m, 45m, 5m descanso)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(presetsMinutos) { min ->
                        val seleccionado = minutosSeleccionados == min
                        val etiqueta = if (min == 5) "5m descanso" else "${min}m"

                        Surface(
                            onClick = {
                                temporizadorActivo = false
                                minutosSeleccionados = min
                                segundosRestantes = min * 60
                            },
                            shape = RoundedCornerShape(50),
                            color = if (seleccionado) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                0.8.dp,
                                MaterialTheme.colorScheme.outline.copy(
                                    alpha = if (seleccionado) 0.55f else 0.35f
                                )
                            )
                        ) {
                            Text(
                                text = etiqueta,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                //Botón ancho "Iniciar sesión" + botón circular de reinicio
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            if (segundosRestantes == 0) {
                                segundosRestantes = minutosSeleccionados * 60
                            }
                            temporizadorActivo = !temporizadorActivo
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            imageVector = if (temporizadorActivo) {
                                Icons.Rounded.Pause
                            } else {
                                Icons.Rounded.PlayArrow
                            },
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (temporizadorActivo) "Pausar sesión" else "Iniciar sesión",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Surface(
                        onClick = {
                            temporizadorActivo = false
                            segundosRestantes = minutosSeleccionados * 60
                        },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            0.8.dp,
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reiniciar temporizador",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    //Tarjetas estadísticas
    @Composable
    private fun TarjetaEstadistica(
        valor: String,
        etiqueta: String,
        icono: ImageVector,
        modifier: Modifier = Modifier
    ) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = valor,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = etiqueta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icono,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    //Estadística de horas y minutos leídos en la semana
    @Composable
    private fun TarjetaActividadSemanal(
        modifier: Modifier = Modifier
    ) {
        val dias = listOf("L", "M", "X", "J", "V", "S", "D")
        val paginasPorDia = listOf(28, 42, 15, 60, 35, 50, 22)
        val minutosPorDia = listOf(32, 48, 20, 70, 40, 55, 25)

        var mostrarPaginas by remember { mutableStateOf(true) }
        val datos = if (mostrarPaginas) paginasPorDia else minutosPorDia
        val maximo = (datos.maxOrNull() ?: 1).coerceAtLeast(1)
        val totalSemana = datos.sum()

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                //Cabecera + selector Páginas / Minutos
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Actividad semanal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (mostrarPaginas) {
                                "$totalSemana páginas esta semana"
                            } else {
                                "$totalSemana minutos esta semana"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    ) {
                        Row(modifier = Modifier.padding(3.dp)) {
                            listOf(true to "Págs", false to "Min").forEach { (esPaginas, texto) ->
                                val activo = mostrarPaginas == esPaginas
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (activo) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                Color.Transparent
                                            }
                                        )
                                        .clickable { mostrarPaginas = esPaginas }
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = texto,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                        color = if (activo) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }

                    }
                }

                //Gráfico de barras
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dias.forEachIndexed { indice, dia ->
                        val valor = datos[indice]
                        val fraccion = (valor.toFloat() / maximo.toFloat()).coerceIn(0.08f, 1f)
                        val esMaximo = valor == maximo

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = "$valor",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (esMaximo) {
                                    MaterialTheme.colorScheme.tertiary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .width(22.dp)
                                    .height((90f * fraccion).dp)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(
                                        if (esMaximo) {
                                            MaterialTheme.colorScheme.tertiary
                                        } else {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = dia,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                val mediaSemanal = totalSemana / dias.size
                val mejorDiaNombre = listOf(
                    "lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo"
                )[datos.indexOf(maximo).coerceAtLeast(0)]
                val unidadCorta = if (mostrarPaginas) "págs/día" else "min/día"

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                    Text(
                        text = "Tu mejor día fue el $mejorDiaNombre · Media de $mediaSemanal $unidadCorta",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

            }
        }
    }

    //Retos de lectura
    @Composable
    private fun TarjetaRetoLectura(
        titulo: String,
        subtitulo: String,
        actual: Int,
        objetivo: Int,
        modifier: Modifier = Modifier
    ) {
        val progreso = if (objetivo > 0) {
            (actual.toFloat() / objetivo.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val porcentaje = (progreso * 100).toInt()

        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titulo,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitulo,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "$porcentaje%",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }

@Composable
private fun SelectorLibroEstudio(
    libroSeleccionado: String,
    alSeleccionarLibro: (String) -> Unit
) {
    val opcionesLibros = listOf(
        "Lectura libre",
        "El nombre del viento",
        "Dune",
        "La sombra del viento"
    )
    var menuAbierto by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { menuAbierto = true },
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = "LEYENDO",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = libroSeleccionado,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Cambiar libro",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }

        DropdownMenu(
            expanded = menuAbierto,
            onDismissRequest = { menuAbierto = false }
        ) {
            opcionesLibros.forEach { libro ->
                DropdownMenuItem(
                    text = { Text(libro) },
                    onClick = {
                        alSeleccionarLibro(libro)
                        menuAbierto = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaResumenHoyEstudio(
    sesiones: Int,
    minutos: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "$sesiones bloques",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Sesiones de hoy",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Card(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(
                0.6.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "$minutos min",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "Tiempo de enfoque",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SelectorAmbienteEstudio(
    ambienteSeleccionado: String,
    alSeleccionarAmbiente: (String) -> Unit
) {
    val ambientes = listOf(
        "Silencio" to Icons.Outlined.VolumeOff,
        "Lluvia" to Icons.Outlined.WaterDrop,
        "Chimenea" to Icons.Outlined.Fireplace,
        "Cafetería" to Icons.Outlined.Coffee
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Ambiente de lectura",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(ambientes) { (nombre, icono) ->
                val activo = ambienteSeleccionado == nombre
                Surface(
                    onClick = { alSeleccionarAmbiente(nombre) },
                    shape = RoundedCornerShape(50),
                    color = if (activo) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        0.6.dp,
                        if (activo) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        }
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icono,
                            contentDescription = null,
                            tint = if (activo) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = nombre,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                            color = if (activo) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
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
