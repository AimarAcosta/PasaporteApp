package com.dam.pasaporteapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.dam.pasaporteapp.adapter.PaisAdapter
import com.dam.pasaporteapp.databinding.ActivityMainBinding
import com.dam.pasaporteapp.preferences.PreferenciasPasaporte
import com.dam.pasaporteapp.repository.CountryRepository
import com.dam.pasaporteapp.ui.DetallePaisActivity
import com.dam.pasaporteapp.ui.MainViewModel
import com.dam.pasaporteapp.ui.aplicarInsetsSistema
import com.dam.pasaporteapp.ui.configurarBarraNavegacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var paisAdapter: PaisAdapter
    private lateinit var viewModel: MainViewModel
    private var toastSinResultados: Toast? = null

    private val countryRepository by lazy { CountryRepository(applicationContext) }
    private val preferencias by lazy { PreferenciasPasaporte(applicationContext) }

    private val regionesPorChip by lazy {
        mapOf(
            R.id.chipAfrica to getString(R.string.region_africa),
            R.id.chipAmericas to getString(R.string.region_americas),
            R.id.chipAsia to getString(R.string.region_asia),
            R.id.chipEurope to getString(R.string.region_europe),
            R.id.chipOceania to getString(R.string.region_oceania)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        initUI()
        initListeners()
        observarColumnas()
        observarVisitados()
        // Restauramos los filtros desde DataStore antes de activar los listeners
        restaurarFiltrosInicio()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (paisAdapter.itemCount > 0) binding.rvPaises.smoothScrollToPosition(0)
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)

        paisAdapter = PaisAdapter { pais ->
            val intent = Intent(this, DetallePaisActivity::class.java)
                .putExtra(DetallePaisActivity.EXTRA_CODE, pais.codigo)
            startActivity(intent)
        }

        binding.rvPaises.layoutManager = GridLayoutManager(this, 2)
        binding.rvPaises.adapter = paisAdapter
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion, R.id.btnInicio)
    }

    private fun observarColumnas() {
        val gestor = binding.rvPaises.layoutManager as GridLayoutManager
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                preferencias.columnas.collect { cantidad ->
                    gestor.spanCount = cantidad
                }
            }
        }
    }

    private fun observarVisitados() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Actualizaciones reactivas con Flow
                countryRepository.observarCodigosVisitados().collect { codigos ->
                    paisAdapter.actualizarVisitados(codigos.toSet())
                }
            }
        }
    }

    private fun restaurarFiltrosInicio() {
        lifecycleScope.launch {
            val (busqueda, regionGuardada) = preferencias.filtrosInicio.first()
            val chipGuardado = regionesPorChip.entries
                .firstOrNull { it.value == regionGuardada }
                ?.key ?: R.id.chipTodas

            binding.searchPaises.setQuery(busqueda, false)
            binding.searchPaises.clearFocus()
            binding.chipGroupRegiones.check(chipGuardado)

            initFiltros()

            if (viewModel.todosLosPaises != null) {
                aplicarFiltros()
            } else {
                cargarPaises()
            }
        }
    }

    private fun initFiltros() {
        binding.searchPaises.setOnQueryTextListener(
            object : SearchView.OnQueryTextListener {
                override fun onQueryTextChange(newText: String?): Boolean {
                    aplicarFiltros()
                    guardarFiltrosInicio(newText.orEmpty())
                    return true
                }

                override fun onQueryTextSubmit(query: String?): Boolean {
                    binding.searchPaises.clearFocus()
                    return true
                }
            }
        )

        binding.chipGroupRegiones.setOnCheckedStateChangeListener { _, _ ->
            aplicarFiltros()
            guardarFiltrosInicio(binding.searchPaises.query.toString())
        }
    }

    private fun guardarFiltrosInicio(busqueda: String) {
        val region = regionesPorChip[binding.chipGroupRegiones.checkedChipId].orEmpty()
        lifecycleScope.launch {
            try {
                preferencias.guardarFiltrosInicio(busqueda, region)
            } catch (error: IOException) {
                Log.e("PasaporteApp", "Error al guardar los filtros de Inicio", error)
            }
        }
    }

    private fun aplicarFiltros() {
        val paises = viewModel.todosLosPaises ?: return
        val busqueda = binding.searchPaises.query.toString().trim()
        val regionSeleccionada = regionesPorChip[binding.chipGroupRegiones.checkedChipId]

        // Filtramos en memoria para no hacer llamadas extra a la API
        val paisesFiltrados = paises.filter { pais ->
            val coincideNombre = pais.nombre.contains(busqueda, ignoreCase = true)
            val coincideRegion = regionSeleccionada == null || pais.region == regionSeleccionada
            coincideNombre && coincideRegion
        }

        paisAdapter.actualizarPaises(paisesFiltrados)

        if (paisesFiltrados.isEmpty()) {
            toastSinResultados?.cancel()
            toastSinResultados =
                Toast.makeText(this, R.string.sin_resultados_paises, Toast.LENGTH_SHORT)
            toastSinResultados?.show()
        }
    }

    private fun cargarPaises() {
        binding.progressPaises.isVisible = true

        lifecycleScope.launch {
            try {
                viewModel.todosLosPaises = countryRepository.getAllCountries()
                aplicarFiltros()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("PasaporteApp", "Error al cargar los países", error)
                Toast.makeText(
                    this@MainActivity,
                    R.string.error_loading_countries,
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressPaises.isVisible = false
            }
        }
    }
}