package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager
import com.litnook.domain.Libro
import com.litnook.domain.Mascota
import com.litnook.domain.SesionLectura
import com.litnook.util.FechasUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Representa el estado inmutable de la interfaz para la pantalla de Inicio.
 *
 * @property libroActual Primer libro en estado "LEYENDO" para destacar en la tarjeta principal, o null si no hay ninguno.
 * @property librosEnProgreso Lista de todos los libros que el usuario está leyendo actualmente.
 * @property mascota Estado actual de la mascota virtual Nook (nivel, experiencia, ánimo y racha).
 * @property diasRachaSemana Lista de 7 booleanos (de lunes a domingo) que indican si hubo al menos una sesión de lectura ese día.
 * @property diasRachaCompletados Número total de días leídos en la semana actual (entre 0 y 7).
 * @property totalLibrosLeidos Contador total de libros marcados como "LEIDO".
 * @property cargando Indica si se están cargando los datos iniciales.
 * @property error Mensaje de error en caso de fallo, o null si todo va bien.
 */
data class InicioUiState(
    val nombreUsuario: String = "",
    val libroActual: Libro? = null,
    val librosEnProgreso: List<Libro> = emptyList(),
    val mascota: Mascota? = null,
    val diasRachaSemana: List<Boolean> = List(7) { false },
    val diasRachaCompletados: Int = 0,
    val totalLibrosLeidos: Int = 0,
    val cargando: Boolean = false,
    val error: String? = null
)

class InicioViewModel (
    private val gestor: LitNookGestor,
    private val preferenciasManager: PreferenciasManager
): ViewModel() {

    /** Estado interno mutable, modificable únicamente desde dentro del ViewModel. */
    private val _uiState = MutableStateFlow(InicioUiState())
    /** Estado público de solo lectura que observa la interfaz de Jetpack Compose. */
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    init {
        cargarResumenLectura()
        cargarMascota()
        cargarRachaSemanal()
        observarNombreUsuario()
    }

    private fun observarNombreUsuario() {
        viewModelScope.launch {
            preferenciasManager.nombreUsuario.collect { nombre ->
                _uiState.update { it.copy(nombreUsuario = nombre) }
            }
        }
    }

    /**
     * Recoge los libros que están en progreso [Libro.ESTADO_LEYENDO] y el recuento total de
     * libros [Libro.ESTADO_LEIDO]
     */
    private fun cargarResumenLectura() {
        viewModelScope.launch{
            _uiState.update { it.copy(cargando = true) }

            try {
                gestor.obtenerTodosLosLibros().collect { listaLibros ->
                    val leyendo = listaLibros.filter { it.estadoLectura == Libro.ESTADO_LEYENDO }
                    val leidos = listaLibros.count { it.estadoLectura == Libro.ESTADO_LEIDO }

                    _uiState.update {
                        it.copy(
                            libroActual = leyendo.firstOrNull(),
                            librosEnProgreso = leyendo,
                            totalLibrosLeidos = leidos,
                            cargando = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "Error al cargar el inicio: ${e.message}")
                }
            }
        }
    }

    /**
     * Observa el estado de Nook
     */
    private fun cargarMascota() {
        viewModelScope.launch {
            val existente = gestor.obtenerMascotaUnaVez()
            if (existente == null) {
                gestor.guardarOActualizarMascota(
                    Mascota(
                        idMascota = 1,
                        nivel = 1,
                        experiencia = 0,
                        estadoAnimo = Mascota.ESTADO_NORMAL,
                        rachaDias = 0,
                        ultimaInteraccion = 0L
                    )
                )
            }
            gestor.obtenerMascota().collect { mascotaActual ->
                _uiState.update {
                    it.copy(mascota = mascotaActual)
                }
            }
        }
    }

    /**
     * Observa las sesiones de la semana actual (lunes 00:00 a domingo 23:59) y calcula
     * qué días de la semana tienen al menos una sesión registrada.
     */
    private fun cargarRachaSemanal() {
        val (inicioLunes, finDomingo) = FechasUtil.obtenerRangoSemanaActual()

        viewModelScope.launch {
            gestor.obtenerSesionesEnRango(inicioLunes, finDomingo).collect { sesionLecturas ->
                val diasMarcados = MutableList(7) { false }
                val calendario = Calendar.getInstance()

                sesionLecturas.forEach { sesion ->
                    calendario.timeInMillis = sesion.fecha
                    val indiceDia =
                        FechasUtil.convertirDiaSemanaAIndice(calendario.get(Calendar.DAY_OF_WEEK))
                    diasMarcados[indiceDia] = true
                }

                _uiState.update {
                    it.copy(
                        diasRachaSemana = diasMarcados,
                        diasRachaCompletados = diasMarcados.count { marcado -> marcado }
                    )
                }
            }
        }
    }

    fun registrarPaginasRapidas(cantidad: Int = 15) {
        val libro = _uiState.value.libroActual ?: return

        viewModelScope.launch {
            try {
                val nuevasPaginasRaw = libro.paginasLeidas + cantidad
                val nuevasPaginas = if (libro.paginasTotales > 0) {
                    nuevasPaginasRaw.coerceAtMost(libro.paginasTotales)
                } else {
                    nuevasPaginasRaw
                }

                val paginasRealmenteSumadas = (nuevasPaginas - libro.paginasLeidas).coerceAtLeast(0)
                if (paginasRealmenteSumadas == 0)  return@launch

                val nuevoEstado = if (libro.paginasTotales in 1..nuevasPaginas) {
                    Libro.ESTADO_LEIDO
                } else {
                    libro.estadoLectura
                }

                val nuevaFechaFin = if (nuevoEstado == Libro.ESTADO_LEIDO) {
                    libro.fechaFinalizacion ?: System.currentTimeMillis()
                } else {
                    libro.fechaFinalizacion
                }

                // 1. Actualiza el libro
                gestor.actualizarLibro(
                    libro.copy(
                        paginasLeidas =  nuevasPaginas,
                        estadoLectura = nuevoEstado,
                        fechaFinalizacion = nuevaFechaFin
                    )
                )

                // 2. Registra la sesión de lectura para que la racha semanal se actualice sola
                val ahora = System.currentTimeMillis()
                gestor.insertarSesionLectura(
                    SesionLectura(
                        idLibro = libro.idLibro,
                        fecha = ahora,
                        minutosLeidos = 0,
                        paginasAvanzadas = paginasRealmenteSumadas
                    )
                )

                // 3. Actualiza racha general y experiencia de Nook
                gestor.actualizarMascotaTrasLectura(0, ahora)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Error al registrar páginas: ${e.message}")
                }
            }
        }
    }

    /**
     * Limpia el mensaje de error actual tras mostrarse en la interfaz.
     */
    fun limpiarError() {
        _uiState.update {
            it.copy(error = null)
        }
    }
}