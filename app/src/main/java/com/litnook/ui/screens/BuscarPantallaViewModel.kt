package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager
import com.litnook.domain.Libro
import com.litnook.util.FechasUtil
import com.litnook.util.IsbnUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    private val gestor: LitNookGestor,
    private val preferenciasManager: PreferenciasManager
): ViewModel() {

    private val _uiState = MutableStateFlow(BuscarUiState())
    val uiState: StateFlow<BuscarUiState> = _uiState.asStateFlow()

    init {
        cargarSugerencias()
    }

    fun cargarSugerencias() {
        viewModelScope.launch {
            val ahora = System.currentTimeMillis()
            val (cacheLibros, fechaGuardada) = preferenciasManager.obtenerSugerenciasCache()

            // Comprueba que la caché diaria sea válida
            if (cacheLibros.isNotEmpty() &&
                FechasUtil.esMismoDia(ahora,  fechaGuardada)) {

                _uiState.update { it.copy(sugerencias = cacheLibros) }
                return@launch
            }

            // Petición personalizada según la biblioteca del usuario
            val biblioteca = try {
                gestor.obtenerTodosLosLibros().first()
            } catch (e: Exception) {
                emptyList()
            }

            val candidatos = biblioteca.filter { libro ->
                val esEstadoValido = libro.estadoLectura == Libro.ESTADO_LEYENDO ||
                        (libro.estadoLectura == Libro.ESTADO_LEIDO && libro.valoracion >= 4f)

                esEstadoValido && libro.autor.isNotBlank() && libro.autor  != "Autor desconocido"
            }

            if (candidatos.isNotEmpty()) {
                val autorElegido = candidatos.random().autor.trim()
                val idsEnBiblioteca = biblioteca.mapNotNull { it.googleBookId }.toSet()
                val isbnsEnBiblioteca = biblioteca.map { it.isbn }.filter { it.isNotBlank() }.toSet()
                val titulosEnBiblioteca = biblioteca.map {it.titulo.trim().lowercase()}.toSet()

                try {
                    val resultadosApi = gestor.buscarLibrosEnApi("inauthor:$autorElegido")
                    val sugerenciasFiltradas = resultadosApi
                        .filter { libro ->
                            val yaPorId = libro.googleBookId != null && libro.googleBookId in idsEnBiblioteca
                            val yaPorIsbn = libro.isbn.isNotBlank() && libro.isbn in isbnsEnBiblioteca
                            val yaPorTitulo = libro.titulo.trim().lowercase() in titulosEnBiblioteca

                            !yaPorId && !yaPorIsbn && !yaPorTitulo
                        }
                        .take(5)

                    if (sugerenciasFiltradas.isNotEmpty()) {
                        preferenciasManager.guardarSugerencias(sugerenciasFiltradas, ahora)
                        _uiState.update { it.copy(sugerencias = sugerenciasFiltradas) }
                        return@launch
                    }

                } catch (e: Exception) {
                    // Si fallára la API o no hay conexión
                }
            }

            // fallback
            _uiState.update { it.copy(sugerencias = SUGERENCIAS_FALLBACK) }
        }
    }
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

    companion object {
        private val SUGERENCIAS_FALLBACK = listOf(
            Libro(
                googleBookId = "fallback_1",
                isbn = "9788497592208",
                titulo = "Cien años de soledad",
                autor = "Gabriel García Márquez",
                paginasTotales = 496,
                estadoLectura = Libro.ESTADO_POR_LEER
            ),
            Libro(
                googleBookId = "fallback_2",
                isbn = "9788401352836",
                titulo = "El nombre del viento",
                autor = "Patrick Rothfuss",
                paginasTotales = 872,
                estadoLectura = Libro.ESTADO_POR_LEER
            ),
            Libro(
                googleBookId = "fallback_3",
                isbn = "9788498387087",
                titulo = "La sombra del viento",
                autor = "Carlos Ruiz Zafón",
                paginasTotales = 576,
                estadoLectura = Libro.ESTADO_POR_LEER
            ),
            Libro(
                googleBookId = "fallback_4",
                isbn = "9788499890944",
                titulo = "1984",
                autor = "George Orwell",
                paginasTotales = 352,
                estadoLectura = Libro.ESTADO_POR_LEER
            ),
            Libro(
                googleBookId = "fallback_5",
                isbn = "9788498383621",
                titulo = "El hobbit",
                autor = "J.R.R. Tolkien",
                paginasTotales = 312,
                estadoLectura = Libro.ESTADO_POR_LEER
            )
        )
    }
}