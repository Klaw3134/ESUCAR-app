package com.example.esucarapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla LOCAL (SQLite / Room) con los materiales descargados para ver SIN conexión.
// Mismo patrón que ProductoEntity de la guía de persistencia.
@Entity(tableName = "materiales_descargados")
data class MaterialDescargadoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val materialId: Long,       // id del material en el backend
    val username: String,       // estudiante que lo descargó
    val asignaturaId: Int,
    val unidad: Int,
    val titulo: String,
    val tipo: String,
    val descripcion: String,
    val contenido: String
)
