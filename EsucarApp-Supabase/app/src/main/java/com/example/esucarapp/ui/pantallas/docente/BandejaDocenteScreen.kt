package com.example.esucarapp.ui.pantallas.docente

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel

// Bandeja del docente: consultas desde el backend, con pestañas Todas / Pendientes / Respondidas
@Composable
fun BandejaDocenteScreen(
    usuario: String,
    token: String,
    consultaViewModel: ConsultaViewModel,
    onAbrirConsulta: (Long) -> Unit,
    onCerrarSesion: () -> Unit
) {
    LaunchedEffect(Unit) {
        consultaViewModel.cargarConsultas(token)
    }
    var pestana by remember { mutableStateOf(0) }
    val total = consultaViewModel.consultas.size
    val pendientes = consultaViewModel.consultas.count { !it.respondida }
    val titulos = listOf("Todas · $total", "Pendientes · $pendientes", "Respondidas · ${total - pendientes}")
    val lista = consultaViewModel.consultasFiltradas(pestana)

    Scaffold(
        topBar = {
            BarraSuperior("Bandeja del docente", acciones = { IconoPerfil(usuario, "Docente", onCerrarSesion) })
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            Text(
                "Revisa y responde las consultas de tus estudiantes.",
                color = GrisTexto,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(8.dp))
            TabRow(selectedTabIndex = pestana, containerColor = FondoApp, contentColor = Verde) {
                titulos.forEachIndexed { indice, texto ->
                    Tab(
                        selected = pestana == indice,
                        onClick = { pestana = indice },
                        text = {
                            Text(
                                texto,
                                fontWeight = if (pestana == indice) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        selectedContentColor = Verde,
                        unselectedContentColor = GrisTexto
                    )
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { EncabezadoSeccion("Consultas recibidas", "Más recientes") }
                if (consultaViewModel.isLoading) {
                    item { CircularProgressIndicator(color = Verde) }
                }
                consultaViewModel.errorMessage?.let { error ->
                    item { MensajeError(error) }
                }
                if (lista.isEmpty() && !consultaViewModel.isLoading) {
                    item {
                        EstadoVacio(
                            Icons.Default.Inbox,
                            "No hay consultas aquí",
                            "Cuando un estudiante te escriba, aparecerá en esta bandeja."
                        )
                    }
                }
                items(lista, key = { it.id ?: 0L }) { consulta ->
                    TarjetaConsulta(
                        consulta = consulta,
                        encabezado = "${consulta.estudiante} · ${Catalogo.nombreAsignatura(consulta.asignaturaId)}",
                        onClick = { consulta.id?.let { onAbrirConsulta(it) } }
                    )
                }
            }
        }
    }
}
