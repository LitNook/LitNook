package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.domain.Libro
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


/**
 * Estado inmutable de la interfaz para la pantalla de detalle de una estantería.
 *
 * @property idEstanteria Identificador de la estantería visualizada.
 * @property nombreEstanteria Nombre visible de la estantería.
 * @property librosEnEstanteria Libros actualmente vinculados a esta estantería.
 * @property todosLosLibros Colección completa de libros del usuario (para añadir o quitar).
 * @property cargando Indica si se están recuperando los datos iniciales.
 * @property error Mensaje de error si falla alguna operación, o `null` si no hay errores.
 */
data class EstanteriaUiState(
    val idEstanteria: Int = 0,
    val nombreEstanteria: String = "",
    val librosEnEstanteria: List<Libro> = emptyList(),
    val todosLosLibros: List<Libro> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel encargado de gestionar los libros de una estantería concreta
 * y su vinculación/desvinculación en Room a través de [LitNookGestor].
 */
class EstanteriaViewModel(
    private val gestor: LitNookGestor
) : ViewModel() {

    private val _uiState = MutableStateFlow(EstanteriaUiState())
    val uiState: StateFlow<EstanteriaUiState> = _uiState.asStateFlow()

    private var estanteriaJob: Job? = null
    private var librosJob: Job? = null

    fun cargarEstanteria(idEstanteria: Int, nombreEstanteria: String) {
        // Cancelamos cualquier corrutina que pudiera haberse quedado activa para evitar duplicidad
        estanteriaJob?.cancel()
        librosJob?.cancel()

        _uiState.update {
            it.copy(
                idEstanteria = idEstanteria,
                nombreEstanteria = nombreEstanteria,
                cargando = true,
                error = null
            )
        }

        // Observa la estantería y sus libros
        estanteriaJob = viewModelScope.launch {
            try {
                gestor.obtenerEstanteriaConLibrosPorId(idEstanteria).collect { relacion ->
                    _uiState.update {
                        it.copy(
                            nombreEstanteria = relacion?.estanteria?.nombre ?: it.nombreEstanteria,
                            librosEnEstanteria = relacion?.libros ?: emptyList(),
                            cargando = false
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        cargando = false,
                        error = "Error al cargar la estantería: ${e.message}"
                    )
                }
            }
        }

        // Observa todos los libros guardados para poder añadirlos o quitarlos
        librosJob = viewModelScope.launch {
            gestor.obtenerTodosLosLibros().collect { listaCompleta ->
                _uiState.update { it.copy(todosLosLibros = listaCompleta) }
            }
        }

    }

    /**
     * Vincula o desvincula un libro de la estantería actual según si ya estaba incluido.
     *
     * @param idLibro Identificador del libro a alternar.
     */
    fun alternarLibroEnEstanteria(idLibro: Int) {
        val idEstanteria = _uiState.value.idEstanteria

        if (idEstanteria == 0) return

        val libroEstaEnEstanteria = _uiState.value.librosEnEstanteria.any { it.idLibro == idLibro }

        viewModelScope.launch {
            if (libroEstaEnEstanteria) {
                gestor.desvincularLibroEstanteria(idLibro, idEstanteria)
            } else {
                gestor.vincularLibroEstanteria(idLibro, idEstanteria)
            }
        }
    }

    fun limpiarError() {
        _uiState.update {
            it.copy(error = null)
        }
    }
}