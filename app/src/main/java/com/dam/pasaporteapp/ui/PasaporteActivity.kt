package com.dam.pasaporteapp.ui

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.adapter.PasaporteAdapter
import com.dam.pasaporteapp.database.PaisVisitado
import com.dam.pasaporteapp.databinding.ActivityPasaporteBinding
import com.dam.pasaporteapp.repository.CountryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class PasaporteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPasaporteBinding
    private lateinit var pasaporteAdapter: PasaporteAdapter
    private var dialogoActivo: Dialog? = null

    private val countryRepository by lazy { CountryRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPasaporteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI()
        initListeners()
        observarPasaporte()
    }

    override fun onDestroy() {
        // Cerramos los diálogos de forma segura al destruir para evitar memory leaks
        dialogoActivo?.dismiss()
        dialogoActivo = null
        super.onDestroy()
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)

        pasaporteAdapter = PasaporteAdapter(
            onPaisClick = { pais ->
                val intent = Intent(this, DetallePaisActivity::class.java)
                    .putExtra(DetallePaisActivity.EXTRA_CODE, pais.code)
                startActivity(intent)
            },
            onEditarNota = ::editarNota,
            onQuitarPais = ::quitarPais
        )

        binding.rvVisitados.layoutManager = LinearLayoutManager(this)
        binding.rvVisitados.adapter = pasaporteAdapter
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion, R.id.btnPasaporte)
    }

    private fun observarPasaporte() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                countryRepository.observarVisitados().collect { visitados ->
                    pasaporteAdapter.submitList(visitados)

                    val cantidad = visitados.size
                    binding.tvResumenPasaporte.text = resources.getQuantityString(
                        R.plurals.pasaporte_resumen,
                        cantidad,
                        cantidad
                    )
                    binding.tvPasaporteVacio.isVisible = visitados.isEmpty()
                    binding.rvVisitados.isVisible = visitados.isNotEmpty()
                }
            }
        }
    }

    private fun editarNota(pais: PaisVisitado) {
        dialogoActivo?.dismiss()

        // Creamos un Dialog personalizado para la nota
        val dialogo = Dialog(this)
        dialogo.setContentView(R.layout.dialog_note)

        val campoNota = dialogo.findViewById<EditText>(R.id.etNotaPasaporte)
        val botonGuardar = dialogo.findViewById<Button>(R.id.btnGuardarNota)
        val botonCancelar = dialogo.findViewById<Button>(R.id.btnCancelarNota)

        campoNota.setText(pais.note)
        campoNota.setSelection(campoNota.length())

        botonCancelar.setOnClickListener { dialogo.dismiss() }

        botonGuardar.setOnClickListener {
            val nota = campoNota.text.toString()
            botonGuardar.isEnabled = false

            lifecycleScope.launch {
                try {
                    countryRepository.guardarNota(pais, nota)
                    dialogo.dismiss()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    botonGuardar.isEnabled = true
                    Toast.makeText(
                        this@PasaporteActivity,
                        R.string.error_cambiar_visita,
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

    private fun quitarPais(pais: PaisVisitado) {
        lifecycleScope.launch {
            try {
                countryRepository.eliminarVisitado(pais)
                Toast.makeText(
                    this@PasaporteActivity,
                    R.string.pais_eliminado,
                    Toast.LENGTH_SHORT
                ).show()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Toast.makeText(
                    this@PasaporteActivity,
                    R.string.error_cambiar_visita,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}