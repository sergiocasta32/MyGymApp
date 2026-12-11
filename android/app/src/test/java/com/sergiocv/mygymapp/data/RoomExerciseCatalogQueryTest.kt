package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.local.SyncStateEntity
import com.sergiocv.mygymapp.data.remote.ExerciseDto
import com.sergiocv.mygymapp.model.Equipment
import com.sergiocv.mygymapp.model.Muscle
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RoomExerciseCatalogQueryTest {

    private val api = FakeExerciseDbApi()
    private val dao = FakeExerciseDao()

    private val namesV1 = ExerciseNames(
        version = 1,
        names = mapOf(
            "bench" to "Press de banca libre",
            "squat" to "Sentadilla",
            "abs" to "Abdominales",
            "calf" to "Elevación de talones",
        ),
    )

    private fun TestScope.catalog(names: ExerciseNames = namesV1) =
        RoomExerciseCatalog(api = api, dao = dao, names = names, scope = this)

    /** Guarda los 4 ejercicios como si ya se hubieran descargado con la tabla [namesV1]. */
    private suspend fun givenSavedCatalog() {
        dao.upsertAll(
            listOf(
                ExerciseDto("bench", "barbell bench press", targetMuscles = listOf("pectorals"), equipments = listOf("barbell")),
                ExerciseDto("squat", "barbell full squat", targetMuscles = listOf("quadriceps"), equipments = listOf("barbell")),
                ExerciseDto("abs", "crunch floor", targetMuscles = listOf("abdominals"), equipments = listOf("bodyweight")),
                ExerciseDto("calf", "standing calf raise", targetMuscles = listOf("calves"), equipments = listOf("bodyweight")),
            ).map { it.toEntity(namesV1) },
        )
        dao.syncState = SyncStateEntity(nextCursor = "calf", total = 4, complete = true, namesVersion = 1)
    }

    @Test
    fun observe_filtersBySpanishSearch() = runTest {
        givenSavedCatalog()

        val result = catalog().observe("press banca", null, null).first()

        assertEquals(listOf("Press de banca libre"), result.map { it.name })
    }

    @Test
    fun observe_passesFiltersToDao() = runTest {
        givenSavedCatalog()
        val catalog = catalog()

        catalog.observe("", Muscle.PECTORALS, null).first()
        catalog.observe("", null, Equipment.BARBELL).first()

        assertEquals(listOf<Pair<String?, String?>>("pectorals" to null, null to "barbell"), dao.observeCalls)
    }

    @Test
    fun observe_combinesFilterAndSearch() = runTest {
        givenSavedCatalog()

        val result = catalog().observe("sentadilla", null, Equipment.BARBELL).first()

        assertEquals(listOf("squat"), result.map { it.id })
    }

    @Test
    fun observe_sortsAlphabeticallyIgnoringAccents() = runTest {
        givenSavedCatalog()

        val result = catalog().observe("", null, null).first()

        assertEquals(
            listOf("Abdominales", "Elevación de talones", "Press de banca libre", "Sentadilla"),
            result.map { it.name },
        )
    }

    /** Un duplicado de la API (otro id, mismo nombre, músculo y material) no sale dos veces. */
    @Test
    fun observe_hidesDuplicates() = runTest {
        givenSavedCatalog()
        val duplicate = ExerciseDto("bench2", "barbell bench press", targetMuscles = listOf("pectorals"), equipments = listOf("barbell"))
        dao.upsertAll(listOf(duplicate.toEntity(ExerciseNames(1, mapOf("bench2" to "Press de banca libre")))))

        val result = catalog().observe("press banca", null, null).first()

        assertEquals(1, result.size)
    }

    @Test
    fun observeById_existing() = runTest {
        givenSavedCatalog()

        assertEquals("Sentadilla", catalog().observeById("squat").first()?.name)
    }

    @Test
    fun observeById_unknown_isNull() = runTest {
        givenSavedCatalog()

        assertNull(catalog().observeById("zzz").first())
    }

    /** Una versión nueva de la app trae mejores traducciones: se aplican sin volver a descargar. */
    @Test
    fun namesVersionChange_recomputesNamesWithoutCallingApi() = runTest {
        givenSavedCatalog()
        val namesV2 = ExerciseNames(version = 2, names = mapOf("squat" to "Sentadilla libre"))
        val catalog = catalog(namesV2)

        catalog.startSync()
        advanceUntilIdle()

        assertEquals("Sentadilla libre", dao.exercises.value.getValue("squat").nameEs)
        assertEquals("barbell bench press", catalog.observeById("bench").first()?.name) // ya sin traducción en v2
        assertEquals(2, dao.syncState!!.namesVersion)
        assertEquals(emptyList<String?>(), api.requests)
    }

    @Test
    fun sameNamesVersion_doesNotRewriteExercises() = runTest {
        givenSavedCatalog()
        val before = dao.exercises.value

        catalog().startSync()
        advanceUntilIdle()

        assertEquals(before, dao.exercises.value)
    }
}
