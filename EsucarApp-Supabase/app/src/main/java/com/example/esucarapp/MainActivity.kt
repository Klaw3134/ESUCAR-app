package com.example.esucarapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.esucarapp.data.local.AppDatabase
import com.example.esucarapp.navegacion.AppNavegacion
import com.example.esucarapp.ui.theme.EsucarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Room (SQLite local) solo para el modo SIN conexión: materiales descargados
        val database = AppDatabase.obtenerBaseDeDatos(applicationContext)
        val dao = database.materialDescargadoDao()

        setContent {
            EsucarTheme {
                // Login, materiales, consultas y progreso van al backend (Retrofit)
                AppNavegacion(dao = dao)
            }
        }
    }
}
