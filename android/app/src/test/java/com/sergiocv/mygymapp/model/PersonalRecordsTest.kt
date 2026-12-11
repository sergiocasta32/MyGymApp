package com.sergiocv.mygymapp.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalRecordsTest {

    private val dec1: LocalDate = LocalDate.of(2026, 12, 1)
    private val dec3: LocalDate = LocalDate.of(2026, 12, 3)
    private val dec5: LocalDate = LocalDate.of(2026, 12, 5)

    private fun workout(date: LocalDate, vararg exercises: WorkoutExercise) =
        Workout(id = date.toString(), date = date, routineId = null, exercises = exercises.toList())

    private fun squat(vararg sets: WorkoutSet) = WorkoutExercise("squat", sets.toList())

    private val noRecords = PersonalRecords(maxWeight = null, bestOneRepMax = null, maxVolume = null)

    @Test
    fun noWorkouts_noRecords() {
        assertEquals(noRecords, personalRecords("squat", emptyList()))
    }

    @Test
    fun eachRecord_keepsItsOwnDate() {
        val workouts = listOf(
            workout(dec1, squat(WorkoutSet(5, 100_000, true))),
            workout(dec3, squat(WorkoutSet(1, 110_000, true), WorkoutSet(3, 100_000, false))),
        )

        val records = personalRecords("squat", workouts)

        assertEquals(RecordValue(110_000, dec3), records.maxWeight)
        assertEquals(RecordValue(116_667, dec1), records.bestOneRepMax)
        assertEquals(RecordValue(500_000, dec1), records.maxVolume)
    }

    @Test
    fun tie_keepsTheEarliestDate_evenIfListIsUnordered() {
        val workouts = listOf(
            workout(dec5, squat(WorkoutSet(5, 100_000, true))),
            workout(dec1, squat(WorkoutSet(5, 100_000, true))),
        )

        val records = personalRecords("squat", workouts)

        assertEquals(dec1, records.maxWeight?.date)
        assertEquals(dec1, records.bestOneRepMax?.date)
        assertEquals(dec1, records.maxVolume?.date)
    }

    @Test
    fun sameExerciseTwiceInAWorkout_addsItsVolume() {
        val workouts = listOf(
            workout(dec1, squat(WorkoutSet(5, 100_000, true)), squat(WorkoutSet(5, 60_000, true))),
        )

        assertEquals(RecordValue(800_000, dec1), personalRecords("squat", workouts).maxVolume)
    }

    @Test
    fun otherExercises_doNotCount() {
        val workouts = listOf(
            workout(dec1, WorkoutExercise("bench", listOf(WorkoutSet(5, 200_000, true)))),
        )

        assertEquals(noRecords, personalRecords("squat", workouts))
    }

    @Test
    fun exerciseWithoutDoneSets_noRecords() {
        val workouts = listOf(workout(dec1, squat(WorkoutSet(5, 100_000, false))))

        assertEquals(noRecords, personalRecords("squat", workouts))
    }
}
