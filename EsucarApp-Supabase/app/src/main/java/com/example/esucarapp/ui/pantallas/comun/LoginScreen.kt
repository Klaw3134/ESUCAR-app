package com.example.esucarapp.ui.pantallas.comun

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.esucarapp.ui.componentes.MensajeError
import com.example.esucarapp.ui.theme.*
import com.example.esucarapp.ui.viewmodels.AuthViewModel

/*
 * LOGIN con Supabase Auth (POST auth/v1/token).
 * Supabase entrega el token; el rol se lee de la tabla profiles y se redirige según el rol.
 * Los campos viven en el AuthViewModel (como en AppProductos).
 */
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginExitoso: (String) -> Unit,
    onIrARegistro: () -> Unit,
    onSinConexion: () -> Unit
) {
    var verContrasena by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
    ) {
        // Fondo superior con degradado institucional
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(Brush.verticalGradient(listOf(Verde, VerdeProfundo)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(40.dp))
            // Logo
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Blanco),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = Verde, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(12.dp))
            Text("ESUCAR", style = MaterialTheme.typography.headlineMedium, color = Blanco)
            Text(
                "Escuela de Suboficiales de Carabineros",
                style = MaterialTheme.typography.bodyMedium,
                color = Blanco.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))

            // Tarjeta del formulario
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(Blanco)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Iniciar sesión", style = MaterialTheme.typography.titleLarge)
                Text("Accede al repositorio de material de estudio.", style = MaterialTheme.typography.bodySmall, color = GrisTexto)

                OutlinedTextField(
                    value = authViewModel.username,
                    onValueChange = { authViewModel.username = it; authViewModel.errorMessage = null },
                    label = { Text("Usuario") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = authViewModel.password,
                    onValueChange = { authViewModel.password = it; authViewModel.errorMessage = null },
                    label = { Text("Contraseña") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    visualTransformation = if (verContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { verContrasena = !verContrasena }) {
                            Icon(
                                if (verContrasena) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Mostrar contraseña"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                authViewModel.errorMessage?.let { error -> MensajeError(error) }

                Button(
                    onClick = { authViewModel.login(onSuccess = onLoginExitoso) },
                    enabled = !authViewModel.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (authViewModel.isLoading) {
                        CircularProgressIndicator(color = Blanco, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                    } else {
                        Text("Ingresar", fontWeight = FontWeight.SemiBold)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("¿No tienes cuenta?", style = MaterialTheme.typography.bodyMedium, color = GrisTexto)
                    TextButton(onClick = {
                        authViewModel.errorMessage = null
                        onIrARegistro()
                    }) {
                        Text("Regístrate", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Acceso sin conexión (solo materiales descargados)
            OutlinedButton(
                onClick = { authViewModel.entrarSinConexion(onSuccess = onSinConexion) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Ver material descargado (sin conexión)")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Escribe tu usuario y toca el botón para revisar tus descargas sin internet.",
                style = MaterialTheme.typography.bodySmall,
                color = GrisTexto,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
