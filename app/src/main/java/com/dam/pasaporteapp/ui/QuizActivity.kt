package com.dam.pasaporteapp.ui

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ActivityQuizBinding
import com.dam.pasaporteapp.network.FlagLoader
import com.dam.pasaporteapp.preferences.PreferenciasPasaporte
import com.dam.pasaporteapp.repository.CountryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.IOException

class QuizActivity : AppCompatActivity() {

    private lateinit var binding: ActivityQuizBinding
    private lateinit var botones: List<Button>
    private lateinit var partida: QuizViewModel

    private val countryRepository by lazy { CountryRepository(applicationContext) }
    private val preferencias by lazy { PreferenciasPasaporte(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityQuizBinding.inflate(layoutInflater)
        setContentView(binding.root)
        partida = ViewModelProvider(this)[QuizViewModel::class.java]

        initUI()
        initListeners()

        when {
            partida.partidaTerminada -> mostrarResultado()
            partida.paisesPartida.isNotEmpty() -> mostrarPregunta()
            else -> cargarPaises()
        }
    }

    private fun initUI() {
        aplicarInsetsSistema(binding.root)
        botones = listOf(
            binding.btnOpcion1,
            binding.btnOpcion2,
            binding.btnOpcion3,
            binding.btnOpcion4
        )
    }

    private fun initListeners() {
        configurarBarraNavegacion(binding.barraNavegacion, R.id.btnQuiz)

        binding.btnSiguienteQuiz.setOnClickListener {
            if (partida.posicionElegida != null) avanzar()
        }

        binding.btnRepetirQuiz.setOnClickListener {
            iniciarPartida()
        }
    }

    private fun cargarPaises() {
        binding.progressQuiz.isVisible = true
        binding.tvErrorQuiz.isVisible = false

        lifecycleScope.launch {
            try {
                // Descargamos los países una sola vez para todo el quiz
                partida.paisesDisponibles = countryRepository.getQuizCountries()

                if (partida.paisesDisponibles.size < TOTAL_PREGUNTAS) {
                    mostrarError(R.string.quiz_pocos_paises)
                    return@launch
                }

                iniciarPartida()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Log.e("PasaporteApp", "Error al cargar el quiz", error)
                mostrarError(R.string.quiz_error_carga)
            } finally {
                binding.progressQuiz.isVisible = false
            }
        }
    }

    private fun iniciarPartida() {
        // Cogemos 10 países al azar sin repetir
        partida.paisesPartida = partida.paisesDisponibles.shuffled().take(TOTAL_PREGUNTAS)
        partida.indicePregunta = 0
        partida.aciertos = 0
        partida.partidaTerminada = false
        partida.guardadoRecord = null
        partida.avisoRecordMostrado = false

        prepararPregunta()
    }

    private fun prepararPregunta() {
        val correcto = partida.paisesPartida[partida.indicePregunta]
        val incorrectos = partida.paisesDisponibles
            .filter { it.codigo != correcto.codigo }
            .shuffled()
            .take(3)

        partida.opciones = (incorrectos + correcto).shuffled()
        partida.posicionElegida = null
        mostrarPregunta()
    }

    private fun mostrarPregunta() {
        binding.progressQuiz.isVisible = false
        binding.resultadoQuiz.isVisible = false
        binding.contenidoQuiz.isVisible = true

        binding.tvProgresoQuiz.text = getString(
            R.string.quiz_progreso,
            partida.indicePregunta + 1,
            TOTAL_PREGUNTAS
        )

        val correcto = partida.paisesPartida[partida.indicePregunta]
        FlagLoader.cargarBandera(binding.ivBanderaQuiz, correcto.urlBandera)

        botones.zip(partida.opciones).forEachIndexed { posicion, (boton, opcion) ->
            boton.text = opcion.nombre
            boton.setOnClickListener { comprobarRespuesta(posicion) }
        }

        mostrarEstadoRespuesta()
    }

    private fun comprobarRespuesta(posicion: Int) {
        if (partida.posicionElegida != null) return

        partida.posicionElegida = posicion
        val correcto = partida.paisesPartida[partida.indicePregunta]
        if (partida.opciones[posicion].codigo == correcto.codigo) {
            partida.aciertos++
        }

        mostrarEstadoRespuesta()
    }

    private fun mostrarEstadoRespuesta() {
        val elegida = partida.posicionElegida
        val correcto = partida.paisesPartida[partida.indicePregunta]

        botones.zip(partida.opciones).forEachIndexed { posicion, (boton, opcion) ->
            boton.isEnabled = elegida == null

            val colorFondo = when {
                elegida == null -> R.color.quiz_opcion_fondo
                opcion.codigo == correcto.codigo -> R.color.quiz_respuesta_correcta
                posicion == elegida -> R.color.quiz_respuesta_incorrecta
                else -> R.color.quiz_opcion_fondo
            }

            val colorTexto = if (colorFondo == R.color.quiz_opcion_fondo) {
                R.color.quiz_opcion_texto
            } else {
                R.color.quiz_respuesta_texto
            }

            boton.backgroundTintList =
                ColorStateList.valueOf(ContextCompat.getColor(this, colorFondo))
            boton.setTextColor(ContextCompat.getColor(this, colorTexto))
        }

        binding.tvRespuestaQuiz.text = when {
            elegida == null -> ""
            partida.opciones[elegida].codigo == correcto.codigo ->
                getString(R.string.quiz_acierto)

            else -> getString(R.string.quiz_fallo, correcto.nombre)
        }

        binding.tvAciertosQuiz.text = getString(R.string.quiz_aciertos, partida.aciertos)
        binding.btnSiguienteQuiz.isEnabled = elegida != null
    }

    private fun avanzar() {
        if (partida.indicePregunta == partida.paisesPartida.lastIndex) {
            partida.partidaTerminada = true
            mostrarResultado()
        } else {
            partida.indicePregunta++
            prepararPregunta()
        }
    }

    private fun mostrarResultado() {
        binding.progressQuiz.isVisible = false
        binding.contenidoQuiz.isVisible = false
        binding.tvResultadoQuiz.text = getString(
            R.string.quiz_resultado,
            partida.aciertos,
            TOTAL_PREGUNTAS
        )
        binding.tvRecordQuiz.isVisible = false
        binding.btnRepetirQuiz.isEnabled = false
        binding.resultadoQuiz.isVisible = true

        val puntuacion = partida.aciertos
        // Guardamos el high score solo si supera el récord anterior
        val guardado = partida.guardadoRecord ?: partida.viewModelScope.async {
            preferencias.registrarPuntuacion(puntuacion)
        }.also { partida.guardadoRecord = it }

        lifecycleScope.launch {
            try {
                val (record, nuevoRecord) = guardado.await()
                binding.tvRecordQuiz.text = getString(
                    R.string.quiz_record,
                    record,
                    TOTAL_PREGUNTAS
                )
                binding.tvRecordQuiz.isVisible = true

                if (nuevoRecord && !partida.avisoRecordMostrado) {
                    partida.avisoRecordMostrado = true
                    Toast.makeText(
                        this@QuizActivity,
                        R.string.quiz_nuevo_record,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (error: IOException) {
                Log.e("PasaporteApp", "Error al guardar o leer el récord del quiz", error)
                binding.tvRecordQuiz.setText(R.string.quiz_error_record)
                binding.tvRecordQuiz.isVisible = true
            } finally {
                binding.btnRepetirQuiz.isEnabled = true
            }
        }
    }

    private fun mostrarError(mensaje: Int) {
        binding.tvErrorQuiz.setText(mensaje)
        binding.tvErrorQuiz.isVisible = true
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    companion object {
        private const val TOTAL_PREGUNTAS = 10
    }
}