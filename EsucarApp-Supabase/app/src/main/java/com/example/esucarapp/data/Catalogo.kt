package com.example.esucarapp.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/*
 * Datos fijos de la app: asignaturas y unidades del caso ESUCAR.
 * Los MATERIALES, CONSULTAS y PROGRESO ya no son simulados: vienen del backend.
 */
object Catalogo {

    val asignaturas: List<Asignatura> = listOf(
        Asignatura(
            1, "DPE-101", "Derecho Penal", "Prof. Rojas",
            listOf(
                Unidad(1, "Introducción al Derecho"),
                Unidad(2, "Teoría del Delito"),
                Unidad(3, "Penas y Medidas")
            )
        ),
        Asignatura(
            2, "PPO-102", "Procedimientos Policiales", "Prof. Muñoz",
            listOf(
                Unidad(1, "Marco Normativo"),
                Unidad(2, "Control de Identidad"),
                Unidad(3, "Procedimientos en Flagrancia")
            )
        ),
        Asignatura(
            3, "DFP-103", "Defensa Personal", "Prof. Soto",
            listOf(
                Unidad(1, "Fundamentos"),
                Unidad(2, "Técnicas de Control"),
                Unidad(3, "Uso Proporcional de la Fuerza")
            )
        ),
        Asignatura(
            4, "ETP-104", "Ética Profesional", "Prof. Herrera",
            listOf(
                Unidad(1, "Fundamentos de la Ética"),
                Unidad(2, "Probidad y Transparencia"),
                Unidad(3, "Derechos Humanos y Función Policial")
            )
        )
    )

    val tiposMaterial: List<String> = listOf("Guía", "Lectura", "Presentación", "Video")

    fun buscarAsignatura(id: Int): Asignatura? = asignaturas.find { it.id == id }

    fun nombreAsignatura(id: Int): String = buscarAsignatura(id)?.nombre ?: ""

    // Fecha actual en texto, ej: "24 nov 2026 · 12:40"
    fun ahora(): String =
        SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "CL")).format(Date())

    // Divide el contenido del material en páginas (un párrafo por página).
    // Los párrafos se separan con una línea en blanco.
    fun paginasDe(contenido: String): List<PaginaMaterial> {
        val parrafos = contenido.split("\n\n").map { it.trim() }.filter { it.isNotBlank() }
        if (parrafos.isEmpty()) return listOf(PaginaMaterial(1, "Este material no tiene contenido."))
        return parrafos.mapIndexed { indice, texto -> PaginaMaterial(indice + 1, texto) }
    }
}
