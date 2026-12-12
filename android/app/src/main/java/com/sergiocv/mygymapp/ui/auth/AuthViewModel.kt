package com.sergiocv.mygymapp.ui.auth

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sergiocv.mygymapp.MyGymApplication
import com.sergiocv.mygymapp.data.auth.AuthService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Estado de la sesión para toda la app. Nunca guarda un Context: lo recibe en cada
 * llamada y se lo pasa al servicio (guardarlo aquí sería una fuga de memoria al girar).
 */
class AuthViewModel(private val auth: AuthService) : ViewModel() {

    /** Mensaje del último intento fallido de entrar (null = ninguno). */
    private val signInError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AuthUiState> =
        combine(auth.currentUser, signInError, ::authUiStateOf).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthUiState.Loading,
        )

    fun signIn(activityContext: Context) {
        signInError.value = null
        viewModelScope.launch {
            try {
                auth.signIn(activityContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Sign-in failed", e)
                signInError.value = signInErrorMessage(e)
            }
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            try {
                auth.signOut(context)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // La sesión de Firebase ya está cerrada; solo falló olvidar la cuenta elegida.
                Log.w(TAG, "Clearing credential state failed", e)
            }
        }
    }

    companion object {
        private const val TAG = "AuthViewModel"

        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as MyGymApplication).container
                AuthViewModel(container.authService)
            }
        }
    }
}
