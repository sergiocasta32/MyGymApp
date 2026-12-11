package com.sergiocv.mygymapp.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TrainingMathTest {

    // ---------- volumen ----------

    @Test
    fun volume_countsOnlyDoneSets() {
        val sets = listOf(
            WorkoutSet(reps = 10, weightGrams = 60_000, done = true),
            WorkoutSet(reps = 8, weightGrams = 60_000, done = true),
            WorkoutSet(reps = 8, weightGrams = 60_000, done = false),
        )
        assertEquals(1_080_000L, volumeGrams(sets))
    }

    @Test
    fun volume_noSets_isZero() {
        assertEquals(0L, volumeGrams(emptyList()))
    }

    @Test
    fun workoutVolume_addsAllExercises() {
        val workout = Workout(
            id = "w1",
            date = LocalDate.of(2026, 12, 1),
            routineId = null,
            exercises = listOf(
                WorkoutExercise("squat", listOf(WorkoutSet(5, 100_000, true))),
                WorkoutExercise("bench", listOf(WorkoutSet(10, 50_000, true))),
            ),
        )
        assertEquals(1_000_000L, workout.volumeGrams())
    }

    // ---------- 1RM estimado (Epley) ----------

    @Test
    fun oneRepMax_epleyRounded() {
        // 100 kg × (1 + 5/30) = 116,666… kg → 116 667 g
        assertEquals(116_667L, estimatedOneRepMaxGrams(WorkoutSet(5, 100_000, true)))
    }

    @Test
    fun oneRepMax_singleRep_isTheWeight() {
        assertEquals(100_000L, estimatedOneRepMaxGrams(WorkoutSet(1, 100_000, true)))
    }
}
