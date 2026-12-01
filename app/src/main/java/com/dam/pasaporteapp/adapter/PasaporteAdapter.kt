package com.dam.pasaporteapp.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.dam.pasaporteapp.R
import com.dam.pasaporteapp.database.PaisVisitado
import com.dam.pasaporteapp.databinding.ItemPasaporteBinding
import com.dam.pasaporteapp.network.FlagLoader

class PasaporteAdapter(
    private val onPaisClick: (PaisVisitado) -> Unit,
    private val onEditarNota: (PaisVisitado) -> Unit,
    private val onQuitarPais: (PaisVisitado) -> Unit
) : ListAdapter<PaisVisitado, PasaporteAdapter.VisitadoViewHolder>(DIFERENCIAS) {

    class VisitadoViewHolder(
        val binding: ItemPasaporteBinding
    ) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VisitadoViewHolder {
        val binding = ItemPasaporteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VisitadoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: VisitadoViewHolder, position: Int) {
        val pais = getItem(position)
        val binding = holder.binding
        val context = binding.root.context

        val capital = pais.capital.ifBlank { context.getString(R.string.no_capital) }
        binding.tvNombrePasaporte.text = pais.name
        binding.tvCapitalRegion.text =
            context.getString(R.string.pasaporte_capital_region, capital, pais.region)

        val tieneNota = pais.note.isNotBlank()
        binding.tvNotaPasaporte.text = if (tieneNota) {
            pais.note
        } else {
            context.getString(R.string.pasaporte_sin_nota)
        }
        val colorNota = if (tieneNota) R.color.texto_principal else R.color.texto_secundario
        binding.tvNotaPasaporte.setTextColor(ContextCompat.getColor(context, colorNota))

        FlagLoader.cargarBandera(binding.ivBanderaPasaporte, pais.flagUrl)

        binding.root.setOnClickListener { onPaisClick(pais) }
        binding.btnEditarNota.setOnClickListener { onEditarNota(pais) }
        binding.btnQuitarPais.setOnClickListener { onQuitarPais(pais) }
    }

    companion object {
        private val DIFERENCIAS = object : DiffUtil.ItemCallback<PaisVisitado>() {
            override fun areItemsTheSame(anterior: PaisVisitado, nuevo: PaisVisitado): Boolean =
                anterior.code == nuevo.code

            override fun areContentsTheSame(anterior: PaisVisitado, nuevo: PaisVisitado): Boolean =
                anterior == nuevo
        }
    }
}