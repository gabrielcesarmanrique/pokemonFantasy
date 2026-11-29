package com.example.pokemonfantasy.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pokemonfantasy.shared.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginExito: () -> Unit
) {
    val context = LocalContext.current
    val estado by authViewModel.estadoUI.collectAsState()

    var email by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    LaunchedEffect(estado.mensajeError) {
        if (estado.mensajeError.isNotBlank()) {
            Toast.makeText(context, estado.mensajeError, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Entrenadores Pokémon") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "Inicia sesión para gestionar tus Pokémon", style = MaterialTheme.typography.bodyLarge)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = contrasena,
                onValueChange = { contrasena = it },
                label = { Text("Contraseña") },
                visualTransformation = PasswordVisualTransformation(), // Oculta los caracteres
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = { authViewModel.iniciarSesion(email, contrasena, onLoginExito) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar Sesión")
            }

            Button(
                onClick = { authViewModel.registrarUsuario(email, contrasena, onLoginExito) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Registrarse / Dar de alta")
            }

            TextButton(
                onClick = {
                    authViewModel.enviarCorreoRecuperacion(email) {
                        Toast.makeText(context, "Revisa tu bandeja de entrada", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("¿Olvidaste tu contraseña? Enviar correo")
            }
        }
    }
}
