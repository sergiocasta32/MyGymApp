package com.sergiocv.mygymapp.ui.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergiocv.mygymapp.data.FailureReason
import com.sergiocv.mygymapp.data.SyncStatus

/**
 * Estado de la descarga, lo más discreto posible: el catálogo debe sentirse incluido en la app.
 * - Descargando: solo una barra fina, sin texto.
 * - Error sin nada descargado: mensaje y botón, porque la lista está vacía y hay que explicarlo.
 * - Error a medias: una línea pequeña con "Reintentar"; lo descargado se puede usar.
 */
@Composable
fun SyncBanner(sync: SyncStatus, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    // when sobre un sealed interface: el compilador obliga a tratar los cuatro estados.
    when (sync) {
        SyncStatus.Idle, SyncStatus.Complete -> Unit

        is SyncStatus.Running -> {
            val total = sync.total
            if (total != null && total > 0) {
                LinearProgressIndicator(
                    progress = { sync.saved.toFloat() / total },
                    modifier = modifier.fillMaxWidth(),
                )
            } else {
                LinearProgressIndicator(modifier = modifier.fillMaxWidth())
            }
        }

        is SyncStatus.Failed -> if (sync.saved == 0) {
            Column(modifier = modifier) {
                Text(
                    text = if (sync.reason == FailureReason.NO_CONNECTION) {
                        "Necesitas conexión para descargar el catálogo la primera vez"
                    } else {
                        "No se ha podido descargar el catálogo. Inténtalo más tarde."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                Button(onClick = onRetry, modifier = Modifier.padding(top = 8.dp)) { Text("Reintentar") }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
                Text(
                    text = "Faltan ejercicios por descargar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRetry) { Text("Reintentar") }
            }
        }
    }
}
