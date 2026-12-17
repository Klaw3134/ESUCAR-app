package com.example.esucarapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.esucarapp.data.Material
import com.example.esucarapp.data.Progreso
import com.example.esucarapp.network.RetrofitClient
import kotlinx.coroutines.launch

/*
 * Barra de progreso del estudiante (datos guardados en el backend):
 * - cargarProgreso    -> GET  rest/v1/progreso
 * - marcarCompletado  -> POST rest/v1/progreso
 */
class ProgresoViewModel : ViewModel() {

    // ids de los materiales que el estudiante completó
    var completados by mutableStateOf<List<Long>>(emptyList())
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    fun cargarProgreso(token: String, username: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.apiService.getProgreso(token)
                if (response.isSuccessful) {
                    val lista = response.body() ?: emptyList()
                    // filter + map (Guía 3): solo los del estudiante, y solo el id del material
                    completados = lista.filter { it.username == username }.map { it.materialId }
                } else {
                    errorMessage = "Error al obtener progreso: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Sin conexión: no se pudo cargar el progreso"
            } finally {
                isLoading = false
            }
        }
    }

    fun marcarCompletado(token: String, username: String, materialId: Long) {
        viewModelScope.launch {
            errorMessage = null
            try {
                val response = RetrofitClient.apiService.marcarCompletado(token, Progreso(username = username, materialId = materialId))
                // 409 = ya estaba marcado (la tabla no permite duplicados): también es éxito
                if (response.isSuccessful || response.code() == 409) {
                    if (materialId !in completados) completados = completados + materialId
                } else {
                    errorMessage = "Error al guardar progreso: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Sin conexión: no se pudo guardar el progreso"
            }
        }
    }

    fun estaCompletado(materialId: Long?): Boolean = materialId != null && materialId in completados

    // count: avance de una lista de materiales (0.0 a 1.0)
    fun progresoDe(lista: List<Material>): Float {
        if (lista.isEmpty()) return 0f
        val revisados = lista.count { it.id != null && it.id in completados }
        return revisados.toFloat() / lista.size
    }

    // Ciclo for (Guía 3): cantidad de materiales revisados
    fun totalRevisados(lista: List<Material>): Int {
        var revisados = 0
        for (material in lista) {
            if (material.id != null && material.id in completados) revisados++
        }
        return revisados
    }
}
