package com.litnook.util

import com.litnook.domain.Libro

/**
 * Utilidades de presentación y formato para entidades de tipo [Libro].
 */
object LibroUtils {
    /**
     * Convierte la constante interna de estado de lectura almacenada en Room
     * en un texto legible para mostrar en la interfaz de usuario.
     */
    fun formatearEstadoLectura(estado: String): String = when (estado) {
        Libro.ESTADO_LEYENDO -> "Leyendo"
        Libro.ESTADO_POR_LEER -> "Por leer"
        Libro.ESTADO_LEIDO -> "Leído"
        else -> estado.replace("_", " ")
            .lowercase()
            .replaceFirstChar { it.uppercase() }
    }
}