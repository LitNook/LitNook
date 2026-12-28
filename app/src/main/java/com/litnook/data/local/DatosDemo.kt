package com.litnook.data.local

import com.litnook.data.LitNookGestor
import com.litnook.domain.Estanteria
import com.litnook.domain.Libro
import com.litnook.domain.Mascota
import com.litnook.domain.Reto
import com.litnook.domain.SesionLectura
import kotlinx.coroutines.flow.first
import java.util.Calendar

object DatosDemo {

    /**
     * Precarga la base de datos con contenido de demostración únicamente
     * si no existen libros todavía, para no duplicar registros al reiniciar la app.
     */
    suspend fun cargarSiVacia(gestor: LitNookGestor) {
        val librosExistentes = gestor.obtenerTodosLosLibros().first()
        if (librosExistentes.isNotEmpty()) return

        val ahora = System.currentTimeMillis()
        val unDiaMs = 24L * 60 * 60 * 1000

        // 1. Estanterías
        val idFav = gestor.insertarEstanteria(
            Estanteria(nombre = "Favoritos", colorIcono = "#E0A458")
        ).toInt()
        val idFantasia = gestor.insertarEstanteria(
            Estanteria(nombre = "Fantasía", colorIcono = "#7A6F9B")
        ).toInt()
        val idClasicos = gestor.insertarEstanteria(
            Estanteria(nombre = "Clásicos", colorIcono = "#6B8F71")
        ).toInt()

        // 2. Libros (leyendo, leídos y por leer)
        val idJuegoTronos = gestor.insertarLibro(
            Libro(
                isbn = "9788496208964",
                titulo = "Juego de tronos",
                autor = "George R. R. Martin",
                paginasTotales = 800,
                paginasLeidas = 320,
                estadoLectura = Libro.ESTADO_LEYENDO,
                valoracion = 4.5f,
                fechaAgregado = ahora - (10 * unDiaMs)
            )
        ).toInt()

        val idNombreViento = gestor.insertarLibro(
            Libro(
                isbn = "9788401352836",
                titulo = "El nombre del viento",
                autor = "Patrick Rothfuss",
                paginasTotales = 880,
                paginasLeidas = 880,
                estadoLectura = Libro.ESTADO_LEIDO,
                valoracion = 5f,
                fechaAgregado = ahora - (20 * unDiaMs)
            )
        ).toInt()

        val idQuijote = gestor.insertarLibro(
            Libro(
                isbn = "9788420412146",
                titulo = "Don Quijote de la Mancha",
                autor = "Miguel de Cervantes",
                paginasTotales = 1032,
                paginasLeidas = 150,
                estadoLectura = Libro.ESTADO_LEYENDO,
                valoracion = 4f,
                fechaAgregado = ahora - (5 * unDiaMs)
            )
        ).toInt()

        val id1984 = gestor.insertarLibro(
            Libro(
                isbn = "9788499890944",
                titulo = "1984",
                autor = "George Orwell",
                paginasTotales = 326,
                paginasLeidas = 326,
                estadoLectura = Libro.ESTADO_LEIDO,
                valoracion = 5f,
                fechaAgregado = ahora - (3 * unDiaMs)
            )
        ).toInt()

        val idDune = gestor.insertarLibro(
            Libro(
                isbn = "9788466353779",
                titulo = "Dune",
                autor = "Frank Herbert",
                paginasTotales = 784,
                paginasLeidas = 0,
                estadoLectura = Libro.ESTADO_POR_LEER,
                valoracion = 0f,
                fechaAgregado = ahora - (1 * unDiaMs)
            )
        ).toInt()

        // 3. Vínculos libro <-> estantería
        gestor.vincularLibroEstanteria(idJuegoTronos, idFantasia)
        gestor.vincularLibroEstanteria(idNombreViento, idFav)
        gestor.vincularLibroEstanteria(idNombreViento, idFantasia)
        gestor.vincularLibroEstanteria(idQuijote, idClasicos)
        gestor.vincularLibroEstanteria(id1984, idFav)
        gestor.vincularLibroEstanteria(id1984, idClasicos)
        gestor.vincularLibroEstanteria(idDune, idFantasia)

        // 4. Sesiones de lectura repartidas por la semana actual (Lunes..Domingo)
        val cal = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val lunesMs = cal.timeInMillis

        val sesionesSemana = listOf(
            Triple(0, idJuegoTronos, 25 to 20),
            Triple(1, idJuegoTronos, 50 to 42),
            Triple(2, idQuijote, 30 to 22),
            Triple(3, idJuegoTronos, 60 to 55),
            Triple(4, id1984, 40 to 36),
            Triple(5, idJuegoTronos, 80 to 70),
            Triple(6, idNombreViento, 45 to 38)
        )

        sesionesSemana.forEach { (diasAtras, idLibro, minYPags) ->
            gestor.insertarSesionLectura(
                SesionLectura(
                    idLibro = idLibro,
                    fecha = ahora - (diasAtras * unDiaMs),
                    minutosLeidos = minYPags.first,
                    paginasAvanzadas = minYPags.second
                )
            )
        }

        // Sesión extra hoy para que la pestaña Estudio muestre datos en "Sesiones de hoy"
        gestor.insertarSesionLectura(
            SesionLectura(
                idLibro = idJuegoTronos,
                fecha = ahora,
                minutosLeidos = 25,
                paginasAvanzadas = 20
            )
        )

        // 5. Retos de lectura (el progreso se recalcula solo en HabitosViewModel)
        gestor.insertarReto(
            Reto(
                titulo = "Leer 250 páginas esta semana",
                periodo = Reto.PERIODO_SEMANAL,
                tipoMeta = Reto.TIPO_PAGINAS,
                objetivoCantidad = 250,
                progresoActual = 0,
                fechaInicio = lunesMs,
                fechaFin = lunesMs + (7 * unDiaMs),
                completado = false
            )
        )
        gestor.insertarReto(
            Reto(
                titulo = "Terminar 3 libros este mes",
                periodo = Reto.PERIODO_MENSUAL,
                tipoMeta = Reto.TIPO_LIBROS,
                objetivoCantidad = 3,
                progresoActual = 0,
                fechaInicio = ahora - (25 * unDiaMs),
                fechaFin = ahora + (5 * unDiaMs),
                completado = false
            )
        )
        gestor.insertarReto(
            Reto(
                titulo = "Enfocar 300 minutos",
                periodo = Reto.PERIODO_ANUAL,
                tipoMeta = Reto.TIPO_MINUTOS,
                objetivoCantidad = 300,
                progresoActual = 0,
                fechaInicio = ahora - (30 * unDiaMs),
                fechaFin = ahora + (335 * unDiaMs),
                completado = false
            )
        )

        // 6. Mascota Nook
        gestor.guardarOActualizarMascota(
            Mascota(
                idMascota = 1,
                nivel = 3,
                experiencia = 245,
                estadoAnimo = Mascota.ESTADO_FELIZ,
                rachaDias = 5,
                ultimaInteraccion = ahora
            )
        )
    }
}