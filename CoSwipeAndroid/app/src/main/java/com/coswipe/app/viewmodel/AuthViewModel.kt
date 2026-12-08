package com.coswipe.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coswipe.app.data.remote.FirebaseService
import com.coswipe.app.data.repository.FirebaseAuthRepository
import com.coswipe.app.domain.AuthError
import com.coswipe.app.domain.AuthException
import com.coswipe.app.domain.AuthRepository
import com.coswipe.app.domain.Usuario
import com.coswipe.app.domain.ValidadorUsuario
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la pantalla de cuenta.
 * modoRegistro = true  -> el usuario está creando una cuenta
 * modoRegistro = false -> el usuario está iniciando sesión
 */
data class AuthUiState(
    val nick: String = "",
    val password: String = "",
    val modoRegistro: Boolean = true,
    val cargando: Boolean = false,
    val error: AuthError? = null,
    val usuario: Usuario? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    // Repositorio de Firebase (será null si Firebase no está configurado)
    private var repo: AuthRepository? = null

    // Estado que observa la pantalla
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    init {
        val service = FirebaseService.from(application)
        if (service != null) {
            repo = FirebaseAuthRepository(service)
        }
        comprobarSesion()
    }

    /** Al abrir la pantalla, mira si el usuario ya tenía sesión iniciada. */
    private fun comprobarSesion() {
        viewModelScope.launch {
            val r = repo
            if (r != null) {
                try {
                    val actual = r.usuarioActual()
                    if (actual != null) {
                        _state.value = _state.value.copy(usuario = actual)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Si falla, simplemente seguimos como invitado
                }
            }
        }
    }

    /** Se llama cada vez que el usuario escribe en el campo Nick. */
    fun setNick(valor: String) {
        _state.value = _state.value.copy(nick = valor, error = null)
    }

    /** Se llama cada vez que el usuario escribe en el campo Contraseña. */
    fun setPassword(valor: String) {
        _state.value = _state.value.copy(password = valor, error = null)
    }

    /** Cambia entre "Crear cuenta" e "Iniciar sesión". */
    fun cambiarModo() {
        val actual = _state.value
        _state.value = actual.copy(modoRegistro = !actual.modoRegistro, error = null)
    }

    /** Guarda un error en el estado para que la pantalla lo muestre. */
    private fun mostrarError(error: AuthError) {
        _state.value = _state.value.copy(cargando = false, error = error)
    }

    /** Botón principal: registra o inicia sesión. */
    fun enviar() {
        val s = _state.value
        val r = repo

        // 1. Comprobaciones en el móvil (antes de llamar a Firebase)
        if (r == null) {
            mostrarError(AuthError.SIN_FIREBASE)
            return
        }
        if (!ValidadorUsuario.nickValido(s.nick)) {
            mostrarError(AuthError.NICK_INVALIDO)
            return
        }
        if (s.modoRegistro) {
            if (!ValidadorUsuario.passwordValida(s.password)) {
                mostrarError(AuthError.PASSWORD_DEBIL)
                return
            }
        } else {
            if (s.password.isEmpty()) {
                mostrarError(AuthError.CREDENCIALES)
                return
            }
        }

        // 2. Llamada a Firebase (en segundo plano)
        viewModelScope.launch {
            _state.value = s.copy(cargando = true, error = null)
            try {
                val usuario: Usuario
                if (s.modoRegistro) {
                    usuario = r.registrar(s.nick, s.password)
                } else {
                    usuario = r.iniciarSesion(s.nick, s.password)
                }
                _state.value = _state.value.copy(cargando = false, usuario = usuario, password = "")
            } catch (e: AuthException) {
                mostrarError(e.error)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarError(AuthError.DESCONOCIDO)
            }
        }
    }

    /** Cierra la sesión: el usuario vuelve a ser invitado. */
    fun cerrarSesion() {
        val r = repo
        if (r != null) {
            r.cerrarSesion()
        }
        _state.value = AuthUiState(modoRegistro = false)
    }
}