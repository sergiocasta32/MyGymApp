package com.sergiocv.mygymapp.ui.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.sergiocv.mygymapp.data.auth.AuthUser

/** Qué pantalla toca según la sesión. */
sealed interface AuthUiState {
    /** Aún no se sabe si hay sesión (el primer instante al abrir la app). */
    data object Loading : AuthUiState

    /** Sin sesión: pantalla de login, con el error del último intento si lo hubo. */
    data class SignedOut(val error: String? = null) : AuthUiState

    data class SignedIn(val user: AuthUser) : AuthUiState
}

/** Con usuario se entra a la app (un error viejo ya no importa); sin usuario, login. */
fun authUiStateOf(user: AuthUser?, error: String?): AuthUiState =
    if (user != null) AuthUiState.SignedIn(user) else AuthUiState.SignedOut(error)

/** Mensaje para un fallo al entrar; null si no hay que enseñar nada (se cerró la ventana). */
fun signInErrorMessage(error: Throwable): String? = when (error) {
    is GetCredentialCancellationException -> null
    is NoCredentialException -> "No hay ninguna cuenta de Google en el móvil"
    else -> "No se ha podido iniciar sesión"
}
