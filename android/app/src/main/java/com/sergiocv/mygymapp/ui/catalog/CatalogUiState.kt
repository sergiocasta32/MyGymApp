package com.sergiocv.mygymapp.ui.catalog

import com.sergiocv.mygymapp.data.SyncStatus
import com.sergiocv.mygymapp.model.BodyPart
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise

/** Todo lo que necesita la pantalla del catálogo para dibujarse. */
data class CatalogUiState(
    val query: String = "",
    val bodyPart: BodyPart? = null,
    val equipment: Equipment? = null,
    val exercises: List<Exercise> = emptyList(),
    val sync: SyncStatus = SyncStatus.Idle,
) {
    /**
     * "No hay ejercicios que coincidan": solo si se está buscando o filtrando.
     * Una lista vacía sin búsqueda ni filtros es un catálogo que todavía no ha llegado.
     */
    val showNoResults: Boolean
        get() = exercises.isEmpty() && (query.isNotBlank() || bodyPart != null || equipment != null)
}
