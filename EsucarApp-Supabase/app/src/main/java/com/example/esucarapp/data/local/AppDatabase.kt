package com.example.esucarapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// Base de datos local SQLite (Room) para el modo SIN conexión.
// Mismo patrón Singleton de la guía de persistencia.
@Database(entities = [MaterialDescargadoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun materialDescargadoDao(): MaterialDescargadoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obtenerBaseDeDatos(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "esucar_offline_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
