package com.sergiocv.mygymapp.ui.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Muscle

@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onExerciseClick: (exerciseId: String) -> Unit,
    onCreditsClick: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // El texto del buscador vive en la pantalla y se actualiza al instante. Si saliera del
    // uiState (que se calcula de forma asíncrona), el cursor podría saltar al escribir rápido.
    var query by rememberSaveable { mutableStateOf(state.query) }

    Scaffold(topBar = { CatalogTopBar(onCreditsClick) }) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    viewModel.onQueryChange(it)
                },
                placeholder = { Text("Buscar ejercicio") },
                leadingIcon = { Text("🔍") },
                trailingIcon = if (query.isNotEmpty()) {
                    {
                        TextButton(onClick = {
                            query = ""
                            viewModel.onQueryChange("")
                        }) { Text("✕") }
                    }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                TagFilterChip("Todos los músculos", state.muscle, Muscle.entries, viewModel::onMuscleSelected)
                TagFilterChip("Todo el material", state.equipment, Equipment.entries, viewModel::onEquipmentSelected)
            }
            SyncBanner(
                sync = state.sync,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            if (state.showNoResults) {
                Text(
                    text = "No hay ejercicios que coincidan",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            // LazyColumn solo compone las filas visibles: 1.500 ejercicios no son problema.
            // key: Compose reconoce cada fila por su id aunque la lista cambie de orden.
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.exercises, key = { it.id }) { exercise ->
                    ExerciseRow(exercise = exercise, onClick = { onExerciseClick(exercise.id) })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogTopBar(onCreditsClick: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    TopAppBar(
        title = { Text("Ejercicios") },
        actions = {
            Box {
                TextButton(onClick = { menuOpen = true }) { Text("⋯") }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Créditos") },
                        onClick = {
                            menuOpen = false
                            onCreditsClick()
                        },
                    )
                }
            }
        },
    )
}
