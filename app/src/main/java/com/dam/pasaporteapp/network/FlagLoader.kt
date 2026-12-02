package com.dam.pasaporteapp.network

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.model.GlideUrl
import com.bumptech.glide.load.model.LazyHeaders
import com.dam.pasaporteapp.R

object FlagLoader {

    // Ponemos la cabecera User-Agent en Glide para que carguen todas las banderas
    // y evitar el error HTTP 403 de Wikimedia
    private val cabeceras = LazyHeaders.Builder()
        .addHeader("User-Agent", "PasaporteApp/1.0 (Android)")
        .build()

    fun cargarBandera(imageView: ImageView, url: String?) {
        val origen: Any? = url
            ?.takeIf { it.isNotBlank() }
            ?.let { GlideUrl(it, cabeceras) }

        Glide.with(imageView)
            .load(origen)
            .placeholder(R.drawable.ic_flag_placeholder)
            .fallback(R.drawable.ic_flag_placeholder)
            .error(R.drawable.ic_flag_placeholder)
            .into(imageView)
    }
}