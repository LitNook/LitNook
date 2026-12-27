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
import androidx.compose.foundation.layout.fillMaxHeight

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
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaEstadistica(
                            valor = "3.420",
                            etiqueta = "Páginas totales",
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
                            modifier = Modifier.weight(1f)
                        )
                        TarjetaEstadistica(
                            valor = "14 días",
                            etiqueta = "Mejor racha",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

            }
            //Estadística semanal
            item {
                TarjetaActividadSemanal()
            }
        } else {
            //Modo temporizador
            item {
                    TarjetaTemporizadorEnfoque()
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
@Composable
private fun TarjetaTemporizadorEnfoque(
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

    var estadoNook by remember { mutableStateOf("BASE") }
    LaunchedEffect(temporizadorActivo) {
        if (temporizadorActivo) {
            while (true) {
                estadoNook = "CAFE_1"
                delay(3500L)
                estadoNook = "CAFE_2"
                delay(2000L)
            }
        } else {
            while (true) {
                estadoNook = "BASE"
                delay(3200L)
                estadoNook = "OJOS_CERRADOS"
                delay(160L)
                estadoNook = "BASE"
                delay(2000L)
                estadoNook = "MIRANDO"
                delay(1300L)
            }
        }
    }

    val imagenNook = when (estadoNook) {
        "OJOS_CERRADOS" -> R.drawable.nook_close
        "MIRANDO" -> R.drawable.nook_lado
        "CAFE_1" -> R.drawable.nook_coffee
        "CAFE_2" -> R.drawable.nook_drinking
        else -> R.drawable.nook_base
    }

    val colorAnillo = MaterialTheme.colorScheme.primary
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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