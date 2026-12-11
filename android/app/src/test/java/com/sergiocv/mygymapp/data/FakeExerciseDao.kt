package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.local.ExerciseDao
import com.sergiocv.mygymapp.data.local.ExerciseEntity
import com.sergiocv.mygymapp.data.local.SyncStateEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * DAO falso en memoria para los tests de la JVM (Room real necesita el móvil).
 * savePage no se sobrescribe: se usa el cuerpo de la interfaz (upsertAll + saveSyncState).
 */
class FakeExerciseDao : ExerciseDao {

    /** Ejercicios guardados por id. Al ser un Flow, observe() emite de nuevo al cambiar. */
    val exercises = MutableStateFlow<Map<String, ExerciseEntity>>(emptyMap())
    var syncState: SyncStateEntity? = null

    /** Filtros con los que se ha llamado a observe(), para comprobarlos en los tests. */
    val observeCalls = mutableListOf<Pair<String?, String?>>()

    override fun observe(bodyPart: String?, equipment: String?): Flow<List<ExerciseEntity>> {
        observeCalls += bodyPart to equipment
        return exercises.map { all ->
            all.values.filter {
                (bodyPart == null || bodyPart in it.bodyParts) &&
                    (equipment == null || equipment in it.equipments)
            }
        }
    }

    override fun observeById(id: String): Flow<ExerciseEntity?> = exercises.map { it[id] }

    override suspend fun getAll(): List<ExerciseEntity> = exercises.value.values.toList()

    override suspend fun count(): Int = exercises.value.size

    override suspend fun upsertAll(items: List<ExerciseEntity>) {
        exercises.value = exercises.value + items.associateBy { it.id }
    }

    override suspend fun getSyncState(): SyncStateEntity? = syncState

    override suspend fun saveSyncState(state: SyncStateEntity) {
        syncState = state
    }
}
