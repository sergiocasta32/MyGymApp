package com.sergiocv.mygymapp.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sergiocv.mygymapp.MyGymApplication
import com.sergiocv.mygymapp.data.ExerciseCatalog
import com.sergiocv.mygymapp.model.Exercise
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Estado de la pantalla de detalle. */
sealed interface DetailUiState {
    /** Room todavía no ha respondido. */
    data object Loading : DetailUiState

    data class Found(val exercise: Exercise) : DetailUiState

    /** El id no existe en el catálogo (no debería pasar si se llega desde la lista). */
    data object NotFound : DetailUiState
}

class ExerciseDetailViewModel(catalog: ExerciseCatalog, exerciseId: String) : ViewModel() {

    val uiState: StateFlow<DetailUiState> =
        catalog.observeById(exerciseId)
            .map { exercise -> if (exercise != null) DetailUiState.Found(exercise) else DetailUiState.NotFound }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = DetailUiState.Loading,
            )

    companion object {
        /**
         * El id llega de la ruta de navegación. Por eso la Factory es una función: cada
         * pantalla de detalle crea su ViewModel con su propio id.
         */
        fun factory(exerciseId: String) = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as MyGymApplication).container
                ExerciseDetailViewModel(container.catalog, exerciseId)
            }
        }
    }
}

/** La API numera los pasos ("Step:2 Hold the bar…"); la pantalla los numera ella misma. */
private val STEP_PREFIX = Regex("""^Step:\s*\d+\s*""")

fun cleanInstruction(text: String): String = text.replace(STEP_PREFIX, "")
