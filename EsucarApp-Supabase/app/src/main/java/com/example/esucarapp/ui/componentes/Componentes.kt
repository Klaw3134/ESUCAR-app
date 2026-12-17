package com.example.esucarapp.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.esucarapp.data.Consulta
import com.example.esucarapp.data.Material
import com.example.esucarapp.ui.theme.*

// ================== Íconos y colores (Map, Guía 3) ==================

// Tipo de material -> ícono
val iconoPorTipo: Map<String, ImageVector> = mapOf(
    "Guía" to Icons.Default.Description,
    "Lectura" to Icons.Default.Book,
    "Presentación" to Icons.Default.Slideshow,
    "Video" to Icons.Default.PlayCircle
)

fun iconoDeTipo(tipo: String): ImageVector = iconoPorTipo[tipo] ?: Icons.Default.Description

// Asignatura (id) -> ícono y color de acento
val iconoPorAsignatura: Map<Int, ImageVector> = mapOf(
    1 to Icons.Default.Gavel,
    2 to Icons.Default.LocalPolice,
    3 to Icons.Default.SportsMma,
    4 to Icons.Default.VerifiedUser
)

val colorPorAsignatura: Map<Int, Color> = mapOf(
    1 to AcentoDerecho,
    2 to AcentoProcedimientos,
    3 to AcentoDefensa,
    4 to AcentoEtica
)

fun iconoAsignatura(id: Int): ImageVector = iconoPorAsignatura[id] ?: Icons.Default.Book
fun colorAsignatura(id: Int): Color = colorPorAsignatura[id] ?: Verde

// ================== Barra superior ==================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    onVolver: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                titulo,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onVolver != null) {
                IconButton(onClick = onVolver) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = FondoApp)
    )
}

// Botón de perfil con menú para cerrar sesión
@Composable
fun IconoPerfil(nombre: String, rol: String, onCerrarSesion: () -> Unit, claro: Boolean = false) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { abierto = true },
            modifier = Modifier
                .size(44.dp)
                .background(if (claro) Blanco.copy(alpha = 0.2f) else VerdeClaro, CircleShape)
        ) {
            Icon(Icons.Default.Person, contentDescription = "Perfil", tint = if (claro) Blanco else Verde)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Text(nombre, fontWeight = FontWeight.Bold)
                Text(rol, style = MaterialTheme.typography.bodySmall, color = GrisTexto)
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text("Cerrar sesión") },
                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                onClick = {
                    abierto = false
                    onCerrarSesion()
                }
            )
        }
    }
}

// ================== Encabezado con degradado ==================

/*
 * Banner verde con degradado para el inicio de cada rol.
 * "contenido" permite agregar cosas abajo (ej. barra de avance).
 */
@Composable
fun EncabezadoPrincipal(
    titulo: String,
    subtitulo: String,
    modifier: Modifier = Modifier,
    acciones: @Composable () -> Unit = {},
    contenido: @Composable ColumnScope.() -> Unit = {}
) {
    val forma = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, forma)
            .clip(forma)
            .background(Brush.linearGradient(listOf(Verde, VerdeProfundo)))
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = Blanco.copy(alpha = 0.8f))
                Text(titulo, style = MaterialTheme.typography.headlineSmall, color = Blanco)
            }
            acciones()
        }
        contenido()
    }
}

// ================== Tarjetas ==================

// Tarjeta blanca con sombra suave (se usa en casi todas las pantallas)
@Composable
fun TarjetaContorno(
    modifier: Modifier = Modifier,
    colorBorde: Color = GrisBorde,
    colorFondo: Color = Blanco,
    elevacion: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(16.dp)
    var m = modifier
        .fillMaxWidth()
        .shadow(elevacion, forma)
        .clip(forma)
        .background(colorFondo)
        .border(1.dp, colorBorde, forma)
    if (onClick != null) {
        m = m.clickable { onClick() }
    }
    Column(modifier = m.padding(16.dp), content = contenido)
}

// Ícono dentro de un cuadrado redondeado con color suave
@Composable
fun IconoDestacado(icono: ImageVector, color: Color, tamano: Dp = 44.dp) {
    Box(
        modifier = Modifier
            .size(tamano)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size(tamano / 2))
    }
}

@Composable
fun TituloPantalla(titulo: String, subtitulo: String? = null) {
    Column {
        Text(titulo, style = MaterialTheme.typography.headlineSmall)
        if (subtitulo != null) {
            Spacer(Modifier.height(4.dp))
            Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = GrisTexto)
        }
    }
}

@Composable
fun EncabezadoSeccion(titulo: String, detalle: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (detalle != null) {
            Text(detalle, style = MaterialTheme.typography.bodySmall, color = GrisTexto)
        }
    }
}

// Etiqueta "Pendiente" / "Respondida"
@Composable
fun ChipEstado(respondida: Boolean) {
    val fondo = if (respondida) VerdeClaro else Dorado.copy(alpha = 0.18f)
    val color = if (respondida) VerdeOscuro else Color(0xFF7A5A00)
    Surface(shape = RoundedCornerShape(50), color = fondo) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (respondida) Icons.Default.Check else Icons.Default.Schedule,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                if (respondida) "Respondida" else "Pendiente",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}

// Tarjeta de consulta para listas (estudiante y docente)
@Composable
fun TarjetaConsulta(consulta: Consulta, encabezado: String, onClick: () -> Unit) {
    TarjetaContorno(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoDestacado(iconoAsignatura(consulta.asignaturaId), colorAsignatura(consulta.asignaturaId), 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(encabezado, style = MaterialTheme.typography.labelLarge, color = GrisTexto)
                Text(
                    consulta.asunto,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisTexto)
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                consulta.fecha,
                style = MaterialTheme.typography.bodySmall,
                color = GrisTexto,
                modifier = Modifier.weight(1f)
            )
            ChipEstado(consulta.respondida)
        }
    }
}

// Tarjeta "Material relacionado"
@Composable
fun TarjetaMaterialRelacionado(material: Material, nombreAsignatura: String, onClick: () -> Unit) {
    TarjetaContorno(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconoDestacado(iconoDeTipo(material.tipo), colorAsignatura(material.asignaturaId), 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(material.titulo, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(
                    "$nombreAsignatura · ${material.tipo}",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisTexto)
        }
    }
}

// Fila con barra de progreso
@Composable
fun FilaProgreso(nombre: String, progreso: Float, color: Color = Verde) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(nombre, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text("${(progreso * 100).toInt()}%", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = color)
        }
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { progreso },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

// Estado vacío con ícono (listas sin datos)
@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, texto: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(VerdeClaro),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, contentDescription = null, tint = Verde, modifier = Modifier.size(36.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(titulo, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(4.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = GrisTexto, textAlign = TextAlign.Center)
    }
}

// Mensaje de error con estilo (ej. sin conexión)
@Composable
fun MensajeError(texto: String, accion: (@Composable () -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(RojoError.copy(alpha = 0.08f))
            .padding(14.dp)
    ) {
        Text(texto, color = RojoError, style = MaterialTheme.typography.bodyMedium)
        if (accion != null) accion()
    }
}

// Mensaje cuando no se encuentra un dato (id inválido)
@Composable
fun MensajeNoEncontrado(texto: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EstadoVacio(Icons.Default.SearchOff, texto, "Vuelve atrás e intenta nuevamente.")
    }
}
