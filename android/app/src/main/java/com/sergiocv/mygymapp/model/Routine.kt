package com.sergiocv.mygymapp.model

// Límites de una rutina. Las reglas de Firestore repiten los de primer nivel (nombre y
// número de ejercicios); el resto solo lo puede comprobar el cliente.
const val ROUTINE_NAME_MAX = 100
const val ROUTINE_EXERCISES_MAX = 50
const val EXERCISE_SETS_MAX = 20
const val EXERCISE_NOTE_MAX = 200
const val REST_SEC_MAX = 600
const val REPS_MAX = 999

private const val COPY_SUFFIX = " (copia)"

/** Una serie planificada: lo que se quiere hacer, no lo que se hizo. */
data class RoutineSet(
    val reps: Int,
    val weightGrams: Long,
)

/**
 * Un ejercicio de la rutina, como en Hevy: el descanso y la nota son del ejercicio,
 * no de cada serie. Guarda el id del catálogo, nunca el enlace del GIF.
 */
data class RoutineExercise(
    val exerciseId: String,
    val restSec: Int,
    val note: String,
    val sets: List<RoutineSet>,
)

/** @param updatedAtMs última modificación (para ordenar la lista); null si aún no se ha guardado. */
data class Routine(
    val id: String,
    val name: String,
    val exercises: List<RoutineExercise>,
    val updatedAtMs: Long? = null,
)

/** Todos los límites de arriba. El nombre se cuenta sin los espacios de los extremos. */
fun isValidRoutine(routine: Routine): Boolean =
    routine.name.trim().length in 1..ROUTINE_NAME_MAX &&
        routine.exercises.size in 1..ROUTINE_EXERCISES_MAX &&
        routine.exercises.all(::isValidRoutineExercise)

private fun isValidRoutineExercise(exercise: RoutineExercise): Boolean =
    exercise.restSec in 0..REST_SEC_MAX &&
        exercise.note.length <= EXERCISE_NOTE_MAX &&
        exercise.sets.size in 1..EXERCISE_SETS_MAX &&
        exercise.sets.all(::isValidRoutineSet)

private fun isValidRoutineSet(set: RoutineSet): Boolean =
    set.reps in 1..REPS_MAX && isValidWeightGrams(set.weightGrams)

/**
 * Nombre para una rutina duplicada: "Pierna A" → "Pierna A (copia)".
 * Si no cabe en [ROUTINE_NAME_MAX], se recorta el nombre original, nunca el sufijo.
 */
fun copyName(name: String): String =
    name.trim().take(ROUTINE_NAME_MAX - COPY_SUFFIX.length) + COPY_SUFFIX
