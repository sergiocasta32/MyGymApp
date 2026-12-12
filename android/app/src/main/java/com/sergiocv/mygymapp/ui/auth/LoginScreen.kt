package com.sergiocv.mygymapp.ui.auth

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Pantalla de entrada. [onSignIn] recibe el Context de la pantalla (la Activity), que la
 * ventana de Google necesita para dibujarse encima.
 */
@Composable
fun LoginScreen(error: String?, onSignIn: (Context) -> Unit) {
    val context = LocalContext.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(32.dp),
    ) {
        Text("MyGymApp", style = MaterialTheme.typography.headlineLarge)
        Text(
            text = "Entra con tu cuenta de Google para crear tus rutinas",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp),
        )
        Button(onClick = { onSignIn(context) }, modifier = Modifier.padding(top = 32.dp)) {
            Text("Entrar con Google")
        }
        if (error != null) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
