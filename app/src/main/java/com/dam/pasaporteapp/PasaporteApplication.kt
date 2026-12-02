package com.dam.pasaporteapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.dam.pasaporteapp.preferences.PreferenciasPasaporte
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class PasaporteApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Leemos el modo oscuro antes de cargar la primera pantalla para evitar parpadeos
        val activado = runBlocking(Dispatchers.IO) {
            PreferenciasPasaporte(this@PasaporteApplication).modoOscuro.first()
        }
        aplicarModoOscuro(activado)
    }

    companion object {
        fun aplicarModoOscuro(activado: Boolean) {
            val modo = if (activado) {
                AppCompatDelegate.MODE_NIGHT_YES
            } else {
                AppCompatDelegate.MODE_NIGHT_NO
            }
            AppCompatDelegate.setDefaultNightMode(modo)
        }
    }
}