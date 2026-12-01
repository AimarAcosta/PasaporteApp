package com.dam.pasaporteapp.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.databinding.ItemPaisBinding
import com.dam.pasaporteapp.model.Pais
import com.dam.pasaporteapp.network.FlagLoader

class PaisAdapter(
    private val onPaisClick: (Pais) -> Unit
) : RecyclerView.Adapter<PaisAdapter.PaisViewHolder>() {

    private var listaPaises: List<Pais> = emptyList()
    private var codigosVisitados: Set<String> = emptySet()

    fun actualizarPaises(paises: List<Pais>) {
        listaPaises = paises
        notifyDataSetChanged()
    }

    fun actualizarVisitados(nuevosCodigos: Set<String>) {
        val codigosAnteriores = codigosVisitados
        codigosVisitados = nuevosCodigos

        listaPaises.forEachIndexed { posicion, pais ->
            val estabaVisitado = pais.codigo in codigosAnteriores
            val estaVisitado = pais.codigo in nuevosCodigos
            if (estabaVisitado != estaVisitado) {
                notifyItemChanged(posicion)
            }
        }
    }

    inner class PaisViewHolder(
        private val binding: ItemPaisBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun mostrar(pais: Pais) {
            val context = binding.root.context

            binding.tvNombrePais.text = pais.nombre
            binding.tvCapital.text = pais.capital
                ?.takeIf { it.isNotBlank() }
                ?: context.getString(R.string.no_capital)
            binding.tvRegion.text = pais.region.orEmpty()

            FlagLoader.cargarBandera(binding.ivBandera, pais.urlBandera)

            val visitado = pais.codigo in codigosVisitados
            val icono = if (visitado) R.drawable.ic_bookmark_filled else R.drawable.ic_bookmark_border
            val colorIcono = if (visitado) R.color.visita_icono_guardado else R.color.visita_icono_no_guardado
            val descripcion = if (visitado) R.string.estado_pais_visitado else R.string.estado_pais_no_visitado

            binding.ivVisitado.setImageResource(icono)
            binding.ivVisitado.imageTintList =
                ColorStateList.valueOf(ContextCompat.getColor(context, colorIcono))
            binding.ivVisitado.contentDescription = context.getString(descripcion)

            binding.root.setOnClickListener { onPaisClick(pais) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PaisViewHolder {
        val binding = ItemPaisBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaisViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PaisViewHolder, position: Int) {
        holder.mostrar(listaPaises[position])
    }

    override fun getItemCount(): Int = listaPaises.size
}