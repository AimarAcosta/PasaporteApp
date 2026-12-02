package com.dam.pasaporteapp.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityDetallePaisBinding
import com.dam.pasaporteapp.model.CountryDetailResponse
import com.dam.pasaporteapp.network.FlagLoader
import com.dam.pasaporteapp.repository.CountryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class DetallePaisActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetallePaisBinding
    private lateinit var viewModel: DetallePaisViewModel

    private val countryRepository by lazy { CountryRepository(applicationContext) }
    private val formatoNumero = DecimalFormat(
        "#,##0.##",
        DecimalFormatSymbols(Locale.forLanguageTag("es-ES"))
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val codigo = intent.getStringExtra(EXTRA_CODE)
        if (codigo.isNullOrBlank()) {
            finish()
            return
        }

        binding = ActivityDetallePaisBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[DetallePaisViewModel::class.java]

        initUI()
        initListeners()
        cargarDetalle(codigo)
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion)
    }

    private fun cargarDetalle(codigo: String) {
        val paisEnMemoria = viewModel.paisCargado?.takeIf { viewModel.codigoCargado == codigo }
        if (paisEnMemoria != null) {
            binding.progressDetalle.isVisible = false
            inicializarFicha(codigo, paisEnMemoria)
            return
        }

        binding.progressDetalle.isVisible = true
        binding.contenidoDetalle.isVisible = false

        lifecycleScope.launch {
            try {
                val pais = countryRepository.getCountryByCode(codigo)
                viewModel.codigoCargado = codigo
                viewModel.paisCargado = pais

                // Comprobación inicial del estado de visita
                mostrarEstadoVisitado(countryRepository.estaVisitado(codigo))
                inicializarFicha(codigo, pais)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("PasaporteApp", "Error al cargar el país $codigo", error)
                Toast.makeText(
                    this@DetallePaisActivity,
                    R.string.error_cargar_detalle,
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressDetalle.isVisible = false
            }
        }
    }

    private fun inicializarFicha(codigo: String, pais: CountryDetailResponse) {
        mostrarDetalle(pais)
        configurarBotonVisitado(codigo, pais)
        observarEstadoVisitado(codigo)
        binding.contenidoDetalle.isVisible = true
        binding.fabVisitado.isVisible = true
    }

    private fun configurarBotonVisitado(codigo: String, pais: CountryDetailResponse) {
        binding.fabVisitado.setOnClickListener {
            binding.fabVisitado.isEnabled = false

            lifecycleScope.launch {
                try {
                    val visitado = countryRepository.cambiarEstadoVisita(codigo, pais)
                    val mensaje = if (visitado) R.string.pais_guardado else R.string.pais_eliminado
                    Toast.makeText(this@DetallePaisActivity, mensaje, Toast.LENGTH_SHORT).show()
                } catch (error: CancellationException) {
                    throw error
                } catch (error: Exception) {
                    Log.e("PasaporteApp", "Error al actualizar la visita de $codigo", error)
                    Toast.makeText(
                        this@DetallePaisActivity,
                        R.string.error_cambiar_visita,
                        Toast.LENGTH_SHORT
                    ).show()
                } finally {
                    binding.fabVisitado.isEnabled = true
                }
            }
        }
    }

    private fun observarEstadoVisitado(codigo: String) {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Observador Flow para notar cualquier cambio en tiempo real
                countryRepository.observarCodigosVisitados().collect { codigos ->
                    mostrarEstadoVisitado(codigo in codigos)
                }
            }
        }
    }

    private fun mostrarEstadoVisitado(visitado: Boolean) {
        val icono = if (visitado) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_border
        val colorIcono = if (visitado) R.color.visita_icono_guardado else R.color.visita_icono_no_guardado
        val colorFondo = if (visitado) R.color.visita_fondo_guardado else R.color.visita_fondo_no_guardado
        val descripcion = if (visitado) R.string.desmarcar_visitado else R.string.marcar_visitado

        binding.fabVisitado.apply {
            setImageResource(icono)
            imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this@DetallePaisActivity, colorIcono))
            backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this@DetallePaisActivity, colorFondo))
            contentDescription = getString(descripcion)
        }
    }

    private fun mostrarDetalle(pais: CountryDetailResponse) {
        binding.tvNombreDetalle.text = pais.name
        binding.tvNombreNativo.text = pais.nativeName.orEmpty()
        binding.tvNombreNativo.isVisible = !pais.nativeName.isNullOrBlank()

        FlagLoader.cargarBandera(binding.ivBanderaDetalle, pais.flags?.png)

        val capital = pais.capital?.takeIf { it.isNotBlank() } ?: getString(R.string.no_capital)
        val poblacion = pais.population?.let {
            getString(R.string.detalle_habitantes, formatoNumero.format(it))
        }
        val superficie = pais.area?.let {
            getString(R.string.detalle_km2, formatoNumero.format(it))
        }
        val idiomas = pais.languages.orEmpty()
            .mapNotNull { it.name?.takeIf { nombre -> nombre.isNotBlank() } }
            .joinToString(", ")
        val monedas = pais.currencies.orEmpty().mapNotNull { moneda ->
            val nombre = moneda.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            if (moneda.symbol.isNullOrBlank()) {
                nombre
            } else {
                getString(R.string.detalle_moneda_con_simbolo, nombre, moneda.symbol)
            }
        }.joinToString(", ")

        binding.tvValorCapital.text = capital
        binding.tvValorRegion.text = textoOAlternativa(pais.region)
        binding.tvValorSubregion.text = textoOAlternativa(pais.subregion)
        binding.tvValorPoblacion.text = textoOAlternativa(poblacion)
        binding.tvValorSuperficie.text = textoOAlternativa(superficie)
        binding.tvValorIdiomas.text = textoOAlternativa(idiomas)
        binding.tvValorMonedas.text = textoOAlternativa(monedas)

        binding.btnPlanificarViaje.setOnClickListener {
            val intent = Intent(this, PlanificadorActivity::class.java)
                .putExtra(PlanificadorActivity.EXTRA_NOMBRE, pais.name)
                .putExtra(PlanificadorActivity.EXTRA_REGION, pais.region.orEmpty())
            startActivity(intent)
        }
    }

    private fun textoOAlternativa(texto: String?): String =
        texto?.takeIf { it.isNotBlank() } ?: getString(R.string.detalle_sin_datos)

    companion object {
        const val EXTRA_CODE = "EXTRA_CODE"
    }
}