package com.sergiocv.mygymapp.ui.detail

import com.sergiocv.mygymapp.testutil.MainDispatcherRule
import com.sergiocv.mygymapp.ui.FakeExerciseCatalog
import com.sergiocv.mygymapp.ui.testExercise
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val catalog = FakeExerciseCatalog()

    private fun TestScope.viewModelObserved(exerciseId: String): ExerciseDetailViewModel {
        val viewModel = ExerciseDetailViewModel(catalog, exerciseId)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }
        return viewModel
    }

    @Test
    fun beforeCatalogAnswers_isLoading() = runTest {
        val viewModel = viewModelObserved("a")

        assertEquals(DetailUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun existingExercise_isFound() = runTest {
        val viewModel = viewModelObserved("a")

        catalog.byId.value = mapOf("a" to testExercise("a", name = "Press de banca libre"))

        assertEquals(DetailUiState.Found(testExercise("a", name = "Press de banca libre")), viewModel.uiState.value)
    }

    @Test
    fun unknownExercise_isNotFound() = runTest {
        val viewModel = viewModelObserved("zzz")

        catalog.byId.value = mapOf("a" to testExercise("a"))

        assertEquals(DetailUiState.NotFound, viewModel.uiState.value)
    }

    // ---------- instrucciones ----------

    @Test
    fun instruction_withoutStepPrefix() {
        assertEquals(
            "Hold the barbell with palms facing down.",
            cleanInstruction("Step:2 Hold the barbell with palms facing down."),
        )
    }

    @Test
    fun instruction_withoutPrefix_isUnchanged() {
        assertEquals("Lie on the bench.", cleanInstruction("Lie on the bench."))
    }
}
