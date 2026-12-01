package com.dam.pasaporteapp.ui

import android.content.Intent
import android.content.res.ColorStateList
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.dam.pasaporteapp.MainActivity
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.BarraNavegacionBinding

fun AppCompatActivity.aplicarInsetsSistema(vistaRaiz: View) {
    ViewCompat.setOnApplyWindowInsetsListener(vistaRaiz) { vista, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        vista.setPadding(barras.left, barras.top, barras.right, barras.bottom)
        insets
    }
}

fun AppCompatActivity.configurarBarraNavegacion(
    barra: BarraNavegacionBinding,
    botonActivoId: Int? = null
) {
    val botones = mapOf(
        R.id.btnInicio to (barra.btnInicio to MainActivity::class.java),
        R.id.btnPasaporte to (barra.btnPasaporte to PasaporteActivity::class.java),
        R.id.btnQuiz to (barra.btnQuiz to QuizActivity::class.java),
        R.id.btnAjustes to (barra.btnAjustes to AjustesActivity::class.java)
    )

    val colorActivo = ContextCompat.getColor(this, R.color.primario)
    val colorInactivo = ContextCompat.getColor(this, R.color.texto_secundario)

    botones.forEach { (id, par) ->
        val (boton, destino) = par
        val color = if (id == botonActivoId) colorActivo else colorInactivo
        boton.imageTintList = ColorStateList.valueOf(color)

        boton.setOnClickListener {
            val intent = Intent(this, destino).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            }
            startActivity(intent)
        }
    }
}