package com.dam.pasaporteapp.ui

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.dam.pasaporteapp.PasaporteApplication
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityAjustesBinding
import com.dam.pasaporteapp.settings.PreferenciasPasaporte
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class AjustesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAjustesBinding
    private val preferencias by lazy { PreferenciasPasaporte(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAjustesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
            insets
        }

        lifecycleScope.launch {
            val modoOscuro = preferencias.modoOscuro.first()
            val columnas = preferencias.columnas.first()

            binding.switchModoOscuro.isChecked = modoOscuro
            mostrarColumnas(columnas)
            configurarListeners()
        }
    }

    private fun configurarListeners() {
        binding.switchModoOscuro.isEnabled = true
        binding.sliderColumnas.isEnabled = true

        binding.switchModoOscuro.setOnCheckedChangeListener { _, activado ->
            if (!binding.switchModoOscuro.isEnabled) return@setOnCheckedChangeListener
            binding.switchModoOscuro.isEnabled = false

            lifecycleScope.launch {
                try {
                    preferencias.guardarModoOscuro(activado)
                    PasaporteApplication.aplicarModoOscuro(activado)
                } catch (error: IOException) {
                    binding.switchModoOscuro.isChecked = !activado
                    mostrarError()
                } finally {
                    binding.switchModoOscuro.isEnabled = true
                }
            }
        }

        binding.sliderColumnas.addOnChangeListener { _, valor, desdeUsuario ->
            if (desdeUsuario) {
                val cantidad = valor.toInt()
                binding.tvColumnas.text = getString(R.string.ajustes_columnas_valor, cantidad)

                lifecycleScope.launch {
                    try {
                        preferencias.guardarColumnas(cantidad)
                    } catch (error: IOException) {
                        mostrarColumnas(preferencias.columnas.first())
                        mostrarError()
                    }
                }
            }
        }
    }

    private fun mostrarColumnas(cantidad: Int) {
        binding.sliderColumnas.value = cantidad.toFloat()
        binding.tvColumnas.text = getString(R.string.ajustes_columnas_valor, cantidad)
    }

    private fun mostrarError() {
        Toast.makeText(this, R.string.ajustes_error_guardar, Toast.LENGTH_SHORT).show()
    }
}