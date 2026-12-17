package com.example.esucarapp.ui.pantallas.docente

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel
import com.example.esucarapp.ui.viewmodels.MaterialViewModel

// Inicio del docente: asignaturas con cantidad de materiales y consultas pendientes (backend)
@Composable
fun InicioDocenteScreen(
    usuario: String,
    token: String,
    materialViewModel: MaterialViewModel,
    consultaViewModel: ConsultaViewModel,
    onAbrirAsignatura: (Int) -> Unit,
    onCerrarSesion: () -> Unit
) {
    LaunchedEffect(Unit) {
        materialViewModel.cargarMateriales(token)
        consultaViewModel.cargarConsultas(token)
    }
    val totalMateriales = materialViewModel.materiales.size
    val totalPendientes = consultaViewModel.consultas.count { !it.respondida }

    Scaffold { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                EncabezadoPrincipal(
                    titulo = "Hola, $usuario",
                    subtitulo = "Docente ESUCAR",
                    acciones = { IconoPerfil(usuario, "Docente", onCerrarSesion, claro = true) }
                ) {
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DatoResumen("$totalMateriales", "Materiales publicados", Modifier.weight(1f))
                        DatoResumen("$totalPendientes", "Consultas pendientes", Modifier.weight(1f))
                    }
                }
            }
            materialViewModel.errorMessage?.let { error ->
                item { MensajeError(error) }
            }
            item { EncabezadoSeccion("Mis Asignaturas", "Toca una para cargar material") }
            items(Catalogo.asignaturas, key = { it.id }) { asignatura ->
                val materiales = materialViewModel.materialesDe(asignatura.id).size
                val pendientes = consultaViewModel.consultas.count { it.asignaturaId == asignatura.id && !it.respondida }
                TarjetaContorno(onClick = { onAbrirAsignatura(asignatura.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDestacado(iconoAsignatura(asignatura.id), colorAsignatura(asignatura.id))
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asignatura.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${asignatura.codigo} · $materiales materiales · ${asignatura.unidades.size} unidades",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisTexto)
                    }
                    if (pendientes > 0) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ChipEstado(respondida = false)
                            Spacer(Modifier.width(8.dp))
                            Text("$pendientes por responder", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                        }
                    }
                }
            }
        }
    }
}

// Cuadro con un número grande dentro del encabezado verde
@Composable
private fun DatoResumen(valor: String, etiqueta: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Blanco.copy(alpha = 0.15f))
            .padding(12.dp)
    ) {
        Text(valor, style = MaterialTheme.typography.headlineSmall, color = Blanco)
        Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = Blanco.copy(alpha = 0.85f))
    }
}
