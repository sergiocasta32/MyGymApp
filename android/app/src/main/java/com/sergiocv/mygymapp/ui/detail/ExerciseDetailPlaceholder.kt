package com.sergiocv.mygymapp.ui.detail

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergiocv.mygymapp.ui.common.BackTopBar

/** Provisional hasta la Task 14 (pantalla de detalle con el GIF). */
@Composable
fun ExerciseDetailPlaceholder(exerciseId: String, onBack: () -> Unit) {
    Scaffold(topBar = { BackTopBar(title = "Ejercicio", onBack = onBack) }) { padding ->
        Text(text = "Ejercicio $exerciseId", modifier = Modifier.padding(padding).padding(16.dp))
    }
}
