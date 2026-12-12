package com.sergiocv.mygymapp.data.auth

import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

/**
 * Sesión de Firebase Auth con la cuenta de Google del móvil, mediante Credential Manager.
 *
 * @param webClientId id del cliente web de OAuth; lo genera el plugin google-services a partir
 *   de google-services.json (R.string.default_web_client_id).
 */
class AuthRepository(
    private val auth: FirebaseAuth,
    private val webClientId: String,
) : AuthService {

    /**
     * callbackFlow convierte el listener de Firebase (un "callback") en un Flow.
     * Firebase lo llama nada más registrarlo, así que el primer valor llega enseguida;
     * awaitClose quita el listener cuando nadie recoge el Flow.
     */
    override val currentUser: Flow<AuthUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser?.let { AuthUser(uid = it.uid, email = it.email.orEmpty()) })
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    override val uid: Flow<String?> = currentUser.map { it?.uid }

    override val currentUid: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(activityContext: Context) {
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(webClientId).build())
            .build()
        // La ventana de Google se dibuja encima de la Activity: por eso hace falta su Context.
        val credential = CredentialManager.create(activityContext)
            .getCredential(activityContext, request)
            .credential

        check(
            credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL,
        ) { "Unexpected credential type: ${credential.type}" }

        // Google devuelve un "token de identidad"; Firebase lo cambia por una sesión propia.
        val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
        auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
    }

    override suspend fun signOut(context: Context) {
        auth.signOut()
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}
