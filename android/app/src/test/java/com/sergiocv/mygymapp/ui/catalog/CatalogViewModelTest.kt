package com.sergiocv.mygymapp.ui.catalog

import com.sergiocv.mygymapp.data.SyncStatus
import com.sergiocv.mygymapp.model.BodyPart
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.testutil.MainDispatcherRule
import com.sergiocv.mygymapp.ui.FakeExerciseCatalog
import com.sergiocv.mygymapp.ui.testExercise
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val catalog = FakeExerciseCatalog()

    /**
     * uiState solo trabaja mientras alguien lo observa (WhileSubscribed), como la pantalla.
     * Este colector hace de pantalla durante el test.
     */
    private fun TestScope.viewModelObserved(): CatalogViewModel {
        val viewModel = CatalogViewModel(catalog)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun init_startsSyncOnce() = runTest {
        viewModelObserved()

        assertEquals(1, catalog.startSyncCalls)
    }

    @Test
    fun queryChange_observesWithNewQuery() = runTest {
        val viewModel = viewModelObserved()

        viewModel.onQueryChange("press")

        assertEquals(Triple("press", null, null), catalog.observeCalls.last())
        assertEquals("press", viewModel.uiState.value.query)
    }

    @Test
    fun catalogResults_reachUiState() = runTest {
        val viewModel = viewModelObserved()

        catalog.results.value = listOf(testExercise("a"), testExercise("b"))

        assertEquals(listOf("a", "b"), viewModel.uiState.value.exercises.map { it.id })
    }

    @Test
    fun bodyPartSelectedAndCleared() = runTest {
        val viewModel = viewModelObserved()

        viewModel.onBodyPartSelected(BodyPart.CHEST)
        assertEquals(BodyPart.CHEST, catalog.observeCalls.last().second)

        viewModel.onBodyPartSelected(null)
        assertNull(catalog.observeCalls.last().second)
        assertNull(viewModel.uiState.value.bodyPart)
    }

    @Test
    fun equipmentSelected_combinesWithQuery() = runTest {
        val viewModel = viewModelObserved()

        viewModel.onQueryChange("press")
        viewModel.onEquipmentSelected(Equipment.BARBELL)

        assertEquals(Triple("press", null, Equipment.BARBELL), catalog.observeCalls.last())
    }

    @Test
    fun syncStatus_reachesUiState() = runTest {
        val viewModel = viewModelObserved()

        catalog.syncStatus.value = SyncStatus.Running(saved = 50, total = 1500)

        assertEquals(SyncStatus.Running(50, 1500), viewModel.uiState.value.sync)
    }

    @Test
    fun retry_startsSyncAgain() = runTest {
        val viewModel = viewModelObserved()

        viewModel.retry()

        assertEquals(2, catalog.startSyncCalls)
    }

    // ---------- showNoResults ----------

    @Test
    fun noResults_withQuery_isShown() {
        assertTrue(CatalogUiState(query = "zzz", exercises = emptyList()).showNoResults)
    }

    @Test
    fun noResults_withFilter_isShown() {
        assertTrue(CatalogUiState(bodyPart = BodyPart.NECK, exercises = emptyList()).showNoResults)
    }

    @Test
    fun emptyList_withoutQueryOrFilters_isNotNoResults() {
        // Catálogo todavía vacío (descargando o sin conexión): no es "no hay coincidencias".
        assertFalse(CatalogUiState(exercises = emptyList()).showNoResults)
    }

    @Test
    fun withResults_isNotNoResults() {
        assertFalse(CatalogUiState(query = "press", exercises = listOf(testExercise("a"))).showNoResults)
    }
}
