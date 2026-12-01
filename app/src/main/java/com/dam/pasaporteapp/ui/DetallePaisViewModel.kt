package com.dam.pasaporteapp.ui

import androidx.lifecycle.ViewModel
import com.dam.pasaporteapp.model.CountryDetailResponse

class DetallePaisViewModel : ViewModel() {
    var codigoCargado: String? = null
    var paisCargado: CountryDetailResponse? = null
}