package com.sergiocv.mygymapp.model

import java.time.LocalDate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutTest {

    /** Entreno válido por defecto; cada test cambia solo las series. */
    private fun workout(
        sets: List<WorkoutSet> = listOf(WorkoutSet(reps = 5, weightGrams = 100_000, done = true)),
    ) = Workout(
        id = "w1",
        date = LocalDate.of(2026, 12, 1),
        routineId = "r1",
        exercises = listOf(WorkoutExercise("squat", sets)),
    )

    @Test
    fun valid_workout() {
        assertTrue(isValidWorkout(workout()))
    }

    @Test
    fun reps_zero_isInvalid() {
        assertFalse(isValidWorkout(workout(sets = listOf(WorkoutSet(0, 50_000, false)))))
    }

    @Test
    fun weight_aboveMaximum_isInvalid() {
        assertFalse(isValidWorkout(workout(sets = listOf(WorkoutSet(5, MAX_WEIGHT_GRAMS + 1, true)))))
    }

    @Test
    fun weight_negative_isInvalid() {
        assertFalse(isValidWorkout(workout(sets = listOf(WorkoutSet(5, -1, true)))))
    }

    @Test
    fun withoutRoutine_isValid() {
        assertTrue(isValidWorkout(workout().copy(routineId = null)))
    }
}
