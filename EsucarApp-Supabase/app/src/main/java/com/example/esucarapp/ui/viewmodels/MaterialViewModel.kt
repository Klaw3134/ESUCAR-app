package com.example.esucarapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.Material
import com.example.esucarapp.network.RetrofitClient
import kotlinx.coroutines.launch

/*
 * Materiales desde Supabase (mismo patrón que ProductViewModel de AppProductos):
 * - cargarMateriales  -> GET  rest/v1/materiales
 * - publicarMaterial  -> POST rest/v1/materiales  (docente carga material a una unidad)
 */
class MaterialViewModel : ViewModel() {

    var materiales by mutableStateOf<List<Material>>(emptyList())
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // Formulario "Publicar material"
    var titulo by mutableStateOf("")
    var unidad by mutableStateOf(1)
    var tipo by mutableStateOf(Catalogo.tiposMaterial.first())
    var descripcion by mutableStateOf("")
    var contenido by mutableStateOf("")
    var imagenUrl by mutableStateOf("")

    fun cargarMateriales(token: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.apiService.getMateriales(token)
                if (response.isSuccessful) {
                    materiales = response.body() ?: emptyList()
                } else {
                    errorMessage = "Error al obtener materiales: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Sin conexión con el servidor. Revisa tus materiales en «Descargas»."
            } finally {
                isLoading = false
            }
        }
    }

    fun publicarMaterial(token: String, asignaturaId: Int, docente: String, onSuccess: () -> Unit) {
        if (titulo.trim().length < 4 || contenido.isBlank()) {
            errorMessage = "Ingresa un título (4+ caracteres) y el contenido"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val request = Material(
                    asignaturaId = asignaturaId,
                    unidad = unidad,
                    titulo = titulo.trim(),
                    tipo = tipo,
                    descripcion = descripcion.trim(),
                    contenido = contenido.trim(),
                    docente = docente,
                    imagenUrl = imagenUrl.trim().ifBlank { null }
                )
                val response = RetrofitClient.apiService.crearMaterial(token, request)
                if (response.isSuccessful) {
                    titulo = ""
                    descripcion = ""
                    contenido = ""
                    imagenUrl = ""
                    unidad = 1
                    cargarMateriales(token) // Recargar lista tras crear
                    onSuccess()
                } else if (response.code() == 401 || response.code() == 403) {
                    errorMessage = "No tienes permiso o tu sesión expiró (${response.code()})"
                } else {
                    errorMessage = "Error al publicar material: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de red: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    // ----- Funciones con colecciones (Guía 3) -----

    // Búsqueda con ciclo for: devuelve el material o null
    fun buscarMaterial(id: Long): Material? {
        for (material in materiales) {
            if (material.id == id) return material
        }
        return null
    }

    // filter: materiales de una asignatura
    fun materialesDe(asignaturaId: Int): List<Material> =
        materiales.filter { it.asignaturaId == asignaturaId }

    // filter encadenado: materiales de una unidad
    fun materialesDeUnidad(asignaturaId: Int, unidad: Int): List<Material> =
        materialesDe(asignaturaId).filter { it.unidad == unidad }
}
