package com.litnook.ui.pantallas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.domain.Libro
import com.litnook.util.IsbnUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


/**
 * Representa el estado de la interfaz de la pantalla de búsqueda de libros.
 *
 * @property consulta Texto introducido por el usuario (título, autor o ISBN).
 * @property resultados Lista de libros devueltos tras realizar una búsqueda en Google Books API.
 * @property sugerencias Listado inicial de libros recomendados cuando no hay búsqueda activa.
 * @property cargando Indica si hay una petición de búsqueda en curso.
 * @property error Mensaje descriptivo si la búsqueda falla, o `null` cuando no hay errores.
 */
data class BuscarUiState(
    val consulta: String = "",
    val resultados: List<Libro> = emptyList(),
    val sugerencias: List<Libro> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

/**
 * ViewModel encargado de gestionar la lógica y el estado de la pantalla de búsqueda.
 *
 * Coordina las consultas remotas a Google Books API a través de [LitNookGestor] y permite
 * añadir rápidamente cualquiera de los resultados a la biblioteca local en Room.
 *
 * @property gestor Intermediario de acceso a datos locales (Room) y remotos (Google Books API).
 */
class BuscarPantallaViewModel(
    private val gestor: LitNookGestor
): ViewModel() {

    private val _uiState = MutableStateFlow(BuscarUiState())
    val uiState: StateFlow<BuscarUiState> = _uiState.asStateFlow()

    /**
     * Actualiza el texto de búsqueda en el estado y limpia cualquier error previo.
     *
     * @param nuevaConsulta Cadena escrita por el usuario en el campo de búsqueda.
     */
    fun onConsultaChange(nuevaConsulta: String) {
        _uiState.update { it.copy(consulta = nuevaConsulta, error = null) }
    }

    /**
     * Lanza una búsqueda asíncrona en Google Books API utilizando la [BuscarUiState.consulta] actual.
     *
     * Si la consulta corresponde a un ISBN-10 o ISBN-13 válido (comprobado mediante [IsbnUtils]),
     * consulta directamente por ISBN; en caso contrario, realiza una búsqueda textual libre.
     */
    fun buscarLibros() {
        val consulta = _uiState.value.consulta.trim()

        if (consulta.isBlank()) return

        val isbnNormalizado = IsbnUtils.normalizarIsbnLibro(consulta)

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }

            try {
                val libros = if (isbnNormalizado != null)  {
                    val libroPorIsbn = gestor.buscarPorIsbnEnApi(isbnNormalizado)
                    if (libroPorIsbn != null) listOf (libroPorIsbn) else emptyList()
                } else {
                    gestor.buscarLibrosEnApi(consulta)
                }

                _uiState.update { it.copy(
                    resultados = libros,
                    cargando = false
                ) }

            } catch (e: Exception) {
                _uiState.update { it.copy(
                    cargando = false,
                    error = "No se pudo completar la búsqueda. Revisa tu conexión."
                ) }
            }
        }
    }

    fun agregarLibro(libro: Libro) {
        viewModelScope.launch {
            gestor.insertarLibro(libro)
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }
}