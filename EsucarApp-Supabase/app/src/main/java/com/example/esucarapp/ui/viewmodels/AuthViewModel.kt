package com.example.esucarapp.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.esucarapp.data.DatosUsuario
import com.example.esucarapp.data.LoginRequest
import com.example.esucarapp.data.RegistroRequest
import com.example.esucarapp.data.Roles
import com.example.esucarapp.network.RetrofitClient
import kotlinx.coroutines.launch

/*
 * Registro, login y sesión con SUPABASE AUTH.
 * 1) Login -> Supabase entrega un JWT (access_token).
 * 2) Con ese token se lee la tabla "profiles" para saber el ROL.
 * Sin token no se puede navegar por las pantallas privadas ni consumir la API.
 */
class AuthViewModel : ViewModel() {

    // Formulario de login / registro
    var username by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmar by mutableStateOf("")
    var rolRegistro by mutableStateOf(Roles.ESTUDIANTE)

    // Sesión
    var token by mutableStateOf<String?>(null)          // "Bearer eyJhbGciOi..."
    var usuarioSesion by mutableStateOf("")
    var rolSesion by mutableStateOf("")
    var modoSinConexion by mutableStateOf(false)         // solo para ver descargas

    var isLoading by mutableStateOf(false)
    var errorMessage by mutableStateOf<String?>(null)

    // Supabase Auth usa email: "pepito" -> "pepito@esucar.app"
    private fun emailDe(usuario: String): String = "${usuario.trim().lowercase()}@esucar.app"

    fun login(onSuccess: (String) -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "Ingresa usuario y contraseña"
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // 1) Iniciar sesión en Supabase Auth
                val response = RetrofitClient.apiService.login("password", LoginRequest(emailDe(username), password))
                if (response.isSuccessful && response.body() != null) {
                    val body = response.body()!!
                    val bearer = "Bearer ${body.accessToken}"

                    // 2) Leer el perfil (username + rol) desde la tabla profiles
                    val perfilResponse = RetrofitClient.apiService.getPerfil(bearer, "eq.${body.user.id}")
                    val perfil = perfilResponse.body()?.firstOrNull()
                    if (perfilResponse.isSuccessful && perfil != null) {
                        token = bearer
                        usuarioSesion = perfil.username
                        rolSesion = perfil.rol
                        modoSinConexion = false
                        password = ""
                        onSuccess(perfil.rol)
                    } else {
                        errorMessage = "No se encontró el perfil del usuario"
                    }
                } else if (response.code() == 400) {
                    errorMessage = "Usuario o contraseña incorrectos"
                } else {
                    errorMessage = "Error de autenticación: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de conexión: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    fun registrar(onSuccess: () -> Unit) {
        val error = when {
            username.isBlank() || password.isBlank() || confirmar.isBlank() -> "Completa todos los campos"
            username.trim().length < 4 -> "El usuario debe tener al menos 4 caracteres"
            username.trim().contains(" ") -> "El usuario no puede tener espacios"
            password.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
            password != confirmar -> "Las contraseñas no coinciden"
            else -> null
        }
        if (error != null) {
            errorMessage = error
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val request = RegistroRequest(
                    email = emailDe(username),
                    password = password,
                    data = DatosUsuario(username.trim().lowercase(), rolRegistro)
                )
                val response = RetrofitClient.apiService.registrar(request)
                if (response.isSuccessful) {
                    password = ""
                    confirmar = ""
                    onSuccess()
                } else if (response.code() == 400 || response.code() == 422) {
                    errorMessage = "El usuario \"${username.trim()}\" ya existe"
                } else {
                    errorMessage = "Error al registrar: ${response.code()}"
                }
            } catch (e: Exception) {
                errorMessage = "Error de conexión: ${e.localizedMessage}"
            } finally {
                isLoading = false
            }
        }
    }

    // Entrar solo a "Descargas" cuando no hay internet (sin token)
    fun entrarSinConexion(onSuccess: () -> Unit) {
        if (username.isBlank()) {
            errorMessage = "Escribe tu usuario para ver tus descargas"
            return
        }
        usuarioSesion = username.trim().lowercase()
        modoSinConexion = true
        errorMessage = null
        onSuccess()
    }

    fun cerrarSesion() {
        token = null
        usuarioSesion = ""
        rolSesion = ""
        modoSinConexion = false
        password = ""
        errorMessage = null
    }
}
