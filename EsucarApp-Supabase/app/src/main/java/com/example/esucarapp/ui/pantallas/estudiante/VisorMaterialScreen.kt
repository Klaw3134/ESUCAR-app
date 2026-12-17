package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import coil.compose.AsyncImage

/*
 * Visor paginado. Sirve para:
 *  - material ONLINE (viene del backend)
 *  - material DESCARGADO (viene de Room, sin conexión) -> sinConexion = true
 * Cada párrafo del contenido es una página.
 */
@Composable
fun VisorMaterialScreen(
    titulo: String,
    subtitulo: String,
    tipo: String,
    contenido: String,
    sinConexion: Boolean,
    onVolver: () -> Unit,
    imagenUrl: String? = null
) {
    val paginas = Catalogo.paginasDe(contenido)
    var pagina by remember { mutableStateOf(1) }
    val actual = paginas[pagina - 1]

    Scaffold(topBar = { BarraSuperior("Visor de material", onVolver = onVolver) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = GrisTexto)
            if (sinConexion) {
                Text(
                    "Disponible sin conexión (guardado en el teléfono)",
                    style = MaterialTheme.typography.labelMedium,
                    color = VerdeOscuro,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(VerdeClaro)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Imagen de apoyo en la primera página (solo con conexión, la carga Coil)
            if (pagina == 1 && !imagenUrl.isNullOrBlank()) {
                AsyncImage(
                    model = imagenUrl,
                    contentDescription = titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            TarjetaContorno(elevacion = 4.dp) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("ESUCAR", color = Verde, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.weight(1f))
                    Text(tipo.uppercase(), color = GrisTexto, style = MaterialTheme.typography.labelSmall)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = GrisBorde)
                Text(actual.texto, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(10.dp))
                Text(
                    "${actual.numero}",
                    style = MaterialTheme.typography.labelSmall,
                    color = GrisTexto,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                OutlinedIconButton(onClick = { pagina-- }, enabled = pagina > 1) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Página anterior")
                }
                Text(
                    "Página $pagina de ${paginas.size}",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                OutlinedIconButton(onClick = { pagina++ }, enabled = pagina < paginas.size) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Página siguiente", tint = Verde)
                }
            }
        }
    }
}
