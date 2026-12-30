package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.domain.Libro
import com.litnook.domain.Mascota
import com.litnook.domain.Reto
import com.litnook.domain.SesionLectura
import com.litnook.util.FechasUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar


/**
 * Representa el estado inmutable de la interfaz para la pantalla de Hábitos y Estadísticas.
 *
 * @property mascota Estado actual de la mascota virtual Nook (nivel, ánimo y racha de días).
 * @property retos Lista de retos de lectura activos o completados por el usuario.
 * @property librosEnProgreso Libros en estado [Libro.ESTADO_LEYENDO] para el selector de la pestaña Estudio.
 * @property totalLibrosLeidos Recuento total de libros en estado [Libro.ESTADO_LEIDO].
 * @property sesiones Historial completo de sesiones de lectura registradas.
 * @property totalMinutosLeidos Suma total de minutos de lectura registrados.
 * @property totalPaginasLeidas Suma total de páginas avanzadas en las sesiones.
 * @property paginasSemana Lista de 7 enteros (lunes a domingo) con las páginas leídas en la semana actual.
 * @property minutosSemana Lista de 7 enteros (lunes a domingo) con los minutos leídos en la semana actual.
 * @property sesionesHoy Número de sesiones registradas durante el día de hoy.
 * @property minutosHoy Total de minutos enfocados/leídos durante el día de hoy.
 * @property cargando Indica si se están cargando los datos iniciales.
 * @property error Mensaje de error en caso de fallo, o null si no hay errores.
 */
data class HabitosUiState(
    val mascota: Mascota? = null,
    val retos: List<Reto> = emptyList(),
    val librosEnProgreso: List<Libro> = emptyList(),
    val totalLibrosLeidos: Int = 0,
    val sesiones: List<SesionLectura> = emptyList(),
    val totalMinutosLeidos: Int = 0,
    val totalPaginasLeidas: Int = 0,
    val paginasSemana: List<Int> = List(7) { 0 },
    val minutosSemana: List<Int> = List(7) { 0 },
    val sesionesHoy: Int = 0,
    val minutosHoy: Int = 0,
    val cargando: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel de la pantalla de Hábitos, Estadísticas, Retos y Temporizador de Estudio.
 *
 * Observa los flujos reactivos de Room a través de [LitNookGestor] y ofrece operaciones
 * CRUD para los retos y el registro de sesiones de enfoque desde el temporizador de Nook.
 */
class HabitosViewModel(
    private val gestor: LitNookGestor
) : ViewModel() {
    /** Estado interno mutable, modificable únicamente desde dentro del ViewModel */
    private val _uiState = MutableStateFlow(HabitosUiState())

    /** Estado público de solo lectura que observa la pantalla. */
    val uiState: StateFlow<HabitosUiState> = _uiState.asStateFlow()


    init {
        cargarMascota()
        observarDatosHabitos()
    }

    private fun observarDatosHabitos() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true) }

            try {
                combine(
                    gestor.obtenerTodosLosLibros(),
                    gestor.obtenerTodasLasSesiones(),
                    gestor.obtenerTodosLosRetos()
                ) { listaLibros, listaSesiones, listaRetos ->
                    Triple(listaLibros, listaSesiones, listaRetos)
                }.collect { (listaLibros, listaSesiones, listaRetos) ->
                    val leyendo = listaLibros.filter { it.estadoLectura == Libro.ESTADO_LEYENDO }
                    val leidos = listaLibros.count { it.estadoLectura == Libro.ESTADO_LEIDO }
                    val stats = calcularEstadisticasSesiones(listaSesiones)
                    val retosConProgreso = calcularRetosConProgreso(listaRetos, listaLibros, listaSesiones)

                    _uiState.update {
                        it.copy(
                            librosEnProgreso = leyendo,
                            totalLibrosLeidos = leidos,
                            sesiones = listaSesiones,
                            totalMinutosLeidos = stats.minutosTotales,
                            totalPaginasLeidas = stats.paginasTotales,
                            paginasSemana = stats.paginasSemana,
                            minutosSemana = stats.minutosSemana,
                            sesionesHoy = stats.bloquesHoy,
                            minutosHoy = stats.minutosHoy,
                            retos = retosConProgreso,
                            cargando = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(cargando = false, error = "Error al cargar los hábitos: ${e.message}")
                }
            }
        }
    }

    private data class EstadisticasSesiones(
        val minutosTotales: Int,
        val paginasTotales: Int,
        val paginasSemana: List<Int>,
        val minutosSemana: List<Int>,
        val bloquesHoy: Int,
        val minutosHoy: Int
    )



    /**
     * Observa el estado de la mascota.
     */
    private fun cargarMascota() {
        viewModelScope.launch {
            gestor.obtenerMascota().collect { mascota ->
                _uiState.update { it.copy(mascota = mascota) }
            }
        }
    }

    /**
     * Observa el historial de sesiones de lectura, calcula los minutos que se han pasado leyendo
     * totales y las páginas totales avanzadas.
     */
    private fun calcularEstadisticasSesiones(listaSesiones: List<SesionLectura>): EstadisticasSesiones {

        val minutosTotales = listaSesiones.sumOf { it.minutosLeidos }
        val paginasTotales = listaSesiones.sumOf { it.paginasAvanzadas }

        val ahora = System.currentTimeMillis()
        val (inicioSemana, finSemana) = FechasUtil.obtenerRangoSemanaActual()
        val paginasPorDia = MutableList(7) { 0 }
        val minutosPorDia = MutableList(7) { 0 }


        var bloquesHoy = 0
        var minsHoy = 0
        val calendarioSesion = Calendar.getInstance()

        listaSesiones.forEach { sesion ->
            calendarioSesion.timeInMillis = sesion.fecha

            // Estadísticas de la semana actual
            if (sesion.fecha in inicioSemana..finSemana) {
                val indiceDia = FechasUtil.convertirDiaSemanaAIndice(
                    calendarioSesion.get(Calendar.DAY_OF_WEEK)
                )
                paginasPorDia[indiceDia] += sesion.paginasAvanzadas
                minutosPorDia[indiceDia] += sesion.minutosLeidos
            }

            // Estadísticas de hoy (pestaña Estudio)
            if (FechasUtil.esMismoDia(ahora, sesion.fecha) && sesion.minutosLeidos > 0) {
                bloquesHoy += 1
                minsHoy += sesion.minutosLeidos
            }
        }

        return EstadisticasSesiones(
            minutosTotales = minutosTotales,
            paginasTotales = paginasTotales,
            paginasSemana = paginasPorDia,
            minutosSemana = minutosPorDia,
            bloquesHoy = bloquesHoy,
            minutosHoy = minsHoy
        )

    }

    /**
     * Guarda un nuevo reto de lectura en la base de datos.
     *
     * @param titulo Titulo del Reto
     * @param periodo Tipo de periodo del Reto ([Reto.PERIODO_SEMANAL], [Reto.PERIODO_ANUAL], [Reto.PERIODO_MENSUAL], [Reto.PERIODO_LIBRE])
     * @param tipoMeta Tipo de meta del Reto ([Reto.TIPO_LIBROS], [Reto.TIPO_MINUTOS], [Reto.TIPO_PAGINAS])
     * @param objetivoCantidad Cantidad objetivo que se propone el usuario.
     */
    fun agregarReto(
        titulo: String,
        periodo: String,
        tipoMeta: String,
        objetivoCantidad: Int
    ) {
        if (titulo.isBlank() || objetivoCantidad <= 0) return

        val ahora = System.currentTimeMillis()
        val fechaFin = calcularFechaFin(ahora, periodo)

        viewModelScope.launch {
            gestor.insertarReto(
                Reto(
                    titulo = titulo.trim(),
                    periodo = periodo,
                    tipoMeta = tipoMeta,
                    objetivoCantidad = objetivoCantidad,
                    progresoActual = 0,
                    fechaInicio = ahora,
                    fechaFin = fechaFin,
                    completado = false
                )
            )
        }
    }

    /**
     * Actualiza un reto existente en Room
     */
    fun actualizarReto(reto: Reto) {
        viewModelScope.launch {
            val completado = reto.progresoActual >= reto.objetivoCantidad
            gestor.actualizarReto(
                reto.copy(
                    titulo = reto.titulo.trim(),
                    completado = completado
                )
            )
        }
    }

    /**
     * Elimina un reto de la base de datos.
     *
     * @param reto Instancia de [Reto] que se desea eliminar.
     */
    fun eliminarReto(reto: Reto) {
        viewModelScope.launch {
            gestor.eliminarReto(reto)
        }
    }


    /**
     * Registra una sesión de lectura/enfoque al completar el temporizador en la pestaña Estudio.
     *
     * @param idLibro Id del libro seleccionado, o `null` si se eligió "Lectura libre".
     * @param minutos Duración completada en minutos.
     */
    fun registrarSesionEstudio(idLibro: Int?, minutos: Int) {
        if (minutos <= 0) return

        viewModelScope.launch {
            try {

                val ahora = System.currentTimeMillis()

                // Si hay un libro real seleccionado, se persiste
                if (idLibro != null) {
                    gestor.insertarSesionLectura(
                        SesionLectura(
                            idLibro = idLibro,
                            fecha = ahora,
                            minutosLeidos = minutos,
                            paginasAvanzadas = 0
                        )
                    )
                }

                // Se actualiza la experiencia y la racha de Nook
                gestor.actualizarMascotaTrasLectura(minutos, ahora)
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = "Error al guardar la sesión: ${e.message}")
                }
            }
        }
    }


    private fun calcularFechaFin(inicioMs: Long, periodo: String): Long {
        val calendario = Calendar.getInstance().apply { timeInMillis = inicioMs }
        when (periodo) {
            Reto.PERIODO_SEMANAL -> calendario.add(Calendar.DAY_OF_YEAR, 7)
            Reto.PERIODO_MENSUAL -> calendario.add(Calendar.MONTH, 1)
            Reto.PERIODO_ANUAL -> calendario.add(Calendar.YEAR, 1)
            else -> calendario.add(Calendar.YEAR, 10)   // Fecha arbitraria lejana
        }

        return calendario.timeInMillis
    }

    /**
     * Limpia el mensaje de error actual una vez mostrado por pantalla.
     */
    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    private fun calcularRetosConProgreso(
        retos: List<Reto>,
        libros: List<Libro>,
        sesiones: List<SesionLectura>
    ): List<Reto> {
        return retos.map { reto ->
            val progresoCalculado = when (reto.tipoMeta) {
                Reto.TIPO_LIBROS -> libros.count { libro ->
                    val fechaFin = libro.fechaFinalizacion
                    libro.estadoLectura == Libro.ESTADO_LEIDO &&
                    fechaFin != null &&
                    fechaFin in reto.fechaInicio..reto.fechaFin
                }

                Reto.TIPO_PAGINAS -> sesiones
                    .filter { it.fecha in reto.fechaInicio..reto.fechaFin }
                    .sumOf { it.paginasAvanzadas }

                Reto.TIPO_MINUTOS -> sesiones
                    .filter { it.fecha in reto.fechaInicio..reto.fechaFin }
                    .sumOf { it.minutosLeidos }

                else -> reto.progresoActual
            }

            reto.copy(
                progresoActual = progresoCalculado,
                completado = progresoCalculado >= reto.objetivoCantidad && reto.objetivoCantidad > 0
            )
        }
    }
}