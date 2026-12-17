package com.example.esucarapp.ui.pantallas.docente

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel
import com.example.esucarapp.ui.viewmodels.MaterialViewModel

// El docente responde una consulta: PATCH rest/v1/consultas?id=eq.<id> (Supabase)
@Composable
fun ResponderConsultaScreen(
    consultaId: Long,
    token: String,
    consultaViewModel: ConsultaViewModel,
    materialViewModel: MaterialViewModel,
    onVolver: () -> Unit,
    onAbrirMaterial: (Long) -> Unit
) {
    val consulta = consultaViewModel.buscarConsulta(consultaId)
    if (consulta == null) {
        MensajeNoEncontrado("Consulta no encontrada")
        return
    }
    val asignatura = Catalogo.buscarAsignatura(consulta.asignaturaId)
    val material = materialViewModel.buscarMaterial(consulta.materialId)
    val context = LocalContext.current

    Scaffold(
        topBar = {
            BarraSuperior(if (consulta.respondida) "Consulta respondida" else "Responder consulta", onVolver = onVolver)
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(asignatura?.nombre ?: "", color = Verde, fontWeight = FontWeight.SemiBold)
            Text(consulta.asunto, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(consulta.fecha, style = MaterialTheme.typography.bodySmall, color = GrisTexto, modifier = Modifier.weight(1f))
                ChipEstado(consulta.respondida)
            }

            TarjetaContorno {
                Text("Estudiante: ${consulta.estudiante}", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(consulta.mensaje, style = MaterialTheme.typography.bodyMedium)
            }

            if (material != null) {
                Text("Material relacionado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                TarjetaMaterialRelacionado(material, asignatura?.nombre ?: "") { onAbrirMaterial(consulta.materialId) }
            }

            if (consulta.respondida) {
                TarjetaContorno {
                    Text("Tu respuesta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(consulta.fechaRespuesta ?: "", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                    Spacer(Modifier.height(8.dp))
                    Text(consulta.respuesta ?: "")
                }
            } else {
                Text("Tu respuesta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = consultaViewModel.respuesta,
                    onValueChange = { consultaViewModel.respuesta = it; consultaViewModel.errorMessage = null },
                    placeholder = { Text("Escribe una respuesta para el estudiante...") },
                    minLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                consultaViewModel.errorMessage?.let { error -> MensajeError(error) }
                if (consultaViewModel.isLoading) {
                    CircularProgressIndicator(color = Verde)
                } else {
                    Button(
                        onClick = {
                            consultaViewModel.responderConsulta(token, consulta) {
                                Toast.makeText(context, "Respuesta enviada a ${consulta.estudiante}", Toast.LENGTH_SHORT).show()
                                onVolver()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Enviar respuesta")
                    }
                }
            }
        }
    }
}
