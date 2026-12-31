package com.litnook.ui.screens


import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.litnook.R
import com.litnook.ui.theme.LitNookTheme
import com.litnook.ui.theme.PaletaAmbiente
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.DropdownMenu
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.ui.Alignment
import coil.compose.AsyncImage

/**
 * Pantalla de Perfil y Ajustes de LitNook (T-11).
 *
 * Muestra la información principal del lector (avatar de Nook, nombre y nivel)
 * junto con el progreso de su meta anual de lectura. Recibe el estado de la paleta
 * actual mediante elevación de estado (*state hoisting*) para delegar el cambio de
 * tema en MainActivity / NavegacionApp.
 *
 * @param nombreUsuario Nombre del lector que se muestra en la tarjeta principal.
 * @param nivelNook Nivel actual alcanzado por la mascota virtual Nook.
 * @param librosLeidosAnio Cantidad de libros terminados durante el año en curso.
 * @param metaAnual Objetivo total de libros marcado para el año.
 * @param paletaActual Paleta de ambiente activa en la aplicación (por defecto [PaletaAmbiente.MINIMAL]).
 * @param alCambiarPaleta Función callback que se ejecutará al elegir otra paleta de tema.
 */
@Composable
fun PerfilPantalla(
    uiState: PerfilUiState = PerfilUiState(),
    alCambiarNombre: (String) -> Unit = {},
    alCambiarCita: (String) -> Unit = {},
    alCambiarAvatar: (String) -> Unit = {},
    alSubirFoto: () -> Unit = {},
    alCambiarPaleta: (PaletaAmbiente) -> Unit = {},
    alCambiarRecordatorio: (Boolean) -> Unit = {},
    alExportarCopia: () -> Unit = {},
    alImportarCopia: () -> Unit = {}

) {
    // Estado local para previsualizar el nombre en la pantalla y el nombre
    var editandoNombre by remember { mutableStateOf(false) }
    var nombreInput by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    //Frase bio del usuario

    var editandoCita by remember { mutableStateOf(false) }
    var citaInput by remember { mutableStateOf("") }

    // Avatares disponibles de Nook (selector interactivo)
    val avataresDisponibles = remember {
        listOf(
            "nook_base" to R.drawable.nook_base,
            "nook_happy" to R.drawable.nook_happy,
            "nook_lado" to R.drawable.nook_lado,
            "nook_close" to R.drawable.nook_close
        )
    }
    val avatarActualRes = avataresDisponibles.find { it.first == uiState.avatarPerfil }?.second ?: R.drawable.nook_base

    var mostrarSelectorAvatar by remember { mutableStateOf(false) }
    //Recordatorios
    val horaRecordatorio = "21:00"

    // Al entrar en modo edición, enfocamos el campo automáticamente para abrir el teclado y editar nombre
    LaunchedEffect(editandoNombre) {
        if (editandoNombre) {
            focusRequester.requestFocus()
        }
    }


    val progresoMeta = if (uiState.metaAnual > 0) {

        (uiState.librosLeidosAnio.toFloat() / uiState.metaAnual.toFloat()).coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        //Cabecera editorial
        item {
            Column {
                Text(
                    text = "TU CUENTA",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Perfil",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        //Tarjeta del lector
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                        Box(contentAlignment = Alignment.Center) {
                            //Avatar circular centrado (tocar para abrir el selector)
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(
                                        width = 1.5.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                        shape = CircleShape
                                    )
                                    .clickable { mostrarSelectorAvatar = true },
                                contentAlignment = Alignment.Center
                            ) {
                                val esFotoPropia = uiState.avatarPerfil.startsWith("file://")  ||
                                        uiState.avatarPerfil.startsWith("content://")

                                if (esFotoPropia) {
                                    AsyncImage(
                                        model = uiState.avatarPerfil,
                                        contentDescription = "Foto de perfil del lector",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = avatarActualRes),
                                        contentDescription = "Avatar de Nook",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(8.dp),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }

                            //Icono abajo a la derecha indicando que se puede editar la foto
                            Surface(
                                onClick = { mostrarSelectorAvatar = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                modifier = Modifier
                                    .size(26.dp)
                                    .align(Alignment.BottomEnd)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit, // o Icons.Outlined.PhotoCamera
                                        contentDescription = "Cambiar foto de perfil",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }

                            //Ventana selector de icono

                        DropdownMenu(
                            expanded = mostrarSelectorAvatar,
                            onDismissRequest = { mostrarSelectorAvatar = false },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                width = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Fila con los 4 avatares de Nook en forma de icono
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    avataresDisponibles.forEach { (idAvatar, resId)->
                                        val seleccionado = idAvatar == uiState.avatarPerfil
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .border(
                                                    width = if (seleccionado) 2.dp else 1.dp,
                                                    color = if (seleccionado) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                                    },
                                                    shape = CircleShape
                                                )
                                                .clickable {
                                                    alCambiarAvatar(idAvatar)
                                                    mostrarSelectorAvatar = false
                                                },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = resId),
                                                contentDescription = "Opción de avatar Nook",
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(5.dp),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                                )

                                // Botón maquetado para subir foto propia desde la galería
                                OutlinedButton(
                                    onClick = {
                                        mostrarSelectorAvatar = false
                                        alSubirFoto()
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        width = 0.8.dp,
                                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Subir foto",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }

                            }
                        }
                    }


                    //Nombre y nivel centrados debajo del avatar
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (editandoNombre) {
                                BasicTextField(
                                    value = nombreInput,
                                    onValueChange = { nombreInput = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            val limpio = nombreInput.trim()
                                            alCambiarNombre(limpio)
                                            editandoNombre = false
                                        }
                                    ),
                                    modifier = Modifier
                                        .focusRequester(focusRequester)
                                        .padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = {
                                    val limpio = nombreInput.trim()
                                    alCambiarNombre(limpio)
                                    editandoNombre = false
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Guardar nombre",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            } else {
                                Text(
                                    text = if (uiState.nombreUsuario.isNotBlank()) uiState.nombreUsuario else "Lector",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                IconButton(
                                    onClick = {
                                        nombreInput = uiState.nombreUsuario
                                        editandoNombre = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Editar nombre",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        }

                        //Subtitulo debajo del nombre
                        Text(
                            text = "Leyendo con Nook · Nv. ${uiState.nivelNook}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        // Bio editable (tocar para escribir una frase o cita)
                        if (editandoCita) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                BasicTextField(
                                    value = citaInput,
                                    onValueChange = { if (it.length <= 80) citaInput = it },
                                    maxLines = 2,
                                    textStyle = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            val limpia = citaInput.trim()
                                            alCambiarCita(limpia)
                                            editandoCita = false
                                        }
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                                IconButton(
                                    onClick = {
                                        val limpia = citaInput.trim()
                                        alCambiarCita(limpia)
                                        editandoCita = false
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Guardar bio",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = if (uiState.citaUsuario.isNotBlank()) {
                                    "«${uiState.citaUsuario}»"
                                } else {
                                    "Añade tu frase o cita favorita..."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (uiState.citaUsuario.isNotBlank()) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .padding(top = 6.dp, start = 16.dp, end = 16.dp)
                                    .clickable {
                                        citaInput = uiState.citaUsuario
                                        editandoCita = true
                                    }
                            )
                        }
                    }

                    //Meta anual de lectura ocupando todo el ancho debajo
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Meta anual de lectura",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.librosLeidosAnio} / ${uiState.metaAnual} libros",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        LinearProgressIndicator(
                            progress = { progresoMeta },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = MaterialTheme.colorScheme.tertiary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

    }
        //Tarjeta selector de temas
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Paleta de ambiente",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Elige el estilo visual de tu refugio",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Carrusel horizontal con todos los temas de PaletaAmbiente
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(PaletaAmbiente.entries) { paleta ->
                            val seleccionada = paleta == uiState.paletaActual
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.clickable { alCambiarPaleta(paleta) }
                            ) {
                                // Círculo bicolor: fondo (acento) + centro (muestra principal)
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(paleta.colorAcento)
                                        .border(
                                            width = if (seleccionada) 2.5.dp else 1.dp,
                                            color = if (seleccionada) {
                                                MaterialTheme.colorScheme.tertiary
                                            } else {
                                                MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(paleta.colorMuestra)
                                    )
                                }

                                Text(
                                    text = paleta.nombreVisible,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal,
                                    color = if (seleccionada) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
        //Tarjeta Recordatorio diario
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Recordatorio diario",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (uiState.recordatorioActivo) {
                                    "Aviso cada día a las $horaRecordatorio"
                                } else {
                                    "Notificaciones desactivadas"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Switch(
                        checked = uiState.recordatorioActivo,
                        onCheckedChange = alCambiarRecordatorio,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }
        //Copia local guardado
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    0.5.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Copia de seguridad local",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tus libros y notas se guardan solo en tu dispositivo",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = alExportarCopia,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                0.8.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudUpload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Exportar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        OutlinedButton(
                            onClick = alImportarCopia,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                0.8.dp,
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Importar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}



@Preview(showBackground = true, name = "Perfil - Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Perfil - Modo Oscuro"
)
@Composable
private fun VistaPreviaPerfil() {
    LitNookTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            PerfilPantalla()
        }
    }
}