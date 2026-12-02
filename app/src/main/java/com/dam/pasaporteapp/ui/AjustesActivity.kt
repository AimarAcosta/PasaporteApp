package com.dam.pasaporteapp.ui

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dam.pasaporteapp.PasaporteApplication
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityAjustesBinding
import com.dam.pasaporteapp.preferences.PreferenciasPasaporte
import com.dam.pasaporteapp.repository.CountryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class AjustesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAjustesBinding
    private var dialogoActivo: Dialog? = null

    private val preferencias by lazy { PreferenciasPasaporte(applicationContext) }
    private val countryRepository by lazy { CountryRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAjustesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI()
        initListeners()
        observarContadores()
        cargarPreferenciasIniciales()
    }

    override fun onDestroy() {
        dialogoActivo?.dismiss()
        dialogoActivo = null
        super.onDestroy()
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion, R.id.btnAjustes)

        binding.btnBorrarRecord.setOnClickListener {
            confirmarBorrado(
                mensaje = R.string.ajustes_confirmar_borrar_record,
                mensajeExito = R.string.ajustes_record_borrado
            ) {
                preferencias.borrarRecordQuiz()
            }
        }

        binding.btnVaciarPasaporte.setOnClickListener {
            confirmarBorrado(
                mensaje = R.string.ajustes_confirmar_vaciar_pasaporte,
                mensajeExito = R.string.ajustes_pasaporte_vaciado
            ) {
                countryRepository.vaciarPasaporte()
            }
        }
    }

    private fun cargarPreferenciasIniciales() {
        lifecycleScope.launch {
            // Leemos primero con first() antes de activar los listeners
            val modoOscuro = preferencias.modoOscuro.first()
            val columnas = preferencias.columnas.first()

            binding.switchModoOscuro.isChecked = modoOscuro
            mostrarColumnas(columnas)
            activarListenersPreferencias()
        }
    }

    private fun activarListenersPreferencias() {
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

    private fun observarContadores() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    preferencias.recordQuiz.collect { record ->
                        binding.tvRecordAjustes.text =
                            getString(R.string.quiz_record, record, TOTAL_PREGUNTAS_QUIZ)
                    }
                }

                launch {
                    countryRepository.observarCodigosVisitados().collect { codigos ->
                        binding.tvVisitadosAjustes.text =
                            getString(R.string.ajustes_visitados, codigos.size)
                    }
                }
            }
        }
    }

    private fun confirmarBorrado(
        mensaje: Int,
        mensajeExito: Int,
        accion: suspend () -> Unit
    ) {
        dialogoActivo?.dismiss()

        // Diálogo de confirmación para el borrado
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_confirm)

        dialogo.findViewById<TextView>(R.id.tvMensajeConfirmacion).setText(mensaje)
        dialogo.findViewById<Button>(R.id.btnCancelarConfirmacion).setOnClickListener {
            dialogo.dismiss()
        }

        val botonAceptar = dialogo.findViewById<Button>(R.id.btnAceptarConfirmacion)
        botonAceptar.setOnClickListener {
            botonAceptar.isEnabled = false

            lifecycleScope.launch {
                try {
                    accion()
                    dialogo.dismiss()
                    Toast.makeText(this@AjustesActivity, mensajeExito, Toast.LENGTH_SHORT).show()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    botonAceptar.isEnabled = true
                    Toast.makeText(
                        this@AjustesActivity,
                        R.string.ajustes_error_borrar,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialogo.show()
        dialogo.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialogoActivo = dialogo
    }

    companion object {
        private const val TOTAL_PREGUNTAS_QUIZ = 10
    }
}