package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.local.SyncStateEntity
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.serialization.SerializationException
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Descarga por tandas. runTest usa un reloj virtual: los delay() no esperan de verdad,
 * avanzan cuando el test llama a advanceTimeBy / advanceUntilIdle.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomExerciseCatalogSyncTest {

    private val api = FakeExerciseDbApi()
    private val dao = FakeExerciseDao()
    private val names = ExerciseNames(version = 1, names = emptyMap())
    private val pause = 1_000L
    private val maxRetries = 3

    private fun TestScope.catalog() = RoomExerciseCatalog(
        api = api,
        dao = dao,
        names = names,
        scope = this,
        pauseMillis = pause,
        maxRetries = maxRetries,
    )

    @Test
    fun downloadsAllPages() = runTest {
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(6, dao.count())
        assertEquals(SyncStatus.Complete, catalog.syncStatus.value)
        assertTrue(dao.syncState!!.complete)
        assertEquals(listOf(null, "a2", "b2"), api.requests)
    }

    @Test
    fun waitsBetweenPages() = runTest {
        val catalog = catalog()

        catalog.startSync()
        runCurrent()
        advanceTimeBy(pause - 1)
        runCurrent()

        assertEquals(1, api.requests.size)
        assertEquals(SyncStatus.Running(saved = 2, total = 6), catalog.syncStatus.value)
    }

    @Test
    fun resumesFromSavedCursor() = runTest {
        api.failNext("a2", IOException("sin conexión"))
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(SyncStatus.Failed(saved = 2, total = 6, reason = FailureReason.NO_CONNECTION), catalog.syncStatus.value)

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(listOf(null, "a2", "a2", "b2"), api.requests)
        assertEquals(6, dao.count())
        assertEquals(SyncStatus.Complete, catalog.syncStatus.value)
    }

    @Test
    fun resumesAfterAppRestart() = runTest {
        dao.syncState = SyncStateEntity(nextCursor = "b2", total = 6, complete = false, namesVersion = 1)

        catalog().startSync()
        advanceUntilIdle()

        assertEquals(listOf("b2"), api.requests)
    }

    @Test
    fun retriesOn429() = runTest {
        api.failNext(null, httpError(429), httpError(429))
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(SyncStatus.Complete, catalog.syncStatus.value)
        assertEquals(listOf(null, null, null, "a2", "b2"), api.requests)
    }

    /** La API manda "Retry-After: 10": no se vuelve a pedir antes de esos 10 segundos. */
    @Test
    fun honorsRetryAfterHeader() = runTest {
        api.failNext(null, httpError(429, retryAfterSeconds = 10))
        val catalog = catalog()

        catalog.startSync()
        runCurrent()
        advanceTimeBy(9_999)
        runCurrent()
        assertEquals(1, api.requests.size)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(2, api.requests.size)
    }

    /** Un Retry-After desmesurado no deja la descarga parada más de un minuto. */
    @Test
    fun retryAfter_isCappedAtOneMinute() = runTest {
        api.failNext(null, httpError(429, retryAfterSeconds = 3_600))
        val catalog = catalog()

        catalog.startSync()
        runCurrent()
        advanceTimeBy(60_000)
        runCurrent()

        assertEquals(2, api.requests.size)
    }

    @Test
    fun stopsAfterMaxRetries() = runTest {
        api.failNext(null, *Array(10) { httpError(429) })
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(SyncStatus.Failed(saved = 0, total = null, reason = FailureReason.SERVER), catalog.syncStatus.value)
        assertEquals(1 + maxRetries, api.requests.size)
    }

    @Test
    fun otherHttpError_failsWithoutRetrying() = runTest {
        api.failNext(null, httpError(404))
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(FailureReason.SERVER, (catalog.syncStatus.value as SyncStatus.Failed).reason)
        assertEquals(1, api.requests.size)
    }

    /** Un JSON roto de la API no debe cerrar la app: la descarga se para con "Reintentar". */
    @Test
    fun malformedResponse_failsWithoutCrashing() = runTest {
        api.failNext(null, SerializationException("JSON roto"))
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(FailureReason.SERVER, (catalog.syncStatus.value as SyncStatus.Failed).reason)
    }

    @Test
    fun startSyncTwice_runsOneDownload() = runTest {
        val catalog = catalog()

        catalog.startSync()
        catalog.startSync()
        advanceUntilIdle()

        assertEquals(listOf(null, "a2", "b2"), api.requests)
    }

    @Test
    fun completeCatalog_makesNoRequests() = runTest {
        dao.syncState = SyncStateEntity(nextCursor = "c2", total = 6, complete = true, namesVersion = 1)
        val catalog = catalog()

        catalog.startSync()
        advanceUntilIdle()

        assertEquals(emptyList<String?>(), api.requests)
        assertEquals(SyncStatus.Complete, catalog.syncStatus.value)
    }
}
