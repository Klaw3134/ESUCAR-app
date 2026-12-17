package com.example.esucarapp.ui.pantallas.comun

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.esucarapp.ui.componentes.BarraSuperior
import com.example.esucarapp.ui.componentes.MensajeError
import com.example.esucarapp.ui.componentes.TituloPantalla
import com.example.esucarapp.ui.theme.GrisTexto
import com.example.esucarapp.ui.theme.Verde
import com.example.esucarapp.ui.viewmodels.AuthViewModel

/*
 * REGISTRO en Supabase Auth (POST auth/v1/signup).
 * Supabase guarda la contraseña encriptada; el rol queda en la tabla profiles.
 */
@Composable
fun RegistroScreen(authViewModel: AuthViewModel, onVolver: () -> Unit) {
    val context = LocalContext.current

    Scaffold(topBar = { BarraSuperior("Crear cuenta", onVolver = onVolver) }) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TituloPantalla("Registro de usuario", "Crea tu cuenta para acceder al repositorio ESUCAR.")
            Spacer(Modifier.height(4.dp))

            OutlinedTextField(
                value = authViewModel.username,
                onValueChange = { authViewModel.username = it; authViewModel.errorMessage = null },
                label = { Text("Nombre de usuario") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.password,
                onValueChange = { authViewModel.password = it; authViewModel.errorMessage = null },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = authViewModel.confirmar,
                onValueChange = { authViewModel.confirmar = it; authViewModel.errorMessage = null },
                label = { Text("Confirmar contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tipo de usuario", style = MaterialTheme.typography.labelLarge)
            SelectorRol(authViewModel.rolRegistro) { authViewModel.rolRegistro = it }

            authViewModel.errorMessage?.let { error -> MensajeError(error) }

            if (authViewModel.isLoading) {
                CircularProgressIndicator(color = Verde)
            } else {
                Button(
                    onClick = {
                        authViewModel.registrar {
                            Toast.makeText(context, "Usuario registrado. Ahora inicia sesión.", Toast.LENGTH_LONG).show()
                            onVolver()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Registrarme")
                }
            }

            Text(
                "Tu cuenta se guarda en Supabase Auth. La contraseña debe tener al menos 6 caracteres.",
                style = MaterialTheme.typography.bodySmall,
                color = GrisTexto
            )
        }
    }
}
