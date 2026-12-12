package com.sergiocv.mygymapp.ui.auth

import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.sergiocv.mygymapp.data.auth.AuthUser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AuthStateTest {

    private val user = AuthUser(uid = "u1", email = "ana@example.com")

    // ---------- authUiStateOf ----------

    @Test
    fun withUser_isSignedIn() {
        assertEquals(AuthUiState.SignedIn(user), authUiStateOf(user, error = null))
    }

    @Test
    fun withoutUser_isSignedOut() {
        assertEquals(AuthUiState.SignedOut(error = null), authUiStateOf(null, error = null))
    }

    @Test
    fun withoutUser_keepsTheError() {
        assertEquals(AuthUiState.SignedOut("No se ha podido iniciar sesión"), authUiStateOf(null, "No se ha podido iniciar sesión"))
    }

    @Test
    fun withUser_ignoresAnOldError() {
        assertEquals(AuthUiState.SignedIn(user), authUiStateOf(user, "No se ha podido iniciar sesión"))
    }

    // ---------- signInErrorMessage ----------

    @Test
    fun cancellingTheGoogleWindow_isNotAnError() {
        assertNull(signInErrorMessage(GetCredentialCancellationException()))
    }

    @Test
    fun noGoogleAccount_hasItsOwnMessage() {
        assertEquals("No hay ninguna cuenta de Google en el móvil", signInErrorMessage(NoCredentialException()))
    }

    @Test
    fun anyOtherError_isGeneric() {
        assertEquals("No se ha podido iniciar sesión", signInErrorMessage(IllegalStateException("x")))
    }
}
