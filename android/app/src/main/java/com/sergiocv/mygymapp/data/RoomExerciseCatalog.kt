package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.local.ExerciseDao
import com.sergiocv.mygymapp.data.local.SyncStateEntity
import com.sergiocv.mygymapp.data.remote.EXERCISE_DB_PAGE_SIZE
import com.sergiocv.mygymapp.data.remote.ExerciseDbApi
import com.sergiocv.mygymapp.data.remote.ExercisePageDto
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Exercise
import com.sergiocv.mygymapp.model.Muscle
import com.sergiocv.mygymapp.model.matchesQuery
import com.sergiocv.mygymapp.model.normalizeForSearch
import com.sergiocv.mygymapp.model.withoutDuplicates
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Tope de espera por un Retry-After: más de un minuto parecería que la app se ha colgado. */
private const val MAX_RETRY_AFTER_MILLIS = 60_000L

/**
 * Catálogo guardado en Room y descargado de ExerciseDB por tandas.
 *
 * @param scope donde corre la descarga. En la app es el appScope del AppContainer, que vive
 *   tanto como la app: girar el móvil o cambiar de pantalla no la corta.
 * @param pauseMillis espera entre tandas, para respetar los límites de la API (~25 s en total).
 * @param maxRetries reintentos ante un 429 o un 5xx antes de rendirse.
 *
 * Con 429 la API manda "Retry-After: <segundos>" (unos 10 s): esperar menos no sirve de nada.
 */
class RoomExerciseCatalog(
    private val api: ExerciseDbApi,
    private val dao: ExerciseDao,
    private val names: ExerciseNames,
    private val scope: CoroutineScope,
    private val pauseMillis: Long = 300,
    private val maxRetries: Int = 4,
) : ExerciseCatalog {

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    override val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    /** La descarga en marcha, si la hay. Sirve para no lanzar dos a la vez. */
    private var syncJob: Job? = null

    override fun startSync() {
        if (syncJob?.isActive == true) return
        syncJob = scope.launch { sync() }
    }

    private suspend fun sync() {
        var state = dao.getSyncState()
            ?.let { applyNewNamesIfNeeded(it) }
            ?: SyncStateEntity(
                nextCursor = null,
                total = null,
                complete = false,
                namesVersion = names.version,
            )
        while (!state.complete) {
            _syncStatus.value = SyncStatus.Running(saved = dao.count(), total = state.total)

            val page = try {
                fetchWithRetry(after = state.nextCursor)
            } catch (e: IOException) {
                fail(FailureReason.NO_CONNECTION, state)
                return
            } catch (e: HttpException) {
                fail(FailureReason.SERVER, state)
                return
            } catch (e: SerializationException) {
                // La API ha mandado algo que no es el JSON esperado.
                fail(FailureReason.SERVER, state)
                return
            }

            state = state.copy(
                nextCursor = page.meta.nextCursor ?: state.nextCursor,
                total = page.meta.total ?: state.total,
                // Sin cursor no se puede pedir la siguiente: se da por terminada para no repetir.
                complete = !page.meta.hasNextPage || page.meta.nextCursor == null,
            )
            dao.savePage(page.data.map { it.toEntity(names) }, state)

            if (!state.complete) {
                _syncStatus.value = SyncStatus.Running(saved = dao.count(), total = state.total)
                delay(pauseMillis)
            }
        }
        _syncStatus.value = SyncStatus.Complete
    }

    /** Pide una tanda. Ante un 429 o un 5xx reintenta esperando cada vez el doble. */
    private suspend fun fetchWithRetry(after: String?): ExercisePageDto {
        var attempt = 0
        while (true) {
            try {
                return api.exercises(limit = EXERCISE_DB_PAGE_SIZE, after = after)
            } catch (e: HttpException) {
                val retryable = e.code() == 429 || e.code() >= 500
                if (!retryable || attempt >= maxRetries) throw e
                attempt++
                // Si la API dice cuánto esperar (Retry-After), se le hace caso; si no, 2×, 4×, 8×… la pausa.
                delay(retryAfterMillis(e) ?: (pauseMillis * (1L shl attempt)))
            }
        }
    }

    /** Segundos de la cabecera Retry-After, en milisegundos y como mucho un minuto. null si no viene. */
    private fun retryAfterMillis(e: HttpException): Long? =
        e.response()?.headers()?.get("Retry-After")?.trim()?.toLongOrNull()
            ?.takeIf { it >= 0 }
            ?.let { minOf(it * 1_000, MAX_RETRY_AFTER_MILLIS) }

    private suspend fun fail(reason: FailureReason, state: SyncStateEntity) {
        _syncStatus.value = SyncStatus.Failed(saved = dao.count(), total = state.total, reason = reason)
    }

    /**
     * Los filtros los hace Room (SQL); la búsqueda por texto y el orden, Kotlin, porque la
     * búsqueda necesita todas las palabras y sin tildes. flowOn: ese trabajo va fuera del
     * hilo principal, para no trabar la pantalla al escribir.
     */
    override fun observe(query: String, muscle: Muscle?, equipment: Equipment?): Flow<List<Exercise>> =
        dao.observe(muscle?.apiName, equipment?.apiName)
            .map { entities ->
                entities
                    .filter { matchesQuery(it.searchText, query) }
                    .map { it.toExercise() }
                    .withoutDuplicates()
                    // La clave de orden se calcula una vez por ejercicio, no en cada comparación.
                    .map { it to normalizeForSearch(it.name) }
                    .sortedBy { (_, sortKey) -> sortKey }
                    .map { (exercise, _) -> exercise }
            }
            .flowOn(Dispatchers.Default)

    override fun observeById(id: String): Flow<Exercise?> =
        dao.observeById(id).map { it?.toExercise() }

    /**
     * Si la app trae una tabla de traducciones nueva, recalcula en local los nombres y el texto
     * de búsqueda de lo ya guardado (sin llamar a la API). La versión se guarda al final: si la
     * app se cierra a mitad, la próxima vez se repite entero.
     */
    private suspend fun applyNewNamesIfNeeded(state: SyncStateEntity): SyncStateEntity {
        if (state.namesVersion == names.version) return state
        dao.upsertAll(dao.getAll().map { it.withNames(names) })
        val updated = state.copy(namesVersion = names.version)
        dao.saveSyncState(updated)
        return updated
    }
}
