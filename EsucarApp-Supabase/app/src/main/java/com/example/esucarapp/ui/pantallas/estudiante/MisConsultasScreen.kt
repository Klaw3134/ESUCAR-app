package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.GrisTexto
import com.example.esucarapp.ui.theme.Verde
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel

// Mensajes que el estudiante envió al docente (GET rest/v1/consultas: Supabase solo entrega las del estudiante)
@Composable
fun MisConsultasScreen(
    usuario: String,
    token: String,
    consultaViewModel: ConsultaViewModel,
    onAbrirConsulta: (Long) -> Unit
) {
    LaunchedEffect(Unit) {
        consultaViewModel.cargarConsultas(token)
    }
    val misConsultas = consultaViewModel.consultasDe(usuario)
    val pendientes = misConsultas.count { !it.respondida }

    Scaffold(topBar = { BarraSuperior("Mis consultas") }) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Revisa tus consultas y las respuestas del docente.", color = GrisTexto)
                Spacer(Modifier.height(12.dp))
                EncabezadoSeccion("Consultas enviadas", "$pendientes pendientes · ${misConsultas.size} en total")
            }
            if (consultaViewModel.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Verde)
                    }
                }
            }
            consultaViewModel.errorMessage?.let { error ->
                item { MensajeError(error) }
            }
            if (misConsultas.isEmpty() && !consultaViewModel.isLoading) {
                item {
                    EstadoVacio(
                        Icons.Default.ChatBubbleOutline,
                        "Aún no has enviado consultas",
                        "Entra a un material y usa «Consultar al Docente»."
                    )
                }
            }
            items(misConsultas, key = { it.id ?: 0L }) { consulta ->
                TarjetaConsulta(
                    consulta = consulta,
                    encabezado = Catalogo.nombreAsignatura(consulta.asignaturaId),
                    onClick = { consulta.id?.let { onAbrirConsulta(it) } }
                )
            }
            item {
                Text(
                    "Para enviar una nueva consulta, entra a un material y completa «Consultar al Docente».",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
        }
    }
}
