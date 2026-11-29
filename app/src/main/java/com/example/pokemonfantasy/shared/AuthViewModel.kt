package com.example.pokemonfantasy.shared

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AuthUiState(
    val emailUsuario: String = "",
    val estaLogueado: Boolean = false,
    val mensajeError: String = ""
)

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val _estadoUI = MutableStateFlow(AuthUiState())
    val estadoUI = _estadoUI.asStateFlow()

    init {
        val usuarioActual = auth.currentUser
        if (usuarioActual != null) {
            _estadoUI.value = AuthUiState(
                emailUsuario = usuarioActual.email ?: "",
                estaLogueado = true
            )
        }
    }

    // 1. INICIAR SESIÓN (Login)
    fun iniciarSesion(email: String, contrasena: String, onExito: () -> Unit) {
        if (email.isBlank() || contrasena.isBlank()) {
            _estadoUI.value = _estadoUI.value.copy(mensajeError = "Rellena todos los campos")
            return
        }
        auth.signInWithEmailAndPassword(email.trim(), contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _estadoUI.value = AuthUiState(
                        emailUsuario = auth.currentUser?.email ?: "",
                        estaLogueado = true
                    )
                    onExito()
                } else {
                    _estadoUI.value = _estadoUI.value.copy(
                        mensajeError = task.exception?.localizedMessage ?: "Error al iniciar sesión"
                    )
                }
            }
    }

    // 2. DAR DE ALTA (Registro)
    fun registrarUsuario(email: String, contrasena: String, onExito: () -> Unit) {
        if (email.isBlank() || contrasena.isBlank()) {
            _estadoUI.value = _estadoUI.value.copy(mensajeError = "Rellena todos los campos")
            return
        }
        auth.createUserWithEmailAndPassword(email.trim(), contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _estadoUI.value = AuthUiState(
                        emailUsuario = auth.currentUser?.email ?: "",
                        estaLogueado = true
                    )
                    onExito()
                } else {
                    _estadoUI.value = _estadoUI.value.copy(
                        mensajeError = task.exception?.localizedMessage ?: "Error al registrarse"
                    )
                }
            }
    }

    // 3. RECUPERAR CONTRASEÑA
    fun enviarCorreoRecuperacion(email: String, onEnvio: () -> Unit) {
        if (email.isBlank()) {
            _estadoUI.value = _estadoUI.value.copy(mensajeError = "Introduce tu correo primero")
            return
        }
        auth.sendPasswordResetEmail(email.trim())
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _estadoUI.value = _estadoUI.value.copy(mensajeError = "Correo de recuperación enviado")
                    onEnvio()
                } else {
                    _estadoUI.value = _estadoUI.value.copy(
                        mensajeError = task.exception?.localizedMessage ?: "Error al enviar el correo"
                    )
                }
            }
    }

    fun cerrarSesion() {
        auth.signOut()
        _estadoUI.value = AuthUiState()
    }
}
