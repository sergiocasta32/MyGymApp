package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise
import com.sergiocv.mygymapp.model.Muscle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** Por qué se ha parado una descarga. */
enum class FailureReason { NO_CONNECTION, SERVER }

/** Estado de la descarga del catálogo, para enseñarlo en pantalla. */
sealed interface SyncStatus {
    /** Todavía no se ha llamado a startSync(). */
    data object Idle : SyncStatus

    /** Descargando: [saved] ejercicios guardados de [total] (null hasta la primera respuesta). */
    data class Running(val saved: Int, val total: Int?) : SyncStatus

    /** Todo descargado. No se vuelve a llamar a la API. */
    data object Complete : SyncStatus

    /** Parada por un error. startSync() la retoma desde donde se quedó. */
    data class Failed(val saved: Int, val total: Int?, val reason: FailureReason) : SyncStatus
}

/**
 * El catálogo de ejercicios tal como lo ven las pantallas.
 * Es una interfaz: las pantallas no saben si detrás hay Room, la API o un doble falso de test.
 */
interface ExerciseCatalog {

    val syncStatus: StateFlow<SyncStatus>

    /** Empieza la descarga o la retoma. No hace nada si ya está en marcha o completa. */
    fun startSync()

    /**
     * Ejercicios que coinciden con la búsqueda y los filtros (null = sin filtro). Se actualiza solo.
     * [muscle] filtra por músculo principal, como Hevy.
     */
    fun observe(query: String, muscle: Muscle?, equipment: Equipment?): Flow<List<Exercise>>

    /** Un ejercicio por id, o null si no existe. */
    fun observeById(id: String): Flow<Exercise?>
}
