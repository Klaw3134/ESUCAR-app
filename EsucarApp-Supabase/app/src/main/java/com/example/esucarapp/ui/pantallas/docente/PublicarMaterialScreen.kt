package com.example.esucarapp.ui.pantallas.docente

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.ui.componentes.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import coil.compose.AsyncImage

/*
 * El DOCENTE carga material a una unidad: POST rest/v1/materiales (Supabase).
 * Mismo patrón que CreateProductScreen de AppProductos.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublicarMaterialScreen(
    asignaturaId: Int,
    usuario: String,
    token: String,
    materialViewModel: MaterialViewModel,
    onVolver: () -> Unit
) {
    val asignatura = Catalogo.buscarAsignatura(asignaturaId)
    if (asignatura == null) {
        MensajeNoEncontrado("Asignatura no encontrada")
        return
    }
    val context = LocalContext.current
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = VerdeClaro,
        selectedLabelColor = VerdeOscuro
    )

    Scaffold(topBar = { BarraSuperior("Publicar material", onVolver = onVolver) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TituloPantalla(asignatura.nombre, "${asignatura.codigo} · Nuevo recurso de estudio")

            OutlinedTextField(
                value = materialViewModel.titulo,
                onValueChange = { materialViewModel.titulo = it; materialViewModel.errorMessage = null },
                label = { Text("Título del recurso") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Unidad temática", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            asignatura.unidades.forEach { u ->
                FilterChip(
                    selected = materialViewModel.unidad == u.numero,
                    onClick = { materialViewModel.unidad = u.numero },
                    label = { Text("Unidad ${u.numero}: ${u.titulo}") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = chipColors
                )
            }

            Text("Tipo de material", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Catalogo.tiposMaterial.forEach { t ->
                    FilterChip(
                        selected = materialViewModel.tipo == t,
                        onClick = { materialViewModel.tipo = t },
                        label = { Text(t) },
                        leadingIcon = { Icon(iconoDeTipo(t), contentDescription = null, modifier = Modifier.size(18.dp)) },
                        colors = chipColors
                    )
                }
            }

            OutlinedTextField(
                value = materialViewModel.descripcion,
                onValueChange = { materialViewModel.descripcion = it },
                label = { Text("Descripción breve (opcional)") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            // Imagen de apoyo (opcional): misma idea que "URL de la Imagen" de AgregarProductoDialog
            OutlinedTextField(
                value = materialViewModel.imagenUrl,
                onValueChange = { materialViewModel.imagenUrl = it },
                label = { Text("URL de imagen de apoyo (opcional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (materialViewModel.imagenUrl.isNotBlank()) {
                // Vista previa con Coil
                AsyncImage(
                    model = materialViewModel.imagenUrl.trim(),
                    contentDescription = "Vista previa",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            OutlinedTextField(
                value = materialViewModel.contenido,
                onValueChange = { materialViewModel.contenido = it; materialViewModel.errorMessage = null },
                label = { Text("Contenido del material") },
                minLines = 6,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                "Deja una línea en blanco entre párrafos: cada párrafo será una página del visor.",
                style = MaterialTheme.typography.bodySmall,
                color = GrisTexto
            )

            materialViewModel.errorMessage?.let { error -> MensajeError(error) }

            if (materialViewModel.isLoading) {
                CircularProgressIndicator(color = Verde)
            } else {
                Button(
                    onClick = {
                        materialViewModel.publicarMaterial(token, asignatura.id, usuario) {
                            Toast.makeText(context, "Material publicado en la Unidad", Toast.LENGTH_SHORT).show()
                            onVolver()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Publicar material")
                }
            }
        }
    }
}
