package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.local.MaterialDescargadoDao
import com.example.esucarapp.data.local.MaterialDescargadoEntity
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import kotlinx.coroutines.launch

/*
 * FUNCIONALIDAD OFFLINE: materiales descargados.
 * Se leen desde Room (SQLite del teléfono), así que funcionan SIN internet.
 */
@Composable
fun DescargasScreen(
    usuario: String,
    sinConexion: Boolean,
    dao: MaterialDescargadoDao,
    onAbrir: (Int) -> Unit,
    onSalir: () -> Unit
) {
    var descargados by remember { mutableStateOf<List<MaterialDescargadoEntity>>(emptyList()) }
    val scope = rememberCoroutineScope()

    // Cargar desde Room al entrar (no usa la red)
    LaunchedEffect(usuario) {
        descargados = dao.obtenerDescargados(usuario)
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = "Mis descargas",
                onVolver = if (sinConexion) onSalir else null
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    if (sinConexion) "Modo sin conexión · $usuario" else "Material guardado en este teléfono",
                    color = GrisTexto
                )
                Spacer(Modifier.height(8.dp))
                EncabezadoSeccion("Disponibles sin internet", "${descargados.size} materiales")
            }
            if (descargados.isEmpty()) {
                item {
                    EstadoVacio(
                        Icons.Default.DownloadForOffline,
                        "No tienes descargas",
                        "Entra a un material y toca «Descargar» para verlo sin internet."
                    )
                }
            }
            items(descargados, key = { it.id }) { material ->
                TarjetaContorno(onClick = { onAbrir(material.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDestacado(iconoDeTipo(material.tipo), colorAsignatura(material.asignaturaId), 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(material.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${Catalogo.nombreAsignatura(material.asignaturaId)} · Unidad ${material.unidad}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                        IconButton(onClick = {
                            scope.launch {
                                dao.eliminarPorId(material.id)
                                descargados = dao.obtenerDescargados(usuario)
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar descarga", tint = GrisTexto)
                        }
                    }
                }
            }
        }
    }
}
