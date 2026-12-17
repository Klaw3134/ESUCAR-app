package com.example.esucarapp.navegacion

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.esucarapp.data.Catalogo
import com.example.esucarapp.data.Roles
import com.example.esucarapp.data.local.MaterialDescargadoDao
import com.example.esucarapp.data.local.MaterialDescargadoEntity
import com.example.esucarapp.ui.componentes.MensajeNoEncontrado
import com.example.esucarapp.ui.pantallas.comun.LoginScreen
import com.example.esucarapp.ui.pantallas.comun.RegistroScreen
import com.example.esucarapp.ui.pantallas.docente.BandejaDocenteScreen
import com.example.esucarapp.ui.pantallas.docente.InicioDocenteScreen
import com.example.esucarapp.ui.pantallas.docente.PublicarMaterialScreen
import com.example.esucarapp.ui.pantallas.docente.ResponderConsultaScreen
import com.example.esucarapp.ui.pantallas.estudiante.*
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.AuthViewModel
import com.example.esucarapp.ui.viewmodels.ConsultaViewModel
import com.example.esucarapp.ui.viewmodels.MaterialViewModel
import com.example.esucarapp.ui.viewmodels.ProgresoViewModel

// Ítem de la barra inferior
data class ItemMenu(val ruta: String, val etiqueta: String, val icono: ImageVector)

val menuEstudiante = listOf(
    ItemMenu(Rutas.EST_INICIO, "Asignaturas", Icons.Default.GridView),
    ItemMenu(Rutas.EST_PROGRESO, "Progreso", Icons.AutoMirrored.Filled.TrendingUp),
    ItemMenu(Rutas.EST_CONSULTAS, "Consultas", Icons.Default.ChatBubbleOutline),
    ItemMenu(Rutas.EST_DESCARGAS, "Descargas", Icons.Default.DownloadForOffline)
)
val menuDocente = listOf(
    ItemMenu(Rutas.DOC_INICIO, "Asignaturas", Icons.Default.GridView),
    ItemMenu(Rutas.DOC_BANDEJA, "Consultas", Icons.Default.ChatBubbleOutline)
)

// Leen argumentos de la ruta, ej: "estudiante/material/5" -> 5
private fun NavBackStackEntry.idInt(nombre: String): Int =
    arguments?.getString(nombre)?.toIntOrNull() ?: 0

private fun NavBackStackEntry.idLong(nombre: String): Long =
    arguments?.getString(nombre)?.toLongOrNull() ?: 0L

/*
 * NAVEGACIÓN SEGURA:
 * 1) Sin token JWT no se entra a ninguna pantalla privada (RutaProtegida).
 * 2) Cada rol solo ve sus pantallas y su barra inferior.
 * 3) El token se envía en cada petición y Supabase (RLS) rechaza lo que no corresponde al rol.
 * 4) Cerrar sesión borra el token y todo el historial de navegación.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavegacion(dao: MaterialDescargadoDao) {
    val navController = rememberNavController()

    // ViewModels compartidos por todas las pantallas (como en AppProductos)
    val authViewModel: AuthViewModel = viewModel()
    val materialViewModel: MaterialViewModel = viewModel()
    val progresoViewModel: ProgresoViewModel = viewModel()
    val consultaViewModel: ConsultaViewModel = viewModel()

    val rol = authViewModel.rolSesion
    val conSesion = authViewModel.token != null

    // Se leen en el momento de mostrar cada pantalla (estado actual del AuthViewModel)
    fun esEstudiante() = authViewModel.token != null && authViewModel.rolSesion == Roles.ESTUDIANTE
    fun esDocente() = authViewModel.token != null && authViewModel.rolSesion == Roles.DOCENTE

    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route
    val itemsMenu = if (rol == Roles.DOCENTE) menuDocente else menuEstudiante
    val mostrarBarra = conSesion && itemsMenu.any { it.ruta == rutaActual }

    fun cerrarSesion() {
        authViewModel.cerrarSesion()
        navController.navigate(Rutas.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                BarraInferior(itemsMenu, rutaActual) { ruta ->
                    navController.navigate(ruta) {
                        popUpTo(itemsMenu.first().ruta) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.LOGIN,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ===================== COMUNES =====================
            composable(Rutas.LOGIN) {
                LoginScreen(
                    authViewModel = authViewModel,
                    onLoginExitoso = { rolUsuario ->
                        // Redirección según el rol que devolvió el backend
                        val destino = if (rolUsuario == Roles.DOCENTE) Rutas.DOC_INICIO else Rutas.EST_INICIO
                        navController.navigate(destino) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    },
                    onIrARegistro = { navController.navigate(Rutas.REGISTRO) },
                    onSinConexion = { navController.navigate(Rutas.EST_DESCARGAS) }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(authViewModel = authViewModel, onVolver = { navController.popBackStack() })
            }
            composable(Rutas.VISOR) { entrada ->
                RutaProtegida(authViewModel.token != null, onDenegado = { cerrarSesion() }) {
                    val material = materialViewModel.buscarMaterial(entrada.idLong("materialId"))
                    if (material == null) {
                        MensajeNoEncontrado("Material no encontrado")
                    } else {
                        VisorMaterialScreen(
                            titulo = material.titulo,
                            subtitulo = "${Catalogo.nombreAsignatura(material.asignaturaId)} · Unidad ${material.unidad}",
                            tipo = material.tipo,
                            contenido = material.contenido,
                            sinConexion = false,
                            onVolver = { navController.popBackStack() },
                            imagenUrl = material.imagenUrl
                        )
                    }
                }
            }
            composable(Rutas.VISOR_OFFLINE) { entrada ->
                RutaProtegida(authViewModel.token != null || authViewModel.modoSinConexion, onDenegado = { cerrarSesion() }) {
                    // Lee el material desde Room (no necesita internet)
                    val descargaId = entrada.idInt("descargaId")
                    var descargado by remember { mutableStateOf<MaterialDescargadoEntity?>(null) }
                    LaunchedEffect(descargaId) {
                        descargado = dao.buscarPorId(descargaId)
                    }
                    descargado?.let { material ->
                        VisorMaterialScreen(
                            titulo = material.titulo,
                            subtitulo = "${Catalogo.nombreAsignatura(material.asignaturaId)} · Unidad ${material.unidad}",
                            tipo = material.tipo,
                            contenido = material.contenido,
                            sinConexion = true,
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }
            }

            // ===================== ESTUDIANTE =====================
            composable(Rutas.EST_INICIO) {
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    InicioEstudianteScreen(
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        materialViewModel = materialViewModel,
                        progresoViewModel = progresoViewModel,
                        onAbrirAsignatura = { id -> navController.navigate(Rutas.estAsignatura(id)) },
                        onIrDescargas = { navController.navigate(Rutas.EST_DESCARGAS) },
                        onCerrarSesion = { cerrarSesion() }
                    )
                }
            }
            composable(Rutas.EST_ASIGNATURA) { entrada ->
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    AsignaturaScreen(
                        asignaturaId = entrada.idInt("asignaturaId"),
                        esDocente = false,
                        materialViewModel = materialViewModel,
                        progresoViewModel = progresoViewModel,
                        onVolver = { navController.popBackStack() },
                        onAbrirMaterial = { id -> navController.navigate(Rutas.estMaterial(id)) }
                    )
                }
            }
            composable(Rutas.EST_MATERIAL) { entrada ->
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    MaterialScreen(
                        materialId = entrada.idLong("materialId"),
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        materialViewModel = materialViewModel,
                        progresoViewModel = progresoViewModel,
                        consultaViewModel = consultaViewModel,
                        dao = dao,
                        onVolver = { navController.popBackStack() },
                        onVer = { id -> navController.navigate(Rutas.visor(id)) }
                    )
                }
            }
            composable(Rutas.EST_PROGRESO) {
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    ProgresoScreen(
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        materialViewModel = materialViewModel,
                        progresoViewModel = progresoViewModel,
                        onAbrirMaterial = { id -> navController.navigate(Rutas.estMaterial(id)) }
                    )
                }
            }
            composable(Rutas.EST_CONSULTAS) {
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    MisConsultasScreen(
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        consultaViewModel = consultaViewModel,
                        onAbrirConsulta = { id -> navController.navigate(Rutas.estDetalleConsulta(id)) }
                    )
                }
            }
            composable(Rutas.EST_DETALLE_CONSULTA) { entrada ->
                RutaProtegida(esEstudiante(), onDenegado = { cerrarSesion() }) {
                    DetalleConsultaScreen(
                        consultaId = entrada.idLong("consultaId"),
                        consultaViewModel = consultaViewModel,
                        materialViewModel = materialViewModel,
                        onVolver = { navController.popBackStack() },
                        onAbrirMaterial = { id -> navController.navigate(Rutas.estMaterial(id)) }
                    )
                }
            }
            composable(Rutas.EST_DESCARGAS) {
                // Se permite con sesión de estudiante o en "modo sin conexión"
                RutaProtegida(esEstudiante() || authViewModel.modoSinConexion, onDenegado = { cerrarSesion() }) {
                    DescargasScreen(
                        usuario = authViewModel.usuarioSesion,
                        sinConexion = authViewModel.token == null,
                        dao = dao,
                        onAbrir = { id -> navController.navigate(Rutas.visorOffline(id)) },
                        onSalir = { cerrarSesion() }
                    )
                }
            }

            // ===================== DOCENTE =====================
            composable(Rutas.DOC_INICIO) {
                RutaProtegida(esDocente(), onDenegado = { cerrarSesion() }) {
                    InicioDocenteScreen(
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        materialViewModel = materialViewModel,
                        consultaViewModel = consultaViewModel,
                        onAbrirAsignatura = { id -> navController.navigate(Rutas.docAsignatura(id)) },
                        onCerrarSesion = { cerrarSesion() }
                    )
                }
            }
            composable(Rutas.DOC_ASIGNATURA) { entrada ->
                val asignaturaId = entrada.idInt("asignaturaId")
                RutaProtegida(esDocente(), onDenegado = { cerrarSesion() }) {
                    AsignaturaScreen(
                        asignaturaId = asignaturaId,
                        esDocente = true,
                        materialViewModel = materialViewModel,
                        progresoViewModel = progresoViewModel,
                        onVolver = { navController.popBackStack() },
                        onAbrirMaterial = { id -> navController.navigate(Rutas.visor(id)) },
                        onPublicar = { navController.navigate(Rutas.docPublicar(asignaturaId)) }
                    )
                }
            }
            composable(Rutas.DOC_PUBLICAR) { entrada ->
                RutaProtegida(esDocente(), onDenegado = { cerrarSesion() }) {
                    PublicarMaterialScreen(
                        asignaturaId = entrada.idInt("asignaturaId"),
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        materialViewModel = materialViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
            composable(Rutas.DOC_BANDEJA) {
                RutaProtegida(esDocente(), onDenegado = { cerrarSesion() }) {
                    BandejaDocenteScreen(
                        usuario = authViewModel.usuarioSesion,
                        token = authViewModel.token ?: "",
                        consultaViewModel = consultaViewModel,
                        onAbrirConsulta = { id -> navController.navigate(Rutas.docResponder(id)) },
                        onCerrarSesion = { cerrarSesion() }
                    )
                }
            }
            composable(Rutas.DOC_RESPONDER) { entrada ->
                RutaProtegida(esDocente(), onDenegado = { cerrarSesion() }) {
                    ResponderConsultaScreen(
                        consultaId = entrada.idLong("consultaId"),
                        token = authViewModel.token ?: "",
                        consultaViewModel = consultaViewModel,
                        materialViewModel = materialViewModel,
                        onVolver = { navController.popBackStack() },
                        onAbrirMaterial = { id -> navController.navigate(Rutas.visor(id)) }
                    )
                }
            }
        }
    }
}

// Muestra la pantalla solo si está permitido; si no, cierra sesión y vuelve al login
@Composable
fun RutaProtegida(permitido: Boolean, onDenegado: () -> Unit, contenido: @Composable () -> Unit) {
    if (permitido) {
        contenido()
    } else {
        LaunchedEffect(Unit) { onDenegado() }
    }
}

@Composable
fun BarraInferior(items: List<ItemMenu>, rutaActual: String?, onNavegar: (String) -> Unit) {
    NavigationBar(containerColor = Blanco) {
        items.forEach { item ->
            NavigationBarItem(
                selected = rutaActual == item.ruta,
                onClick = { onNavegar(item.ruta) },
                icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                label = { Text(item.etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Verde,
                    selectedTextColor = Verde,
                    indicatorColor = VerdeClaro,
                    unselectedIconColor = Verde,
                    unselectedTextColor = GrisTexto
                )
            )
        }
    }
}
