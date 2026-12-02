package com.dam.pasaporteapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityResultadoViajeBinding
import com.dam.pasaporteapp.model.EstiloViaje
import com.dam.pasaporteapp.model.PresupuestoViaje
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class ResultadoViajeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultadoViajeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nombre = intent.getStringExtra(PlanificadorActivity.EXTRA_NOMBRE)
        val total = intent.getDoubleExtra(EXTRA_TOTAL, Double.NaN)
        if (nombre.isNullOrBlank() || !total.isFinite()) {
            finish()
            return
        }

        binding = ActivityResultadoViajeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI(nombre, total)
        initListeners()
    }

    private fun initUI(nombre: String, total: Double) {
        aplicarInsetsSistema(binding.root)

        val (categoria, colorFondo) = when {
            total <= PresupuestoViaje.LIMITE_ECONOMICO ->
                R.string.resultado_economico to R.color.resultado_fondo_economico

            total <= PresupuestoViaje.LIMITE_MODERADO ->
                R.string.resultado_moderado to R.color.resultado_fondo_moderado

            else ->
                R.string.resultado_gran_viaje to R.color.resultado_fondo_gran_viaje
        }

        val idioma = Locale.forLanguageTag("es-ES")
        val formatoEuros = DecimalFormat("#,##0.##", DecimalFormatSymbols(idioma))

        binding.tvTituloResultado.text = getString(R.string.planificador_titulo, nombre)
        binding.tvTotalResultado.text = getString(
            R.string.planificador_total,
            formatoEuros.format(total)
        )
        binding.tvCategoriaResultado.setText(categoria)
        binding.panelResultado.setCardBackgroundColor(ContextCompat.getColor(this, colorFondo))

        pintarDesglose(idioma)
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion)

        // Llamamos a finish() para volver atrás sin perder los datos del planificador
        binding.btnRecalcular.setOnClickListener { finish() }
    }

    private fun pintarDesglose(idioma: Locale) {
        val region = intent.getStringExtra(PlanificadorActivity.EXTRA_REGION).orEmpty()
        val dias = intent.getIntExtra(EXTRA_DIAS, 1)
        val viajeros = intent.getIntExtra(EXTRA_VIAJEROS, 1)

        val estiloTexto = when (intent.getStringExtra(EXTRA_ESTILO)) {
            EstiloViaje.MOCHILERO.name -> R.string.resultado_mochilero
            EstiloViaje.LUJO.name -> R.string.resultado_lujo
            else -> R.string.resultado_estandar
        }

        val seguroTexto = if (intent.getBooleanExtra(EXTRA_SEGURO, false)) {
            R.string.resultado_seguro_si
        } else {
            R.string.resultado_seguro_no
        }

        binding.tvDesgloseDias.text = dias.toString()
        binding.tvDesgloseViajeros.text = viajeros.toString()
        binding.tvDesgloseEstilo.setText(estiloTexto)
        binding.tvDesgloseSeguro.setText(seguroTexto)
        binding.tvDesgloseRegion.text = getString(
            R.string.resultado_region_multiplicador,
            region.ifBlank { getString(R.string.detalle_sin_datos) },
            String.format(idioma, "%.1f", PresupuestoViaje.multiplicador(region))
        )
    }

    companion object {
        const val EXTRA_TOTAL = "EXTRA_TOTAL"
        const val EXTRA_DIAS = "EXTRA_DIAS"
        const val EXTRA_VIAJEROS = "EXTRA_VIAJEROS"
        const val EXTRA_ESTILO = "EXTRA_ESTILO"
        const val EXTRA_SEGURO = "EXTRA_SEGURO"
    }
}