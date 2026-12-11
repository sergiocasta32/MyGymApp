package com.sergiocv.mygymapp.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineTest {

    /** Rutina válida por defecto; cada test cambia solo lo que prueba. */
    private fun routine(
        name: String = "Pierna",
        sets: List<RoutineSet> = listOf(RoutineSet(reps = 10, weightGrams = 50_000, restSec = 90)),
    ) = Routine(id = "r1", name = name, exercises = listOf(RoutineExercise("squat", sets)))

    @Test
    fun valid_routine() {
        assertTrue(isValidRoutine(routine()))
    }

    @Test
    fun name_isTrimmedBeforeValidating() {
        assertTrue(isValidRoutine(routine(name = "  Pierna  ")))
    }

    @Test
    fun name_blank_isInvalid() {
        assertFalse(isValidRoutine(routine(name = "   ")))
    }

    @Test
    fun name_tooLong_isInvalid() {
        assertFalse(isValidRoutine(routine(name = "x".repeat(ROUTINE_NAME_MAX + 1))))
    }

    @Test
    fun name_atMaximum_isValid() {
        assertTrue(isValidRoutine(routine(name = "x".repeat(ROUTINE_NAME_MAX))))
    }

    @Test
    fun reps_zero_isInvalid() {
        assertFalse(isValidRoutine(routine(sets = listOf(RoutineSet(0, 50_000, 90)))))
    }

    @Test
    fun weight_negative_isInvalid() {
        assertFalse(isValidRoutine(routine(sets = listOf(RoutineSet(10, -1, 90)))))
    }

    @Test
    fun weight_zero_isValid() {
        assertTrue(isValidRoutine(routine(sets = listOf(RoutineSet(10, 0, 90)))))
    }

    @Test
    fun weight_aboveMaximum_isInvalid() {
        assertFalse(isValidRoutine(routine(sets = listOf(RoutineSet(10, MAX_WEIGHT_GRAMS + 1, 90)))))
    }

    @Test
    fun rest_negative_isInvalid() {
        assertFalse(isValidRoutine(routine(sets = listOf(RoutineSet(10, 0, -1)))))
    }
}
