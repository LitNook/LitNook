package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager
import com.litnook.domain.Libro
import com.litnook.ui.theme.PaletaAmbiente
import com.litnook.util.FechasUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


/**
 * Estado inmutable de la interfaz de la pantalla Perfil
 */
data class PerfilUiState(
    val nombreUsuario: String = "Lector",
    val citaUsuario: String = "",
    val avatarPerfil: String = "nook_base",
    val metaAnual: Int = 24,
    val librosLeidosAnio: Int = 0,
    val nivelNook: Int = 0,
    val paletaActual: PaletaAmbiente = PaletaAmbiente.MINIMAL,
    val recordatorioActivo: Boolean = false
)

/**
 * ViewModel encargado de coordinar las preferencias locales de usuario (DataStore) y los datos
 * de progreso de lectura mostrados en la pantalla Perfil
 */
class PerfilViewModel (
    private val gestor: LitNookGestor,
    private val preferenciasManager: PreferenciasManager
): ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        observarDatosLectura()
        observarPreferencias()
    }

    private fun observarPreferencias() {
        viewModelScope.launch {
            combine(
                preferenciasManager.nombreUsuario,
                preferenciasManager.citaUsuario,
                preferenciasManager.avatarPerfil,
                preferenciasManager.metaAnualLibros,
                preferenciasManager.tema
            ) { nombre, cita, avatar, meta, nombreTema ->
                val paleta = nombreTema?.let { nombre ->
                    PaletaAmbiente.entries.find { it.name.equals(nombre, ignoreCase = true) }
                } ?: PaletaAmbiente.MINIMAL

                PerfilUiState(
                    nombreUsuario = nombre,
                    citaUsuario = cita,
                    avatarPerfil = avatar,
                    metaAnual = meta,
                    paletaActual = paleta
                )
            }.collect { prefs ->
                _uiState.update {
                    it.copy(
                        nombreUsuario = prefs.nombreUsuario,
                        citaUsuario = prefs.citaUsuario,
                        avatarPerfil = prefs.avatarPerfil,
                        metaAnual = prefs.metaAnual,
                        paletaActual = prefs.paletaActual
                    )
                }
            }
        }

        // Aparte porque combine solo permite 5 flujos
        viewModelScope.launch {
            preferenciasManager.recordatorioActivo.collect { activo ->
                _uiState.update { it.copy(recordatorioActivo = activo) }
            }
        }
    }

    private fun observarDatosLectura() {
        viewModelScope.launch {
            gestor.obtenerMascota().collect { mascota ->
                _uiState.update { it.copy(nivelNook = mascota.nivel) }
            }
        }

        viewModelScope.launch {
            gestor.obtenerTodosLosLibros().collect { libros ->
                val totalLeidos = libros.count() {
                    it.estadoLectura == Libro.ESTADO_LEIDO &&
                            FechasUtil.esMismoAnio(it.fechaFinalizacion ?: 0L, System.currentTimeMillis())
                }
                _uiState.update { it.copy(librosLeidosAnio = totalLeidos) }
            }
        }
    }

    fun guardarNombre(nombre: String) {
        viewModelScope.launch { preferenciasManager.guardarNombreUsuario(nombre) }
    }

    fun guardarCita(cita: String) {
        viewModelScope.launch { preferenciasManager.guardarCitaUsuario(cita) }
    }

    fun guardarAvatar(rutaAvatar: String) {
        viewModelScope.launch { preferenciasManager.guardarAvatarPerfil(rutaAvatar) }
    }

    fun guardarMetaAnual(metaAnual: Int) {
        viewModelScope.launch { preferenciasManager.guardarMetaAnualLibros(metaAnual) }
    }

    fun cambiarPaleta(paleta: PaletaAmbiente) {
        viewModelScope.launch { preferenciasManager.guardarTema(paleta.name) }
    }

    fun cambiarRecordatorio(activo: Boolean) {
        viewModelScope.launch { preferenciasManager.guardarRecordatorioActivo(activo) }
    }
}