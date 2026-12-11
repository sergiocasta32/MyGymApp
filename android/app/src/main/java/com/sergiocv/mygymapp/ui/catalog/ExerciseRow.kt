package com.sergiocv.mygymapp.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.decode.BitmapFactoryDecoder
import coil3.request.ImageRequest
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise
import com.sergiocv.mygymapp.model.Muscle

/** Fila del catálogo: miniatura, nombre en español y "Músculo principal · Material". */
@Composable
fun ExerciseRow(exercise: Exercise, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        ExerciseThumbnail(gifUrl = exercise.gifUrl)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = exercise.name,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitleOf(exercise),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Primer fotograma del GIF, sin animar: muchos GIF animados a la vez en una lista gastan
 * batería y van a tirones. BitmapFactoryDecoder decodifica una imagen fija.
 * memoryCacheKey propia: si no, el detalle podría recibir de la caché esta versión quieta.
 */
@Composable
private fun ExerciseThumbnail(gifUrl: String) {
    val context = LocalPlatformContext.current
    val request = remember(gifUrl) {
        ImageRequest.Builder(context)
            .data(gifUrl)
            .decoderFactory(BitmapFactoryDecoder.Factory())
            .memoryCacheKey("$gifUrl#static")
            .build()
    }
    AsyncImage(
        model = request,
        contentDescription = null, // el nombre ya está al lado en texto
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(56.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color.White), // los GIF de la API tienen fondo blanco
    )
}

private fun subtitleOf(exercise: Exercise): String =
    listOfNotNull(
        exercise.targetMuscles.firstOrNull()?.let(Muscle::labelOf),
        exercise.equipments.firstOrNull()?.let(Equipment::labelOf),
    ).joinToString(" · ")
