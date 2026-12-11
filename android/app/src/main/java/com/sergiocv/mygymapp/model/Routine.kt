package com.sergiocv.mygymapp.model

/** Longitud máxima del nombre de una rutina (igual que las futuras reglas de Firestore). */
const val ROUTINE_NAME_MAX = 100

/** Una serie planificada: lo que se quiere hacer, no lo que se hizo. */
data class RoutineSet(
    val reps: Int,
    val weightGrams: Long,
    val restSec: Int,
)

/** Un ejercicio de la rutina. Guarda el id del catálogo, nunca el enlace del GIF. */
data class RoutineExercise(
    val exerciseId: String,
    val sets: List<RoutineSet>,
)

data class Routine(
    val id: String,
    val name: String,
    val exercises: List<RoutineExercise>,
)

/** Nombre de 1–100 caracteres (sin contar espacios de los extremos) y todas las series válidas. */
fun isValidRoutine(routine: Routine): Boolean =
    routine.name.trim().length in 1..ROUTINE_NAME_MAX &&
        routine.exercises.all { exercise -> exercise.sets.all(::isValidRoutineSet) }

private fun isValidRoutineSet(set: RoutineSet): Boolean =
    set.reps > 0 && isValidWeightGrams(set.weightGrams) && set.restSec >= 0
