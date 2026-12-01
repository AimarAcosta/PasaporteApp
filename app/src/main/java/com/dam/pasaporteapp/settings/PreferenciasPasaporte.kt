package com.dam.pasaporteapp.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStorePasaporte by preferencesDataStore(name = "pasaporte")

class PreferenciasPasaporte(contexto: Context) {

    private val dataStore = contexto.applicationContext.dataStorePasaporte

    private val datos = dataStore.data.catch { error ->
        if (error is IOException) {
            emit(emptyPreferences())
        } else {
            throw error
        }
    }

    val modoOscuro = datos.map { it[MODO_OSCURO] ?: false }

    val columnas = datos.map { preferencias ->
        (preferencias[COLUMNAS] ?: 2).coerceIn(1, 2)
    }

    suspend fun guardarModoOscuro(activado: Boolean) {
        dataStore.edit { it[MODO_OSCURO] = activado }
    }

    suspend fun guardarColumnas(cantidad: Int) {
        dataStore.edit { it[COLUMNAS] = cantidad.coerceIn(1, 2) }
    }

    suspend fun registrarPuntuacion(aciertos: Int): Pair<Int, Boolean> {
        var nuevoRecord = false

        val preferencias = dataStore.edit { datos ->
            val recordAnterior = datos[RECORD_QUIZ] ?: 0

            if (aciertos > recordAnterior) {
                datos[RECORD_QUIZ] = aciertos
                nuevoRecord = true
            }
        }

        return (preferencias[RECORD_QUIZ] ?: 0) to nuevoRecord
    }

    companion object {
        private val RECORD_QUIZ = intPreferencesKey("best_quiz_score")
        private val MODO_OSCURO = booleanPreferencesKey("dark_mode")
        private val COLUMNAS = intPreferencesKey("columns")
    }
}