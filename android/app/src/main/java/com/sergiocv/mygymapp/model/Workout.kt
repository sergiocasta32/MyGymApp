package com.sergiocv.mygymapp.model

import java.time.LocalDate

/** Una serie del entreno. [done] = la usuaria la ha marcado como hecha. */
data class WorkoutSet(
    val reps: Int,
    val weightGrams: Long,
    val done: Boolean,
)

data class WorkoutExercise(
    val exerciseId: String,
    val sets: List<WorkoutSet>,
)

/** Un entreno de un día. [routineId] es null si se entrenó sin partir de una rutina. */
data class Workout(
    val id: String,
    val date: LocalDate,
    val routineId: String?,
    val exercises: List<WorkoutExercise>,
)

/** Todas las series con repeticiones > 0 y peso entre 0 y [MAX_WEIGHT_GRAMS]. */
fun isValidWorkout(workout: Workout): Boolean =
    workout.exercises.all { exercise ->
        exercise.sets.all { set -> set.reps > 0 && isValidWeightGrams(set.weightGrams) }
    }
