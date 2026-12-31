package com.litnook.util

import java.util.Calendar

/**
 * Utilidades para el cálculo y comparación de rangos de fechas y marcas de tiempo
 * (en milisegundos) utilizadas en rachas, estadísticas y retos de lectura.
 */
object FechasUtil {

    /**
     * Devuelve el rango temporal de la semana actual desde el lunes a las 00:00:00.000
     * hasta el domingo a las 23:59:59.999.
     *
     * @param referenciaMs Marca de tiempo de referencia (por defecto, el instante actual).
     * @return [Pair] con `(inicioLunesMs, finDomingoMs)`.
     */
    fun obtenerRangoSemanaActual(
        tiempoDeReferenciaMs: Long = System.currentTimeMillis()
    ): Pair<Long, Long> {
        val inicio = Calendar.getInstance().apply {
            timeInMillis = tiempoDeReferenciaMs
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val fin = (inicio.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 6)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return inicio.timeInMillis to fin.timeInMillis
    }

    /** Convierte `Calendar.DAY_OF_WEEK` a índice 0..6 (lunes=0, ..., domingo=6). */
    fun convertirDiaSemanaAIndice(dayOfWeek: Int): Int = when (dayOfWeek) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        else -> 6
    }

    /**
     * Comprueba si dos marcas de tiempo corresponden al mismo día calendario.
     *
     * @param fechaAMs Primera marca de tiempo en milisegundos.
     * @param fechaBMs Segunda marca de tiempo en milisegundos.
     * @return `true` si ambas fechas pertenecen al mismo año y día del año.
     */
    fun esMismoDia(fechaAMs: Long, fechaBMs: Long): Boolean {
        if (fechaAMs <= 0L || fechaBMs <= 0L) return false
        val calA = Calendar.getInstance().apply { timeInMillis = fechaAMs }
        val calB = Calendar.getInstance().apply { timeInMillis = fechaBMs }
        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR) &&
                calA.get(Calendar.DAY_OF_YEAR) == calB.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Comprueba si [fechaAnteriorMs] corresponde exactamente al día anterior a [referenciaMs].
     *
     * @param referenciaMs Marca de tiempo de referencia (por ejemplo, hoy).
     * @param fechaAnteriorMs Marca de tiempo a comprobar (por ejemplo, última interacción).
     * @return `true` si [fechaAnteriorMs] fue ayer respecto a [referenciaMs].
     */
    fun esAyer(referenciaMs: Long, fechaAnteriorMs: Long): Boolean {
        if (referenciaMs <= 0L || fechaAnteriorMs <= 0L) return false
        val calAyer = Calendar.getInstance().apply {
            timeInMillis = referenciaMs
            add(Calendar.DAY_OF_YEAR, -1)
        }
        return esMismoDia(calAyer.timeInMillis, fechaAnteriorMs)
    }

    /**
     * Comprueba si dos marcas de tiempo ocurren en el mismo año.
     *
     * @param fechaAMs - Primera marca de tiempo en milisegundos.
     * @param fechaBMs - Segunda marca de tiempo en milisegundos.
     * @return `true` si ambas fechas pertenecen al mismo año.
     */
    fun esMismoAnio(fechaAMs: Long, fechaBMs: Long): Boolean {
        if (fechaAMs <= 0 || fechaBMs <= 0) return false

        val calA = Calendar.getInstance().apply { timeInMillis = fechaAMs }
        val calB = Calendar.getInstance().apply { timeInMillis = fechaBMs }

        return calA.get(Calendar.YEAR) == calB.get(Calendar.YEAR)
    }
}