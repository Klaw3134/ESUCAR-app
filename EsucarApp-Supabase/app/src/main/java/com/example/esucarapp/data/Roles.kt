package com.example.esucarapp.data

// Tipos de usuario (deben coincidir con los que acepta el backend)
object Roles {
    const val ESTUDIANTE = "ESTUDIANTE"
    const val DOCENTE = "DOCENTE"

    fun nombreVisible(rol: String): String =
        if (rol == DOCENTE) "Docente" else "Estudiante"
}
