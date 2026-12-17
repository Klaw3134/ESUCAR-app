package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.local.MaterialDescargadoDao
import com.example.esucarapp.data.local.MaterialDescargadoEntity
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import com.example.esucarapp.ui.viewmodels.ProgresoViewModel
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/*
 * Detalle de un material:
 *  - Ver         -> visor paginado
 *  - Descargar   -> guarda en Room (SQLite local) para verlo SIN conexión
 *  - Completar   -> POST rest/v1/progreso (barra de progreso, Supabase)
 *  - Consultar al Docente -> POST rest/v1/consultas (mensaje al docente, Supabase)
 */
@Composable
fun MaterialScreen(
    materialId: Long,
    usuario: String,
    token: String,
    materialViewModel: MaterialViewModel,
    progresoViewModel: ProgresoViewModel,
    consultaViewModel: ConsultaViewModel,
    dao: MaterialDescargadoDao,
    onVolver: () -> Unit,
    onVer: (Long) -> Unit
) {
    val material = materialViewModel.buscarMaterial(materialId)
    if (material == null) {
        MensajeNoEncontrado("Material no encontrado")
        return
    }
    val completado = progresoViewModel.estaCompletado(material.id)
    var descargado by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Al abrir, revisa en Room si este material ya está descargado
    LaunchedEffect(materialId) {
        descargado = dao.buscarDescargado(usuario, materialId) != null
    }

    Scaffold(
        topBar = { BarraSuperior(material.tipo, onVolver = onVolver) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cabecera del material
            TarjetaContorno {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconoDestacado(iconoDeTipo(material.tipo), colorAsignatura(material.asignaturaId), 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(material.titulo, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${Catalogo.nombreAsignatura(material.asignaturaId)} · Unidad ${material.unidad} · ${material.tipo}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }
                if (material.descripcion.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Text(material.descripcion, style = MaterialTheme.typography.bodyMedium)
                }
                Spacer(Modifier.height(6.dp))
                Text("Publicado por ${material.docente}", style = MaterialTheme.typography.labelMedium, color = GrisTexto)
            }

            // Imagen de apoyo (opcional) desde una URL, con Coil (igual que ProductoItem)
            if (!material.imagenUrl.isNullOrBlank()) {
                AsyncImage(
                    model = material.imagenUrl,
                    contentDescription = material.titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onVer(materialId) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Ver")
                }
                // DESCARGAR: guardar en SQLite local (Room) -> funcionalidad offline
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            dao.insertarMaterial(
                                MaterialDescargadoEntity(
                                    materialId = materialId,
                                    username = usuario,
                                    asignaturaId = material.asignaturaId,
                                    unidad = material.unidad,
                                    titulo = material.titulo,
                                    tipo = material.tipo,
                                    descripcion = material.descripcion,
                                    contenido = material.contenido
                                )
                            )
                            descargado = true
                            snackbarHostState.showSnackbar("Descargado: disponible sin conexión en «Descargas»")
                        }
                    },
                    enabled = !descargado,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    Icon(
                        if (descargado) Icons.Default.CloudDone else Icons.Default.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (descargado) "Descargado" else "Descargar")
                }
                // COMPLETAR: se guarda en el backend -> barra de progreso
                FilledTonalButton(
                    onClick = { progresoViewModel.marcarCompletado(token, usuario, materialId) },
                    enabled = !completado,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = GrisChip,
                        contentColor = TextoPrincipal,
                        disabledContainerColor = VerdeClaro,
                        disabledContentColor = VerdeOscuro
                    )
                ) {
                    if (completado) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(if (completado) "Completado" else "Completar")
                }
            }
            progresoViewModel.errorMessage?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))

            // Formulario "Consultar al Docente" (se envía al backend)
            Text("Consultar al Docente", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Tu mensaje llegará a la bandeja del docente.", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
            OutlinedTextField(
                value = consultaViewModel.asunto,
                onValueChange = { consultaViewModel.asunto = it; consultaViewModel.errorMessage = null },
                label = { Text("Asunto") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = consultaViewModel.mensaje,
                onValueChange = { consultaViewModel.mensaje = it; consultaViewModel.errorMessage = null },
                label = { Text("Mensaje") },
                minLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            consultaViewModel.errorMessage?.let { error -> MensajeError(error) }
            if (consultaViewModel.isLoading) {
                CircularProgressIndicator(color = Verde)
            } else {
                Button(
                    onClick = {
                        consultaViewModel.enviarConsulta(token, usuario, material) {
                            scope.launch { snackbarHostState.showSnackbar("Consulta enviada al docente") }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Enviar Consulta")
                }
            }
        }
    }
}
