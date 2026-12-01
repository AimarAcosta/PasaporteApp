package com.dam.pasaporteapp.ui

import androidx.lifecycle.ViewModel
import com.dam.pasaporteapp.model.Pais
import kotlinx.coroutines.Deferred

class QuizViewModel : ViewModel() {
    var paisesDisponibles: List<Pais> = emptyList()
    var paisesPartida: List<Pais> = emptyList()
    var opciones: List<Pais> = emptyList()

    var indicePregunta = 0
    var aciertos = 0
    var posicionElegida: Int? = null
    var partidaTerminada = false

    var guardadoRecord: Deferred<Pair<Int, Boolean>>? = null
    var avisoRecordMostrado = false
}