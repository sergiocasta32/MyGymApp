package com.sergiocv.mygymapp.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.SubcomposeAsyncImage
import com.sergiocv.mygymapp.model.BodyPart
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise
import com.sergiocv.mygymapp.model.Muscle
import com.sergiocv.mygymapp.ui.common.BackTopBar

@Composable
fun ExerciseDetailScreen(viewModel: ExerciseDetailViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(topBar = { BackTopBar(title = "Ejercicio", onBack = onBack) }) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val current = state) {
                DetailUiState.Loading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                DetailUiState.NotFound -> Text("Ejercicio no encontrado", modifier = Modifier.align(Alignment.Center))
                is DetailUiState.Found -> ExerciseDetailContent(current.exercise)
            }
        }
    }
}

@Composable
private fun ExerciseDetailContent(exercise: Exercise) {
    Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        ExerciseGif(exercise)
        Text(exercise.name, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(top = 16.dp))
        Text(
            text = exercise.englishName,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DetailSection("Músculo principal", exercise.targetMuscles.joinToString(", ", transform = Muscle::labelOf))
        DetailSection("Músculos secundarios", exercise.secondaryMuscles.joinToString(", ", transform = Muscle::labelOf))
        DetailSection("Material", exercise.equipments.joinToString(", ", transform = Equipment::labelOf))
        DetailSection("Parte del cuerpo", exercise.bodyParts.joinToString(", ", transform = BodyPart::labelOf))
        if (exercise.instructions.isNotEmpty()) {
            Text("Instrucciones", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp))
            Text(
                text = "Instrucciones en inglés",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            exercise.instructions.forEachIndexed { index, step ->
                Text("${index + 1}. ${cleanInstruction(step)}", modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/**
 * El GIF animado: solo se descarga aquí, al abrir el detalle. Coil lo anima gracias al
 * decodificador de GIF de MyGymApplication y lo guarda en caché para verlo sin conexión.
 * Sin red y sin caché: un hueco del mismo tamaño con el nombre, nunca un error.
 *
 * Los GIF de la API gratuita miden 180×180 px. A todo el ancho se ampliarían unas 6 veces y
 * se verían borrosos; con un máximo de 240 dp, centrado, se nota mucho menos.
 */
@Composable
private fun ExerciseGif(exercise: Exercise) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
        ExerciseGifImage(exercise, Modifier.widthIn(max = GIF_MAX_WIDTH))
    }
}

private val GIF_MAX_WIDTH = 240.dp

@Composable
private fun ExerciseGifImage(exercise: Exercise, modifier: Modifier) {
    SubcomposeAsyncImage(
        model = exercise.gifUrl,
        contentDescription = "Animación de ${exercise.name}",
        contentScale = ContentScale.Fit,
        loading = { Box(Modifier.fillMaxSize()) { CircularProgressIndicator(Modifier.align(Alignment.Center)) } },
        error = {
            Box(Modifier.fillMaxSize().padding(16.dp)) {
                Text(exercise.name, textAlign = TextAlign.Center, modifier = Modifier.align(Alignment.Center))
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White), // los GIF de la API tienen fondo blanco
    )
}

/** Título y texto; no se muestra si no hay nada que contar. */
@Composable
private fun DetailSection(title: String, value: String) {
    if (value.isBlank()) return
    Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 16.dp))
    Text(value, style = MaterialTheme.typography.bodyLarge)
}
