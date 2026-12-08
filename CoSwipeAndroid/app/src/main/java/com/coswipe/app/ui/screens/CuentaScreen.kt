package com.coswipe.app.ui.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.coswipe.app.domain.AuthError
import com.coswipe.app.ui.components.Page
import com.coswipe.app.ui.components.ScrollBody
import com.coswipe.app.ui.tr
import com.coswipe.app.viewmodel.AuthUiState
import com.coswipe.app.viewmodel.AuthViewModel

/** Pantalla de cuenta: decide si mostrar el formulario o la sesión iniciada. */
@Composable
fun CuentaScreen(vm: AuthViewModel, onVolver: () -> Unit) {
    val s = vm.state.collectAsState().value

    Page(tr("Cuenta", "Account"), onExit = onVolver) { padding ->
        ContenidoCuenta(padding, s, vm, onVolver)
    }
}

@Composable
private fun ContenidoCuenta(padding: PaddingValues, s: AuthUiState, vm: AuthViewModel, onVolver: () -> Unit) {
    ScrollBody(padding) {
        if (s.usuario != null) {
            SesionIniciada(s.usuario.nick, vm, onVolver)
        } else {
            Formulario(s, vm)
        }
    }
}

/** Lo que se ve cuando el usuario ya ha iniciado sesión. */
@Composable
private fun SesionIniciada(nick: String, vm: AuthViewModel, onVolver: () -> Unit) {
    Text(tr("Sesión iniciada como ", "Signed in as ") + nick, style = MaterialTheme.typography.headlineSmall)

    OutlinedButton(onClick = vm::cerrarSesion, modifier = Modifier.fillMaxWidth()) {
        Text(tr("Cerrar sesión", "Sign out"))
    }
    Button(onClick = onVolver, modifier = Modifier.fillMaxWidth()) {
        Text(tr("Volver", "Back"))
    }
}

/** Formulario de registro / inicio de sesión. */
@Composable
private fun Formulario(s: AuthUiState, vm: AuthViewModel) {
    // Título
    if (s.modoRegistro) {
        Text(tr("Crear cuenta", "Create account"), style = MaterialTheme.typography.headlineSmall)
    } else {
        Text(tr("Iniciar sesión", "Sign in"), style = MaterialTheme.typography.headlineSmall)
    }
    Text(tr("Es opcional: puedes seguir usando CoSwipe como invitado.", "Optional: you can keep using CoSwipe as a guest."))

    // Campo Nick
    OutlinedTextField(
        value = s.nick,
        onValueChange = vm::setNick,
        label = { Text("Nick") },
        singleLine = true,
        enabled = !s.cargando,
        modifier = Modifier.fillMaxWidth()
    )

    // Campo Contraseña (se muestra con puntos)
    OutlinedTextField(
        value = s.password,
        onValueChange = vm::setPassword,
        label = { Text(tr("Contraseña", "Password")) },
        singleLine = true,
        enabled = !s.cargando,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )

    // Mensaje de error (solo si hay)
    if (s.error != null) {
        Text(mensajeError(s.error), color = MaterialTheme.colorScheme.error)
    }

    // Botón principal
    Button(onClick = vm::enviar, enabled = !s.cargando, modifier = Modifier.fillMaxWidth()) {
        if (s.cargando) {
            Text(tr("Cargando...", "Loading..."))
        } else if (s.modoRegistro) {
            Text(tr("Registrarme", "Sign up"))
        } else {
            Text(tr("Entrar", "Sign in"))
        }
    }

    // Botón para cambiar de modo
    TextButton(onClick = vm::cambiarModo, enabled = !s.cargando) {
        if (s.modoRegistro) {
            Text(tr("¿Ya tienes cuenta? Inicia sesión", "Already have an account? Sign in"))
        } else {
            Text(tr("¿No tienes cuenta? Regístrate", "No account? Sign up"))
        }
    }
}

/** Devuelve el texto de cada error en el idioma actual. */
@Composable
private fun mensajeError(error: AuthError): String {
    if (error == AuthError.NICK_INVALIDO) {
        return tr("El nick debe tener 3-20 caracteres: letras, números o _", "Nickname must be 3-20 characters: letters, numbers or _")
    }
    if (error == AuthError.PASSWORD_DEBIL) {
        return tr("La contraseña debe tener mínimo 8 caracteres, con letras y números", "Password must have at least 8 characters, letters and numbers")
    }
    if (error == AuthError.NICK_EN_USO) {
        return tr("Ese nick ya está en uso", "That nickname is already taken")
    }
    if (error == AuthError.CREDENCIALES) {
        return tr("Nick o contraseña incorrectos", "Wrong nickname or password")
    }
    if (error == AuthError.SIN_CONEXION) {
        return tr("Sin conexión. Inténtalo de nuevo", "No connection. Try again")
    }
    if (error == AuthError.SIN_FIREBASE) {
        return tr("Firebase no está configurado", "Firebase is not configured")
    }
    return tr("No se pudo completar. Inténtalo de nuevo", "Could not complete. Try again")
}