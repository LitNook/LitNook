package com.litnook.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.litnook.domain.Libro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "litnook_prefs")

/**
 * Gestiona las preferencias y cachés locales de la aplicación usando Preferences DataStore
 */
class PreferenciasManager(private val context: Context) {
    private val gson = Gson()

    companion object {
        // Caché de sugerencias
        val SUGERENCIAS_JSON = stringPreferencesKey("sugerencias_json")
        val SUGERENCIAS_FECHA = longPreferencesKey("sugerencias_fecha")

        // Perfil
        val NOMBRE_USUARIO = stringPreferencesKey("nombre_usuario")
        val CITA_USUARIO = stringPreferencesKey("cita_usuario")
        val AVATAR_PERFIL = stringPreferencesKey("avatar_perfil")   // ruta al drawable
        val META_ANUAL_LIBROS = intPreferencesKey("meta_anual_libros")

        // Apariencia
        val TEMA = stringPreferencesKey("tema")

        // Notificaciones
        val RECORDATORIO_ACTIVO = booleanPreferencesKey("recordatorio_activo")
    }


    // Flows
    val nombreUsuario: Flow<String> = context.dataStore.data.map { it[NOMBRE_USUARIO] ?: "Lector"}
    val citaUsuario: Flow<String> = context.dataStore.data.map { it[CITA_USUARIO] ?: "" }
    val avatarPerfil: Flow<String> = context.dataStore.data.map { it[AVATAR_PERFIL] ?: "nook_base" }
    val metaAnualLibros: Flow<Int> = context.dataStore.data.map { it[META_ANUAL_LIBROS] ?: 24 }
    val tema: Flow<String> = context.dataStore.data.map { it[TEMA] ?: "MINIMAL" }
    val recordatorioActivo: Flow<Boolean> = context.dataStore.data.map { it[RECORDATORIO_ACTIVO] ?: false}


    // Escritura
    suspend fun guardarNombreUsuario(nombre: String) {
        context.dataStore.edit { it[NOMBRE_USUARIO] = nombre.trim() }
    }

    suspend fun guardarCitaUsuario(cita: String) {
        context.dataStore.edit { it[CITA_USUARIO] = cita.trim() }
    }

    suspend fun guardarAvatarPerfil(rutaAvatar: String) {
        context.dataStore.edit { it[AVATAR_PERFIL] = rutaAvatar }
    }

    suspend fun guardarMetaAnualLibros(metaAnual: Int) {
        context.dataStore.edit { it[META_ANUAL_LIBROS] = metaAnual.coerceAtLeast(1) }
    }

    suspend fun guardarTema(tema: String) {
        context.dataStore.edit { it[TEMA] = tema }
    }

    suspend fun guardarRecordatorioActivo(activo: Boolean) {
        context.dataStore.edit { it[RECORDATORIO_ACTIVO] = activo }
    }

    /**
     * Guarda la lista de libros sugeridos en formato JSON junto con la fecha actual en ms.
     */
    suspend fun guardarSugerencias(
        sugerencias: List<Libro>,
        fechaMs: Long = System.currentTimeMillis()
    ) {
        val json = gson.toJson(sugerencias)
        context.dataStore.edit { prefs ->
            prefs[SUGERENCIAS_JSON] = json
            prefs[SUGERENCIAS_FECHA] = fechaMs
        }
    }

    /**
     * Recupera la caché de sugerencias guardada: devuelve el par `(listaDeLibros, fechaMs)`.
     * Si no hay datos o el JSON no es válido, devuelve `emptyList() to 0L`.
     */
    suspend fun obtenerSugerenciasCache(): Pair<List<Libro>, Long> {
        val prefs = context.dataStore.data.first()
        val json = prefs[SUGERENCIAS_JSON] ?: return emptyList<Libro>() to 0L
        val fecha = prefs[SUGERENCIAS_FECHA] ?: 0L
        
        return try {
            // TypeToken es una clase que permite a la JVM recordar que la lista es de Libros
            val tipoLista = object : TypeToken<List<Libro>>() {}.type
            val lista: List<Libro> = gson.fromJson(json, tipoLista) ?: emptyList()
            lista to fecha
        } catch (e: Exception) {
            emptyList<Libro>() to 0L
        }
    }

}