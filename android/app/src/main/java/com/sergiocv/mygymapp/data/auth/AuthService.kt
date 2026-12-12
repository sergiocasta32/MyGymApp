package com.sergiocv.mygymapp.data.auth

import android.content.Context
import kotlinx.coroutines.flow.Flow

/** La cuenta con sesión iniciada. */
data class AuthUser(val uid: String, val email: String)

/**
 * Lo único que la mayoría de pantallas necesitan saber de la sesión: el uid.
 * Las rutinas se guardan en users/{uid}/routines.
 */
interface UserSession {
    /** uid actual y cada cambio (entrar, salir); null = sin sesión. */
    val uid: Flow<String?>

    /** uid en este momento, o null si no hay sesión. */
    val currentUid: String?
}

/**
 * Entrar y salir con Google. Es una interfaz para que los ViewModel no dependan de
 * Firebase y se puedan probar con un doble falso.
 */
interface AuthService : UserSession {
    /** Usuario actual y cada cambio. Emite enseguida el estado inicial. */
    val currentUser: Flow<AuthUser?>

    /** Abre la ventana de Google y entra. Necesita el Context de una Activity. Lanza si falla. */
    suspend fun signIn(activityContext: Context)

    /** Cierra la sesión y olvida la cuenta elegida, para poder elegir otra. */
    suspend fun signOut(context: Context)
}
