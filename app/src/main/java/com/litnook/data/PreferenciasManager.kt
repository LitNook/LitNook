package com.litnook.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.litnook.domain.Libro
import kotlinx.coroutines.flow.first


private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "litnook_prefs")

/**
 * Gestiona las preferencias y cachés locales de la aplicación usando Preferences DataStore
 */
class PreferenciasManager(private val context: Context) {
    private val gson = Gson()

    companion object {
        val SUGERENCIAS_JSON = stringPreferencesKey("sugerencias_json")
        val SUGERENCIAS_FECHA = longPreferencesKey("sugerencias_fecha")

        // TODO: val NOMBRE_USUARIO = stringPreferencesKey("nombre_usuario")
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