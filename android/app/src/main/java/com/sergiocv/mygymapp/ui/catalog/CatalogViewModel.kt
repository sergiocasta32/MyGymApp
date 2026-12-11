package com.sergiocv.mygymapp.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sergiocv.mygymapp.MyGymApplication
import com.sergiocv.mygymapp.data.ExerciseCatalog
import com.sergiocv.mygymapp.model.BodyPart
import com.sergiocv.mygymapp.model.Equipment
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/** Búsqueda y filtros elegidos en pantalla. */
private data class Filters(
    val query: String = "",
    val bodyPart: BodyPart? = null,
    val equipment: Equipment? = null,
)

class CatalogViewModel(private val catalog: ExerciseCatalog) : ViewModel() {

    private val filters = MutableStateFlow(Filters())

    /**
     * Cada vez que cambian los filtros, flatMapLatest deja de escuchar la consulta anterior
     * y empieza la nueva: nunca llegan resultados de una búsqueda vieja.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val exercises = filters.flatMapLatest { catalog.observe(it.query, it.bodyPart, it.equipment) }

    val uiState: StateFlow<CatalogUiState> =
        combine(filters, exercises, catalog.syncStatus) { filters, exercises, sync ->
            CatalogUiState(
                query = filters.query,
                bodyPart = filters.bodyPart,
                equipment = filters.equipment,
                exercises = exercises,
                sync = sync,
            )
        }.stateIn(
            scope = viewModelScope,
            // Sigue vivo 5 s sin pantalla: al girar el móvil no se rehace la consulta.
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CatalogUiState(),
        )

    init {
        // Empieza o retoma la descarga. Si ya está completa, el catálogo no llama a la API.
        catalog.startSync()
    }

    fun onQueryChange(query: String) = filters.update { it.copy(query = query) }

    fun onBodyPartSelected(bodyPart: BodyPart?) = filters.update { it.copy(bodyPart = bodyPart) }

    fun onEquipmentSelected(equipment: Equipment?) = filters.update { it.copy(equipment = equipment) }

    fun retry() = catalog.startSync()

    companion object {
        /** Saca el catálogo del AppContainer y se lo pasa al ViewModel por constructor. */
        val Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as MyGymApplication).container
                CatalogViewModel(container.catalog)
            }
        }
    }
}
