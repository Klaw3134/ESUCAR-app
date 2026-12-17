package com.example.esucarapp.ui.pantallas.estudiante

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.Material
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import com.example.esucarapp.ui.viewmodels.ProgresoViewModel

/*
 * Unidades de una asignatura con sus materiales (desde el backend).
 * La usan ambos roles; el docente ve el botón "Publicar material".
 */
@Composable
fun AsignaturaScreen(
    asignaturaId: Int,
    esDocente: Boolean,
    materialViewModel: MaterialViewModel,
    progresoViewModel: ProgresoViewModel,
    onVolver: () -> Unit,
    onAbrirMaterial: (Long) -> Unit,
    onPublicar: () -> Unit = {}
) {
    val asignatura = Catalogo.buscarAsignatura(asignaturaId)
    if (asignatura == null) {
        MensajeNoEncontrado("Asignatura no encontrada")
        return
    }
    var unidadAbierta by remember { mutableStateOf(1) }
    val acento = colorAsignatura(asignatura.id)

    Scaffold(
        topBar = { BarraSuperior(asignatura.nombre, onVolver = onVolver) },
        floatingActionButton = {
            if (esDocente) {
                ExtendedFloatingActionButton(
                    onClick = onPublicar,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Publicar material") },
                    containerColor = Verde,
                    contentColor = Blanco
                )
            }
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
                // Cabecera con el color de la asignatura
                TarjetaContorno {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoDestacado(iconoAsignatura(asignatura.id), acento, 52.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asignatura.nombre, style = MaterialTheme.typography.titleLarge)
                            Text(
                                "${asignatura.codigo} · ${asignatura.docente}",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                    }
                    if (!esDocente) {
                        Spacer(Modifier.height(14.dp))
                        FilaProgreso("Tu avance", progresoViewModel.progresoDe(materialViewModel.materialesDe(asignatura.id)), acento)
                    }
                }
            }
            items(asignatura.unidades, key = { it.numero }) { unidad ->
                val materialesUnidad = materialViewModel.materialesDeUnidad(asignatura.id, unidad.numero)
                val abierta = unidadAbierta == unidad.numero
                val revisados = progresoViewModel.totalRevisados(materialesUnidad)
                val forma = RoundedCornerShape(16.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, forma)
                        .clip(forma)
                        .background(Blanco)
                        .border(if (abierta) 1.5.dp else 1.dp, if (abierta) acento else GrisBorde, forma)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { unidadAbierta = if (abierta) 0 else unidad.numero }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Número de la unidad en un círculo
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(if (abierta) acento else acento.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${unidad.numero}", fontWeight = FontWeight.Bold, color = if (abierta) Blanco else acento)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Unidad ${unidad.numero}: ${unidad.titulo}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (esDocente) "${materialesUnidad.size} materiales publicados"
                                else "$revisados de ${materialesUnidad.size} revisados",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                        Icon(
                            if (abierta) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (abierta) "Cerrar unidad" else "Abrir unidad"
                        )
                    }
                    if (abierta) {
                        materialesUnidad.forEach { material ->
                            HorizontalDivider(color = GrisBorde)
                            FilaMaterial(
                                material = material,
                                acento = acento,
                                completado = !esDocente && progresoViewModel.estaCompletado(material.id),
                                onClick = { material.id?.let { onAbrirMaterial(it) } }
                            )
                        }
                        if (materialesUnidad.isEmpty()) {
                            HorizontalDivider(color = GrisBorde)
                            Text(
                                if (esDocente) "Aún no hay materiales. Usa «Publicar material»." else "Aún no hay materiales en esta unidad",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }
}

@Composable
private fun FilaMaterial(material: Material, acento: Color, completado: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Blanco)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconoDestacado(iconoDeTipo(material.tipo), acento, 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(material.titulo, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            Text(material.tipo, style = MaterialTheme.typography.bodySmall, color = GrisTexto)
        }
        if (completado) {
            Icon(Icons.Default.CheckCircle, contentDescription = "Completado", tint = Verde, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisTexto)
    }
}
