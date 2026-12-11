package com.sergiocv.mygymapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/**
 * Consultas del catálogo. Room genera la implementación en compilación (con KSP).
 * Las funciones que devuelven Flow avisan solas cada vez que cambia la tabla.
 */
@Dao
interface ExerciseDao {

    /**
     * Ejercicios filtrados por parte del cuerpo y material (null = sin filtro).
     * Las listas están guardadas como JSON, así que se busca el valor entre comillas:
     * '"back"' no encuentra '"upper back"'.
     */
    @Query(
        """
        SELECT * FROM exercises
        WHERE (:bodyPart IS NULL OR bodyParts LIKE '%"' || :bodyPart || '"%')
          AND (:equipment IS NULL OR equipments LIKE '%"' || :equipment || '"%')
        """,
    )
    fun observe(bodyPart: String?, equipment: String?): Flow<List<ExerciseEntity>>

    @Query("SELECT * FROM exercises WHERE id = :id")
    fun observeById(id: String): Flow<ExerciseEntity?>

    @Query("SELECT * FROM exercises")
    suspend fun getAll(): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises")
    suspend fun count(): Int

    /** Inserta o, si el id ya existe, sustituye. Así una tanda repetida no duplica nada. */
    @Upsert
    suspend fun upsertAll(items: List<ExerciseEntity>)

    @Query("SELECT * FROM sync_state WHERE id = 0")
    suspend fun getSyncState(): SyncStateEntity?

    @Upsert
    suspend fun saveSyncState(state: SyncStateEntity)

    /**
     * Guarda una tanda y el progreso en una sola transacción: o se guardan los dos o ninguno.
     * Si la app se cierra a mitad, el cursor nunca apunta más allá de lo que hay guardado.
     */
    @Transaction
    suspend fun savePage(items: List<ExerciseEntity>, state: SyncStateEntity) {
        upsertAll(items)
        saveSyncState(state)
    }
}
