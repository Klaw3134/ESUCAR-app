package com.example.esucarapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.Consulta
import com.example.esucarapp.data.Material
import com.example.esucarapp.data.RespuestaRequest
import com.example.esucarapp.network.RetrofitClient
import kotlinx.coroutines.launch

/*
 * Mensajes entre estudiante y docente (datos en el backend):
 * - cargarConsultas    -> GET   rest/v1/consultas   (RLS: el estudiante solo recibe las suyas)
 * - enviarConsulta     -> POST  rest/v1/consultas   (estudiante)
 * - responderConsulta  -> PATCH rest/v1/consultas?id=eq.<id>  (docente)
 */
class ConsultaViewModel : ViewModel() {

    var consultas by mutableStateOf<List<Consulta>>(emptyList())
    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // Formulario "Consultar al Docente"
    var asunto by mutableStateOf("")
    var mensaje by mutableStateOf("")

    // Formulario "Responder consulta"
    var respuesta by mutableStateOf("")

    fun cargarConsultas(token: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitClient.apiService.getConsultas(token)
                if (response.isSuccessful) {
                    // más recientes primero
                    consultas = (response.body() ?: emptyList()).sortedByDescending { it.id }
                } else {
                    errorMessage = "Error al obtener consultas: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Sin conexión con el servidor"
            } finally {
                isLoading = false
            }
        }
    }

    // filter (Guía 3): consultas de un estudiante
    fun consultasDe(estudiante: String): List<Consulta> =
        consultas.filter { it.estudiante == estudiante }

    // Bandeja del docente: 0 = todas, 1 = pendientes, 2 = respondidas
    fun consultasFiltradas(filtro: Int): List<Consulta> = when (filtro) {
        1 -> consultas.filter { !it.respondida }
        2 -> consultas.filter { it.respondida }
        else -> consultas
    }

    fun buscarConsulta(id: Long): Consulta? = consultas.find { it.id == id }

    fun enviarConsulta(token: String, estudiante: String, material: Material, onSuccess: () -> Unit) {
        if (asunto.isBlank() || mensaje.isBlank()) {
            errorMessage = "Completa el asunto y el mensaje"
            return
        }
        if (mensaje.trim().length < 10) {
            errorMessage = "El mensaje debe tener al menos 10 caracteres"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val request = Consulta(
                    estudiante = estudiante,
                    asignaturaId = material.asignaturaId,
                    materialId = material.id ?: 0L,
                    asunto = asunto.trim(),
                    mensaje = mensaje.trim(),
                    fecha = Catalogo.ahora()
                )
                val response = RetrofitClient.apiService.crearConsulta(token, request)
                if (response.isSuccessful) {
                    asunto = ""
                    mensaje = ""
                    cargarConsultas(token)
                    onSuccess()
                } else {
                    errorMessage = "Error al enviar consulta: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de red: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun responderConsulta(token: String, consulta: Consulta, onSuccess: () -> Unit) {
        if (respuesta.trim().length < 10) {
            errorMessage = "La respuesta debe tener al menos 10 caracteres"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // Solo se envían los campos que cambian, para la consulta con ese id
                val request = RespuestaRequest(respuesta.trim(), Catalogo.ahora())
                val response = RetrofitClient.apiService.responderConsulta(token, "eq.${consulta.id}", request)
                if (response.isSuccessful) {
                    respuesta = ""
                    cargarConsultas(token)
                    onSuccess()
                } else {
                    errorMessage = "Error al responder: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de red: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }
}
