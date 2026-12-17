package com.example.esucarapp.network

import com.example.esucarapp.data.Consulta
import com.example.esucarapp.data.LoginRequest
import com.example.esucarapp.data.LoginResponse
import com.example.esucarapp.data.Material
import com.example.esucarapp.data.Perfil
import com.example.esucarapp.data.Progreso
import com.example.esucarapp.data.RegistroRequest
import com.example.esucarapp.data.RespuestaRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

/*
 * Endpoints de Supabase.
 *  - auth/v1/...  -> Supabase Auth (registro e inicio de sesión, entrega el JWT)
 *  - rest/v1/...  -> API REST automática de las tablas (PostgREST)
 * La "apikey" del proyecto se agrega en RetrofitClient a TODAS las peticiones.
 * El token del usuario va en @Header("Authorization") igual que en la guía.
 */
interface ApiService {

    // ---------- Autenticación ----------
    @POST("auth/v1/signup")
    suspend fun registrar(@Body request: RegistroRequest): Response<Unit>

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String,
        @Body request: LoginRequest
    ): Response<LoginResponse>

    // Perfil (rol) del usuario que inició sesión. Filtro de Supabase: id=eq.<uuid>
    @GET("rest/v1/profiles")
    suspend fun getPerfil(
        @Header("Authorization") token: String,
        @Query("id") filtroId: String,
        @Query("select") select: String = "*"
    ): Response<List<Perfil>>

    // ---------- Materiales ----------
    @GET("rest/v1/materiales")
    suspend fun getMateriales(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order") orden: String = "id.asc"
    ): Response<List<Material>>

    @POST("rest/v1/materiales")
    suspend fun crearMaterial(
        @Header("Authorization") token: String,
        @Body request: Material
    ): Response<Unit>

    // ---------- Consultas / mensajes ----------
    // Por seguridad (RLS), el estudiante solo recibe SUS consultas; el docente recibe todas.
    @GET("rest/v1/consultas")
    suspend fun getConsultas(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*",
        @Query("order") orden: String = "id.desc"
    ): Response<List<Consulta>>

    @POST("rest/v1/consultas")
    suspend fun crearConsulta(
        @Header("Authorization") token: String,
        @Body request: Consulta
    ): Response<Unit>

    // Responder: actualiza la consulta con id=eq.<id>
    @PATCH("rest/v1/consultas")
    suspend fun responderConsulta(
        @Header("Authorization") token: String,
        @Query("id") filtroId: String,
        @Body request: RespuestaRequest
    ): Response<Unit>

    // ---------- Progreso ----------
    @GET("rest/v1/progreso")
    suspend fun getProgreso(
        @Header("Authorization") token: String,
        @Query("select") select: String = "*"
    ): Response<List<Progreso>>

    @POST("rest/v1/progreso")
    suspend fun marcarCompletado(
        @Header("Authorization") token: String,
        @Body request: Progreso
    ): Response<Unit>
}
