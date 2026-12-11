package com.sergiocv.mygymapp.ui

import com.sergiocv.mygymapp.data.ExerciseCatalog
import com.sergiocv.mygymapp.data.SyncStatus
import com.sergiocv.mygymapp.model.BodyPart
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map

/** Catálogo falso para los tests de ViewModel: el test decide qué devuelve y comprueba qué se le pidió. */
class FakeExerciseCatalog : ExerciseCatalog {

    override val syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)

    var startSyncCalls = 0
        private set

    /** Parámetros de cada llamada a observe(), en orden. */
    val observeCalls = mutableListOf<Triple<String, BodyPart?, Equipment?>>()

    /** Lo que emite observe(), sean cuales sean los filtros. */
    val results = MutableStateFlow<List<Exercise>>(emptyList())

    /**
     * Ejercicios por id para observeById(). null = "Room todavía no ha respondido":
     * observeById() no emite nada hasta que el test le da un valor.
     */
    val byId = MutableStateFlow<Map<String, Exercise>?>(null)

    override fun startSync() {
        startSyncCalls++
    }

    override fun observe(query: String, bodyPart: BodyPart?, equipment: Equipment?): Flow<List<Exercise>> {
        observeCalls += Triple(query, bodyPart, equipment)
        return results
    }

    override fun observeById(id: String): Flow<Exercise?> = byId.filterNotNull().map { it[id] }
}

/** Ejercicio de prueba con solo lo necesario. */
fun testExercise(id: String, name: String = "Ejercicio $id") = Exercise(
    id = id,
    name = name,
    englishName = "exercise $id",
    gifUrl = "https://static.exercisedb.dev/media/$id.gif",
    bodyParts = listOf("chest"),
    equipments = listOf("barbell"),
    targetMuscles = listOf("pectorals"),
    secondaryMuscles = emptyList(),
    instructions = emptyList(),
)
