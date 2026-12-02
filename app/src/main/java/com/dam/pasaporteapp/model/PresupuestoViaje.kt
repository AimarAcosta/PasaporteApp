package com.dam.pasaporteapp.model

enum class EstiloViaje(val precioPorPersonaDia: Int) {
    MOCHILERO(50),
    ESTANDAR(100),
    LUJO(250)
}

data class PresupuestoViaje(
    val region: String,
    val dias: Int,
    val viajeros: Int,
    val estilo: EstiloViaje,
    val conSeguro: Boolean
) {
    val total: Double
        get() {
            // Fórmula del presupuesto usando el multiplicador de la región
            val seguroPorDia = if (conSeguro) PRECIO_SEGURO else 0
            val precioPorPersonaDia = estilo.precioPorPersonaDia + seguroPorDia
            return dias * viajeros * precioPorPersonaDia * multiplicador(region)
        }

    companion object {
        const val PRECIO_SEGURO = 5
        const val LIMITE_ECONOMICO = 1_000.0
        const val LIMITE_MODERADO = 3_000.0

        private const val MULT_AFRICA = 0.8
        private const val MULT_ASIA = 0.9
        private const val MULT_EUROPE = 1.2
        private const val MULT_OCEANIA = 1.3
        private const val MULT_DEFECTO = 1.0

        fun multiplicador(region: String): Double = when (region) {
            "Africa" -> MULT_AFRICA
            "Asia" -> MULT_ASIA
            "Europe" -> MULT_EUROPE
            "Oceania" -> MULT_OCEANIA
            else -> MULT_DEFECTO
        }
    }
}