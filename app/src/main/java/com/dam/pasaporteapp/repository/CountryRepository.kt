package com.dam.pasaporteapp.repository

import android.content.Context
import androidx.room.withTransaction
import com.dam.pasaporteapp.database.PaisVisitado
import com.dam.pasaporteapp.database.PasaporteDatabase
import com.dam.pasaporteapp.model.CountryDetailResponse
import com.dam.pasaporteapp.model.Pais
import com.dam.pasaporteapp.network.RetrofitHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class CountryRepository(contexto: Context) {

    private val baseDeDatos = PasaporteDatabase.obtenerInstancia(contexto)
    private val paisVisitadoDao = baseDeDatos.paisVisitadoDao()

    // Descarga única de todos los países
    suspend fun getAllCountries(): List<Pais> = withContext(Dispatchers.IO) {
        val respuesta = RetrofitHelper.apiService.getAllCountries()
        if (!respuesta.isSuccessful) {
            throw HttpException(respuesta)
        }

        val paises = respuesta.body()
            ?: throw IOException("La respuesta no contiene países")

        paises.map { country ->
            Pais(
                codigo = country.alpha2Code,
                nombre = country.name,
                capital = country.capital,
                region = country.region,
                urlBandera = country.flags?.png
            )
        }.sortedBy { it.nombre.lowercase() }
    }

    // Consulta de país por su código
    suspend fun getCountryByCode(codigo: String): CountryDetailResponse =
        withContext(Dispatchers.IO) {
            RetrofitHelper.apiService.getCountryByCode(codigo)
        }

    suspend fun getQuizCountries(): List<Pais> = withContext(Dispatchers.IO) {
        RetrofitHelper.apiService.getIndependentCountries()
            .mapNotNull { country ->
                val bandera = country.flags?.png
                    ?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null

                Pais(
                    codigo = country.alpha2Code,
                    nombre = country.name,
                    capital = null,
                    region = null,
                    urlBandera = bandera
                )
            }
            .distinctBy { it.codigo }
    }

    suspend fun estaVisitado(codigo: String): Boolean {
        return paisVisitadoDao.buscarPorCodigo(codigo) != null
    }

    // Usamos transacciones de Room para que la operación sea segura
    suspend fun cambiarEstadoVisita(
        codigo: String,
        pais: CountryDetailResponse
    ): Boolean = baseDeDatos.withTransaction {
        val guardado = paisVisitadoDao.buscarPorCodigo(codigo)
        if (guardado == null) {
            paisVisitadoDao.insertar(pais.toEntity(codigo))
            true
        } else {
            paisVisitadoDao.eliminar(guardado)
            false
        }
    }

    // Convertimos el modelo de la API a la entidad de Room (toEntity)
    private fun CountryDetailResponse.toEntity(codigo: String): PaisVisitado {
        return PaisVisitado(
            code = codigo,
            name = name,
            capital = capital.orEmpty(),
            region = region.orEmpty(),
            flagUrl = flags?.png.orEmpty()
        )
    }

    fun observarVisitados(): Flow<List<PaisVisitado>> = paisVisitadoDao.observarVisitados()

    fun observarCodigosVisitados(): Flow<List<String>> = paisVisitadoDao.observarCodigosVisitados()

    suspend fun guardarNota(pais: PaisVisitado, nota: String) {
        paisVisitadoDao.actualizar(pais.copy(note = nota.trim()))
    }

    suspend fun eliminarVisitado(pais: PaisVisitado) {
        paisVisitadoDao.eliminar(pais)
    }

    suspend fun vaciarPasaporte() {
        paisVisitadoDao.vaciarPasaporte()
    }
}