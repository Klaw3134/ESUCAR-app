package com.example.esucarapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

// Operaciones SQL sobre la tabla local (igual que ProductoDao de la guía)
@Dao
interface MaterialDescargadoDao {

    @Insert
    suspend fun insertarMaterial(material: MaterialDescargadoEntity)

    // Materiales descargados por un estudiante
    @Query("SELECT * FROM materiales_descargados WHERE username = :username")
    suspend fun obtenerDescargados(username: String): List<MaterialDescargadoEntity>

    // Para saber si un material ya fue descargado
    @Query("SELECT * FROM materiales_descargados WHERE username = :username AND materialId = :materialId LIMIT 1")
    suspend fun buscarDescargado(username: String, materialId: Long): MaterialDescargadoEntity?

    // Para abrir un material descargado en el visor sin conexión
    @Query("SELECT * FROM materiales_descargados WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): MaterialDescargadoEntity?

    // Borrar una descarga
    @Query("DELETE FROM materiales_descargados WHERE id = :id")
    suspend fun eliminarPorId(id: Int)
}
