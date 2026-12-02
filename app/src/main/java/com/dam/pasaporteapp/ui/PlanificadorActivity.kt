package com.dam.pasaporteapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityPlanificadorBinding
import com.dam.pasaporteapp.model.EstiloViaje
import com.dam.pasaporteapp.model.PresupuestoViaje
import java.util.Locale

class PlanificadorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPlanificadorBinding
    private lateinit var nombrePais: String
    private lateinit var regionPais: String
    private val idiomaFormato = Locale.forLanguageTag("es-ES")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val nombre = intent.getStringExtra(EXTRA_NOMBRE)
        if (nombre.isNullOrBlank()) {
            finish()
            return
        }

        nombrePais = nombre
        regionPais = intent.getStringExtra(EXTRA_REGION).orEmpty()

        binding = ActivityPlanificadorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initUI()
        initListeners()
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)

        binding.tvTituloViaje.text = getString(R.string.planificador_titulo, nombrePais)
        binding.tvRegionViaje.text = getString(
            R.string.planificador_region,
            regionPais.ifBlank { getString(R.string.detalle_sin_datos) },
            String.format(idiomaFormato, "%.1f", PresupuestoViaje.multiplicador(regionPais))
        )

        // Rangos de SeekBar que no empiezan en cero (sumamos 1)
        binding.tvValorDias.text = (binding.seekDias.progress + 1).toString()
        binding.tvValorViajeros.text = (binding.seekViajeros.progress + 1).toString()
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion)

        configurarBarra(binding.seekDias, binding.tvValorDias)
        configurarBarra(binding.seekViajeros, binding.tvValorViajeros)

        binding.btnCalcular.setOnClickListener { calcularPresupuesto() }
    }

    private fun configurarBarra(barra: SeekBar, textoValor: TextView) {
        barra.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar, progreso: Int, desdeUsuario: Boolean) {
                // Rangos distintos de cero
                textoValor.text = (progreso + 1).toString()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar) = Unit
        })
    }

    private fun calcularPresupuesto() {
        val estilo = when (binding.rgEstilo.checkedRadioButtonId) {
            R.id.rbMochilero -> EstiloViaje.MOCHILERO
            R.id.rbLujo -> EstiloViaje.LUJO
            else -> EstiloViaje.ESTANDAR
        }

        val presupuesto = PresupuestoViaje(
            region = regionPais,
            dias = binding.seekDias.progress + 1,
            viajeros = binding.seekViajeros.progress + 1,
            estilo = estilo,
            conSeguro = binding.switchSeguro.isChecked
        )

        val intent = Intent(this, ResultadoViajeActivity::class.java)
            .putExtra(EXTRA_NOMBRE, nombrePais)
            .putExtra(EXTRA_REGION, presupuesto.region)
            .putExtra(ResultadoViajeActivity.EXTRA_TOTAL, presupuesto.total)
            .putExtra(ResultadoViajeActivity.EXTRA_DIAS, presupuesto.dias)
            .putExtra(ResultadoViajeActivity.EXTRA_VIAJEROS, presupuesto.viajeros)
            .putExtra(ResultadoViajeActivity.EXTRA_ESTILO, presupuesto.estilo.name)
            .putExtra(ResultadoViajeActivity.EXTRA_SEGURO, presupuesto.conSeguro)

        startActivity(intent)
    }

    companion object {
        const val EXTRA_NOMBRE = "EXTRA_NOMBRE"
        const val EXTRA_REGION = "EXTRA_REGION"
    }
}