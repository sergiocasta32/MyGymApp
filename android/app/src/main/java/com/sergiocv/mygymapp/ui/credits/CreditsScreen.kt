package com.sergiocv.mygymapp.ui.credits

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.sergiocv.mygymapp.ui.common.BackTopBar

private const val ASCEND_API_URL = "https://ascendapi.com"

/** Créditos obligatorios por las condiciones de la API gratuita de ExerciseDB. */
@Composable
fun CreditsScreen(onBack: () -> Unit) {
    Scaffold(topBar = { BackTopBar(title = "Créditos", onBack = onBack) }) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text(
                text = "Datos y animaciones de ejercicios: ExerciseDB por AscendAPI",
                style = MaterialTheme.typography.bodyLarge,
            )
            // withLink: el texto se puede tocar y abre el navegador.
            val linkStyle = TextLinkStyles(
                SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline),
            )
            Text(
                text = buildAnnotatedString {
                    withLink(LinkAnnotation.Url(ASCEND_API_URL, linkStyle)) { append(ASCEND_API_URL) }
                },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
