package com.example.esucarapp.data

import com.google.gson.annotations.SerializedName

// ================== Modelos locales (fijos en la app) ==================

data class Unidad(
    val numero: Int,
    val titulo: String
)

data class Asignatura(
    val id: Int,
    val codigo: String,
    val nombre: String,
    val docente: String,
    val unidades: List<Unidad>
)

// Contenido de una página del visor
data class PaginaMaterial(
    val numero: Int,
    val texto: String
)

// ================== Supabase Auth (registro e inicio de sesión) ==================
// Supabase Auth trabaja con email; la app convierte el usuario en "usuario@esucar.app".

data class DatosUsuario(
    val username: String,
    val rol: String
)

// POST auth/v1/signup  -> "data" queda guardado y el trigger crea el perfil con el rol
data class RegistroRequest(
    val email: String,
    val password: String,
    val data: DatosUsuario
)

// POST auth/v1/token?grant_type=password
data class LoginRequest(
    val email: String,
    val password: String
)

data class UsuarioAuth(
    val id: String,
    val email: String?
)

// Respuesta del login: token de acceso (JWT) + usuario
data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    val user: UsuarioAuth
)

// Tabla "profiles": username y rol de cada usuario
data class Perfil(
    val id: String,
    val username: String,
    val rol: String
)

// ================== Tablas de la app (Supabase usa nombres con guion bajo) ==================
// @SerializedName indica a Gson el nombre de la columna en la base de datos.

data class Material(
    val id: Long? = null,
    @SerializedName("asignatura_id") val asignaturaId: Int,
    val unidad: Int,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val contenido: String,
    val docente: String,
    @SerializedName("imagen_url") val imagenUrl: String? = null
)

data class Consulta(
    val id: Long? = null,
    val estudiante: String,
    @SerializedName("asignatura_id") val asignaturaId: Int,
    @SerializedName("material_id") val materialId: Long,
    val asunto: String,
    val mensaje: String,
    val fecha: String,
    val respuesta: String? = null,
    @SerializedName("fecha_respuesta") val fechaRespuesta: String? = null
) {
    val respondida: Boolean
        get() = respuesta != null
}

// Cuerpo para responder una consulta (PATCH)
data class RespuestaRequest(
    val respuesta: String,
    @SerializedName("fecha_respuesta") val fechaRespuesta: String
)

data class Progreso(
    val id: Long? = null,
    val username: String,
    @SerializedName("material_id") val materialId: Long
)
