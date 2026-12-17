package com.example.esucarapp.ui.pantallas.estudiante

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
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import com.example.esucarapp.ui.viewmodels.ProgresoViewModel

// Inicio del estudiante: asignaturas con su barra de progreso (datos del backend)
@Composable
fun InicioEstudianteScreen(
    usuario: String,
    token: String,
    materialViewModel: MaterialViewModel,
    progresoViewModel: ProgresoViewModel,
    onAbrirAsignatura: (Int) -> Unit,
    onIrDescargas: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    // Igual que ProductListScreen: al entrar se cargan los datos del backend
    LaunchedEffect(Unit) {
        materialViewModel.cargarMateriales(token)
        progresoViewModel.cargarProgreso(token, usuario)
    }
    val general = progresoViewModel.progresoDe(materialViewModel.materiales)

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
                    subtitulo = "Estudiante ESUCAR",
                    acciones = { IconoPerfil(usuario, "Estudiante", onCerrarSesion, claro = true) }
                ) {
                    Spacer(Modifier.height(18.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("Tu avance general", style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.85f), modifier = Modifier.weight(1f))
                        Text("${(general * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = Blanco)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { general },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = Dorado,
                        trackColor = Blanco.copy(alpha = 0.25f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${progresoViewModel.totalRevisados(materialViewModel.materiales)} de ${materialViewModel.materiales.size} materiales revisados",
                        style = MaterialTheme.typography.bodySmall,
                        color = Blanco.copy(alpha = 0.8f)
                    )
                }
            }
            if (materialViewModel.isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(8.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Verde)
                    }
                }
            }
            materialViewModel.errorMessage?.let { error ->
                item {
                    MensajeError(error) {
                        TextButton(onClick = onIrDescargas) { Text("Ir a mis descargas") }
                    }
                }
            }
            item {
                EncabezadoSeccion("Mis Asignaturas", "${Catalogo.asignaturas.size} asignaturas")
            }
            items(Catalogo.asignaturas, key = { it.id }) { asignatura ->
                val lista = materialViewModel.materialesDe(asignatura.id)
                val color = colorAsignatura(asignatura.id)
                TarjetaContorno(onClick = { onAbrirAsignatura(asignatura.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDestacado(iconoAsignatura(asignatura.id), color)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asignatura.nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${asignatura.codigo} · ${lista.size} materiales",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisTexto)
                    }
                    Spacer(Modifier.height(12.dp))
                    FilaProgreso("Progreso de estudio", progresoViewModel.progresoDe(lista), color)
                }
            }
        }
    }
}
