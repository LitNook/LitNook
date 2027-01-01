package com.litnook.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.litnook.ui.screens.BibliotecaPantalla
import com.litnook.ui.screens.BuscarPantalla
import com.litnook.ui.theme.LitNookTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager
import com.litnook.data.local.BackUpManager
import com.litnook.ui.screens.BibliotecaViewModel
import com.litnook.ui.screens.BuscarPantallaViewModel
import com.litnook.ui.screens.DetalleLibroPantalla
import com.litnook.ui.screens.DetalleLibroViewModel
import com.litnook.ui.screens.EstanteriaPantalla
import com.litnook.ui.screens.EstanteriaViewModel
import com.litnook.ui.screens.InicioPantalla
import com.litnook.ui.screens.InicioViewModel
import com.litnook.ui.screens.LibroPrueba
import com.litnook.ui.screens.LitNookViewModelFactory
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import dev.chrisbanes.haze.hazeChild
import com.litnook.ui.screens.HabitosPantalla
import com.litnook.ui.screens.HabitosViewModel
import com.litnook.ui.screens.PerfilPantalla
import com.litnook.ui.screens.PerfilViewModel
import com.litnook.ui.theme.PaletaAmbiente
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Composable principal que actúa como estructura base (contenedor) de toda la aplicación.
 * Combina una barra de navegación inferior (NavigationBar) con un gestor de rutas (NavHost)
 * que va intercambiando las pantallas sin necesidad de cambiar de Activity.
 */
@Composable
fun NavegacionApp(
    gestor: LitNookGestor? = null,
    preferenciasManager: PreferenciasManager? = null,
    //Cambiar modo oscuro o claro pantalla principal
    modoOscuro: Boolean = false,
    alCambiarTema: () -> Unit = {},
    alAbrirLibro: (LibroPrueba) -> Unit = {},
    paletaActual: PaletaAmbiente = PaletaAmbiente.MINIMAL,
    alCambiarPaleta: (PaletaAmbiente) -> Unit = {}
){


    //Controlador de navegación: recuerda en qué pantalla estamos y el historial de navegación
    val controladorNavegacion = rememberNavController()

    val entradaActual by controladorNavegacion.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val hazeState = remember { HazeState() }
    val factory: LitNookViewModelFactory? = remember(gestor, preferenciasManager) {
        if (gestor != null && preferenciasManager != null) {
            LitNookViewModelFactory(gestor, preferenciasManager)
        } else {
            null
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Contenedor para que la barra flote con margen respecto a los bordes de la pantalla
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                   modifier = Modifier
                       .fillMaxWidth()
                       .hazeChild(
                           state = hazeState,
                           shape = RoundedCornerShape(32.dp),
                           style = HazeDefaults.style(
                               backgroundColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.20f),
                               blurRadius = 20.dp
                           )
                       ),
                    shape = RoundedCornerShape(32.dp),
                    color = Color.Transparent,
                    border = BorderStroke(
                        width = 0.8.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (modoOscuro) 0.08f else 0.75f),
                                Color.White.copy(alpha = if (modoOscuro) 0.0f else 0.08f)
                            )
                        )
                    ),
                    shadowElevation = 0.dp
                ) {

                    // Barra de navegación inferior con las 5 pestañas principales
                    NavigationBar(
                        containerColor = Color.Transparent, // Transparente para dejar ver el efecto cristal
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0.dp)
                    ) {
                        RutaPrincipal.listaPestanas.forEach { pestana ->
                            val estaSeleccionada = rutaActual == pestana.ruta ||
                                    (pestana == RutaPrincipal.Biblioteca && rutaActual?.startsWith("estanteria") == true)

                            NavigationBarItem(
                                selected = estaSeleccionada,
                                onClick = {
                                    // Navegamos a la ruta de la pestaña pulsada
                                    controladorNavegacion.navigate(pestana.ruta) {
                                        // Evita que se acumulen decenas de pantallas al pulsar pestañas
                                        popUpTo(controladorNavegacion.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    // Elegimos el icono según si la pestaña está activa o no
                                    val icono = if (estaSeleccionada) {
                                        pestana.iconoSeleccionado
                                    } else {
                                        pestana.iconoSinSeleccionar
                                    }
                                    // Si es un SVG propio usa painterResource si es Search usa imageVector
                                    when (icono) {
                                        is IconoPantalla.Drawable -> Icon(
                                            painter = painterResource(id = icono.id),
                                            contentDescription = pestana.titulo,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        is IconoPantalla.Vector -> Icon(
                                            imageVector = icono.imageVector,
                                            contentDescription = pestana.titulo,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = pestana.titulo,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                                    indicatorColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unselectedIconColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                                    unselectedTextColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)
                                )
                            )
                        }
                    }
                }
            }
        }

    ) { margenesInternos ->
        //NavHost es el contenedor central donde se dibujan las pantallas.
        NavHost(
            navController = controladorNavegacion,
            startDestination = RutaPrincipal.Inicio.ruta, // Pantalla que se abre al arrancar la app
            modifier = Modifier
                .padding(top = margenesInternos.calculateTopPadding())
                .haze(state = hazeState)
        ) {
            // Registramos cada ruta y qué Composable debe mostrarse al entrar en ella
            composable(RutaPrincipal.Inicio.ruta) {
                if (factory != null) {
                    val inicioViewModel: InicioViewModel = viewModel(factory = factory)
                    val uiState by inicioViewModel.uiState.collectAsState()

                    InicioPantalla(
                        uiState = uiState,
                        modoOscuro = modoOscuro,
                        alCambiarTema = alCambiarTema,
                        alRegistrarPaginas = { inicioViewModel.registrarPaginasRapidas(15) },
                        alAbrirLibro = { libro ->
                            controladorNavegacion.navigate("detalle_libro/${libro.idLibro}")
                        }
                    )
                } else {
                    InicioPantalla(
                        modoOscuro = modoOscuro,
                        alCambiarTema = alCambiarTema
                    )
                }
            }

            composable(RutaPrincipal.Biblioteca.ruta) {
                if (factory != null) {
                    val bibliotecaViewModel: BibliotecaViewModel = viewModel(factory = factory)
                    val uiState by bibliotecaViewModel.uiState.collectAsState()

                    BibliotecaPantalla(
                        uiState = uiState,
                        alCambiarTextoBusqueda = bibliotecaViewModel::actualizarTextoBusqueda,
                        alCambiarFiltroEstado = bibliotecaViewModel::cambiarFiltroEstado,
                        alCrearEstanteria = bibliotecaViewModel::crearEstanteria,
                        alEliminarEstanteria = bibliotecaViewModel::eliminarEstanteria,
                        alAbrirEstanteria = { estanteria ->
                            controladorNavegacion.navigate("estanteria/${estanteria.idEstanteria}/${estanteria.nombre}")
                        },
                        alAbrirLibro = { libro ->
                            controladorNavegacion.navigate("detalle_libro/${libro.idLibro}")
                        },
                        alEliminarLibro = { libro ->
                            bibliotecaViewModel.eliminarLibro(libro)
                        }
                    )
                } else {
                    BibliotecaPantalla()
                }
            }
            composable(RutaPrincipal.Buscar.ruta) {
                if (factory != null) {
                    val buscarPantallaViewModel: BuscarPantallaViewModel =
                        viewModel(factory = factory)
                    val uiState by buscarPantallaViewModel.uiState.collectAsState()

                    BuscarPantalla(
                        uiState = uiState,
                        onConsultaChange = buscarPantallaViewModel::onConsultaChange,
                        onBuscarClick = buscarPantallaViewModel::buscarLibros,
                        onAgregarLibro = buscarPantallaViewModel::agregarLibro,
                        onEscanearClick = {
                            // navegar a pantalla del escáner ISBN
                        },
                        onLimpiarError = buscarPantallaViewModel::limpiarError
                    )
                } else {
                    BuscarPantalla(
                        uiState = com.litnook.ui.screens.BuscarUiState(),
                        onConsultaChange = {},
                        onBuscarClick = {},
                        onAgregarLibro = {},
                        onEscanearClick = {}
                    )
                }
            }
            composable(RutaPrincipal.Habitos.ruta) {
                if (factory != null) {
                    val habitosViewModel: HabitosViewModel = viewModel(factory = factory)
                    val uiState by habitosViewModel.uiState.collectAsState()


                    HabitosPantalla(
                        uiState = uiState,
                        alCrearReto = habitosViewModel::agregarReto,
                        alActualizarReto = habitosViewModel::actualizarReto,
                        alEliminarReto = habitosViewModel::eliminarReto,
                        alRegistrarSesionEstudio = habitosViewModel::registrarSesionEstudio
                    )
                } else {
                    HabitosPantalla()
                }
            }
            composable(RutaPrincipal.Perfil.ruta) {
                if (factory != null) {
                    val context = LocalContext.current
                    val scope = rememberCoroutineScope()
                    val backUpManager = remember { BackUpManager(context) }

                    val perfilViewModel: PerfilViewModel = viewModel(factory = factory)
                    val uiState by perfilViewModel.uiState.collectAsState()

                    // Launcher para exportar
                    val exportarLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.CreateDocument("application/json")
                    ) { uri ->
                        if (uri != null && gestor != null) {
                            scope.launch {
                                val datos = gestor.exportarDatos()
                                backUpManager.exportarJson(uri, datos)
                                    .onSuccess { Toast.makeText(context, "Copia exportada correctamente", Toast.LENGTH_SHORT).show()}
                                    .onFailure { Toast.makeText(context, "Error al exportar: ${it.message}", Toast.LENGTH_SHORT).show()}
                            }
                        }
                    }

                    // Launcher para importar
                    val importarLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.OpenDocument()
                    ) { uri ->
                        if (uri != null && gestor != null) {
                            scope.launch {
                                backUpManager.importarJson(uri)
                                    .onSuccess { datos ->
                                        gestor.restaurarDatos(datos)
                                        Toast.makeText(context, "Copia restaurada correctamente",
                                            Toast.LENGTH_SHORT). show()
                                    }
                                    .onFailure { Toast.makeText(context, "Error al importar: ${it.message}",
                                        Toast.LENGTH_SHORT).show()
                                    }
                            }
                        }
                    }

                    // Launcher para elegir foto propia de la galería
                    val fotoPerfilLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.PickVisualMedia()
                    ) { uri ->
                        if (uri != null) {
                            scope.launch(Dispatchers.IO) {
                                runCatching {
                                    val archivoDestino = java.io.File(context.filesDir, "avatar_perfil.jpg")
                                    context.contentResolver.openInputStream(uri)?.use { input ->
                                        archivoDestino.outputStream().use { output ->
                                            input.copyTo(output)
                                        }
                                    }  ?: error("No se pudo leer la imagen seleccionada")

                                    val rutaUnica = "${android.net.Uri.fromFile(archivoDestino)}?t=${System.currentTimeMillis()}"
                                    perfilViewModel.guardarAvatar(rutaUnica)
                                }.onFailure {
                                    launch(Dispatchers.Main) {
                                        Toast.makeText(context, "Error al cargar la foto: ${it.message}", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }

                    PerfilPantalla(
                        uiState = uiState,
                        alCambiarNombre = perfilViewModel::guardarNombre,
                        alCambiarCita = perfilViewModel::guardarCita,
                        alCambiarAvatar = perfilViewModel::guardarAvatar,
                        alSubirFoto = { fotoPerfilLauncher.launch(PickVisualMediaRequest(
                            ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        alCambiarPaleta = perfilViewModel::cambiarPaleta,
                        alCambiarRecordatorio = perfilViewModel::cambiarRecordatorio,
                        alExportarCopia = { exportarLauncher.launch("litnook_backup.json") },
                        alImportarCopia = { importarLauncher.launch(arrayOf("application/json")) }
                    )
                } else {
                    PerfilPantalla()
                }
            }

            composable("estanteria/{id}/{nombre}") { backStackEntry ->
                val estanteriaId = backStackEntry.arguments?.getString("id")?.toIntOrNull()
                val nombre = backStackEntry.arguments?.getString("nombre") ?: "Estantería"

                if (factory != null && estanteriaId != null) {
                    val estanteriaViewModel: EstanteriaViewModel = viewModel(factory = factory)
                    val uiState by estanteriaViewModel.uiState.collectAsState()

                    LaunchedEffect(estanteriaId) {
                        estanteriaViewModel.cargarEstanteria(estanteriaId, nombre)
                    }

                    EstanteriaPantalla(
                        uiState = uiState,
                        alVolver = { controladorNavegacion.popBackStack() },
                        alPulsarLibro = { libro ->
                            controladorNavegacion.navigate("detalle_libro/${libro.idLibro}")
                        },
                        alAlternarLibro = estanteriaViewModel::alternarLibroEnEstanteria
                    )

                } else {
                    EstanteriaPantalla (
                        alVolver = { controladorNavegacion.popBackStack() }
                    )
                }
            }

            composable("detalle_libro/{libroId}") { backStackEntry ->
                val libroId = backStackEntry.arguments?.getString("libroId")?.toIntOrNull()

                if (factory != null && libroId != null) {
                    val detalleLibroViewModel: DetalleLibroViewModel = viewModel(factory = factory)
                    val uiState by detalleLibroViewModel.uiState.collectAsState()
                    LaunchedEffect(libroId) {
                        detalleLibroViewModel.cargarLibro(libroId)
                    }

                    DetalleLibroPantalla(
                        uiState = uiState,
                        alVolver = { controladorNavegacion.popBackStack() },
                        alActualizarPaginas = detalleLibroViewModel::actualizarPaginasLeidas,
                        alRegistrarSesion = detalleLibroViewModel::registrarSesionLectura,
                        alCambiarValoracion = detalleLibroViewModel::actualizarValoracion,
                        alAlternarEstanteria = detalleLibroViewModel::alternarEstanteria
                    )

                } else {
                    DetalleLibroPantalla(
                        alVolver = { controladorNavegacion.popBackStack() }
                    )
                }
            }

        }
    }
}

/**
 * Pantalla temporal de marcador de posición (placeholder).
 * Se sustituirá por las pantallas reales (InicioPantalla, BibliotecaPantalla, etc.)
 */
@Composable
private fun PantallaProvisional(nombre: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = nombre,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}


//Preview del diseño
@Preview(showBackground = true, name = "Navegación Modo Claro")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Navegación Modo Oscuro"
)
@Composable
private fun VistaPreviaNavegacion() {
    LitNookTheme {
        NavegacionApp()
    }
}