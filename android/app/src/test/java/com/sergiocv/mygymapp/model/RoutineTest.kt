package com.sergiocv.mygymapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineTest {

    private val validSet = RoutineSet(reps = 10, weightGrams = 50_000)

    private fun exercise(
        sets: List<RoutineSet> = listOf(validSet),
        restSec: Int = 90,
        note: String = "",
    ) = RoutineExercise(exerciseId = "squat", restSec = restSec, note = note, sets = sets)

    /** Rutina válida por defecto; cada test cambia solo lo que prueba. */
    private fun routine(
        name: String = "Pierna",
        exercises: List<RoutineExercise> = listOf(exercise()),
    ) = Routine(id = "r1", name = name, exercises = exercises)

    @Test
    fun valid_routine() {
        assertTrue(isValidRoutine(routine()))
    }

    // ---------- nombre ----------

    @Test
    fun name_isTrimmedBeforeValidating() {
        assertTrue(isValidRoutine(routine(name = "  Pierna  ")))
    }

    @Test
    fun name_blank_isInvalid() {
        assertFalse(isValidRoutine(routine(name = "   ")))
    }

    @Test
    fun name_limits() {
        assertTrue(isValidRoutine(routine(name = "x".repeat(ROUTINE_NAME_MAX))))
        assertFalse(isValidRoutine(routine(name = "x".repeat(ROUTINE_NAME_MAX + 1))))
    }

    // ---------- ejercicios ----------

    @Test
    fun noExercises_isInvalid() {
        assertFalse(isValidRoutine(routine(exercises = emptyList())))
    }

    @Test
    fun exercises_limits() {
        assertTrue(isValidRoutine(routine(exercises = List(ROUTINE_EXERCISES_MAX) { exercise() })))
        assertFalse(isValidRoutine(routine(exercises = List(ROUTINE_EXERCISES_MAX + 1) { exercise() })))
    }

    @Test
    fun sets_limits() {
        assertFalse(isValidRoutine(routine(exercises = listOf(exercise(sets = emptyList())))))
        assertTrue(isValidRoutine(routine(exercises = listOf(exercise(sets = List(EXERCISE_SETS_MAX) { validSet })))))
        assertFalse(isValidRoutine(routine(exercises = listOf(exercise(sets = List(EXERCISE_SETS_MAX + 1) { validSet })))))
    }

    @Test
    fun rest_limits() {
        assertTrue(isValidRoutine(routine(exercises = listOf(exercise(restSec = 0)))))
        assertTrue(isValidRoutine(routine(exercises = listOf(exercise(restSec = REST_SEC_MAX)))))
        assertFalse(isValidRoutine(routine(exercises = listOf(exercise(restSec = -1)))))
        assertFalse(isValidRoutine(routine(exercises = listOf(exercise(restSec = REST_SEC_MAX + 1)))))
    }

    @Test
    fun note_limits() {
        assertTrue(isValidRoutine(routine(exercises = listOf(exercise(note = "x".repeat(EXERCISE_NOTE_MAX))))))
        assertFalse(isValidRoutine(routine(exercises = listOf(exercise(note = "x".repeat(EXERCISE_NOTE_MAX + 1))))))
    }

    // ---------- series ----------

    private fun withSet(set: RoutineSet) = routine(exercises = listOf(exercise(sets = listOf(set))))

    @Test
    fun reps_limits() {
        assertFalse(isValidRoutine(withSet(RoutineSet(0, 50_000))))
        assertTrue(isValidRoutine(withSet(RoutineSet(REPS_MAX, 50_000))))
        assertFalse(isValidRoutine(withSet(RoutineSet(REPS_MAX + 1, 50_000))))
    }

    @Test
    fun weight_limits() {
        assertTrue(isValidRoutine(withSet(RoutineSet(10, 0))))
        assertFalse(isValidRoutine(withSet(RoutineSet(10, -1))))
        assertFalse(isValidRoutine(withSet(RoutineSet(10, MAX_WEIGHT_GRAMS + 1))))
    }

    // ---------- copyName ----------

    @Test
    fun copyName_addsSuffix() {
        assertEquals("Pierna A (copia)", copyName("Pierna A"))
    }

    @Test
    fun copyName_neverExceedsMaximum() {
        val copy = copyName("x".repeat(ROUTINE_NAME_MAX))

        assertEquals(ROUTINE_NAME_MAX, copy.length)
        assertTrue(copy.endsWith(" (copia)"))
    }
}
