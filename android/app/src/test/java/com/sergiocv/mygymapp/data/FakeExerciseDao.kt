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

    override fun observe(muscle: String?, equipment: String?): Flow<List<ExerciseEntity>> {
        observeCalls += muscle to equipment
        return exercises.map { all ->
            all.values.filter {
                (muscle == null || muscle in it.targetMuscles) &&
                    (equipment == null || equipment in it.equipments)
            }
        }
    }

    override fun observeById(id: String): Flow<ExerciseEntity?> = exercises.map { it[id] }

    override suspend fun getAll(): List<ExerciseEntity> = exercises.value.values.toList()

    override suspend fun count(): Int = exercises.value.size

    /** Si no es null, upsertAll lo lanza: simula un fallo de la base de datos (disco lleno…). */
    var failOnWrite: Throwable? = null

    override suspend fun upsertAll(items: List<ExerciseEntity>) {
        failOnWrite?.let { throw it }
        exercises.value = exercises.value + items.associateBy { it.id }
    }

    override suspend fun getSyncState(): SyncStateEntity? = syncState

    override suspend fun saveSyncState(state: SyncStateEntity) {
        syncState = state
    }
}
