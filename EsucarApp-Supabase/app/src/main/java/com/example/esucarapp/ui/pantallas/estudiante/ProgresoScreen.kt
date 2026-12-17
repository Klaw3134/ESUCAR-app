package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import com.example.esucarapp.ui.viewmodels.ProgresoViewModel

// Barra de progreso del estudiante: datos de materiales y progreso desde el backend
@Composable
fun ProgresoScreen(
    usuario: String,
    token: String,
    materialViewModel: MaterialViewModel,
    progresoViewModel: ProgresoViewModel,
    onAbrirMaterial: (Long) -> Unit
) {
    LaunchedEffect(Unit) {
        materialViewModel.cargarMateriales(token)
        progresoViewModel.cargarProgreso(token, usuario)
    }

    val todos = materialViewModel.materiales
    val general = progresoViewModel.progresoDe(todos)
    val revisados = progresoViewModel.totalRevisados(todos)
    val pendientes = todos.size - revisados
    // filter + take (Guía 3): próximos 3 materiales sin completar
    val proximos = todos.filter { !progresoViewModel.estaCompletado(it.id) }.take(3)

    Scaffold(topBar = { BarraSuperior("Mi Progreso General") }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    progress = { general },
                    modifier = Modifier.size(180.dp),
                    color = Verde,
                    strokeWidth = 14.dp,
                    trackColor = VerdeClaro,
                    strokeCap = StrokeCap.Round
                )
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${(general * 100).toInt()}%", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text("Total completado", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                }
            }

            materialViewModel.errorMessage?.let { error -> MensajeError(error) }

            // map (Guía 3): cada asignatura -> par (asignatura, avance)
            val avances = Catalogo.asignaturas.map {
                it to progresoViewModel.progresoDe(materialViewModel.materialesDe(it.id))
            }
            TarjetaContorno {
                Text("Por asignatura", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                avances.forEach { (asignatura, avance) ->
                    Spacer(Modifier.height(12.dp))
                    FilaProgreso(asignatura.nombre, avance, colorAsignatura(asignatura.id))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaContorno(modifier = Modifier.weight(1f), colorFondo = VerdeClaro, colorBorde = VerdeClaro) {
                    Text("REVISADOS", style = MaterialTheme.typography.labelSmall, color = VerdeOscuro,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text("$revisados", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
                TarjetaContorno(modifier = Modifier.weight(1f), colorFondo = Blanco) {
                    Text("PENDIENTES", style = MaterialTheme.typography.labelSmall, color = GrisTexto,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                    Text("$pendientes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally))
                }
            }

            if (proximos.isNotEmpty()) {
                Text("Próximos por revisar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                proximos.forEach { material ->
                    TarjetaMaterialRelacionado(
                        material = material,
                        nombreAsignatura = Catalogo.nombreAsignatura(material.asignaturaId),
                        onClick = { material.id?.let { onAbrirMaterial(it) } }
                    )
                }
            }
        }
    }
}
