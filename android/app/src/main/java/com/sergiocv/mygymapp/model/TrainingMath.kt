package com.sergiocv.mygymapp.model

import kotlin.math.roundToLong

/** Volumen = suma de repeticiones × peso, solo de las series hechas. En gramos. */
fun volumeGrams(sets: List<WorkoutSet>): Long =
    sets.filter { it.done }.sumOf { it.reps * it.weightGrams }

/** Volumen de todo el entreno: la suma de sus ejercicios. */
fun Workout.volumeGrams(): Long = exercises.sumOf { volumeGrams(it.sets) }

/**
 * 1RM estimado (el peso que podrías levantar una sola vez) con la fórmula de Epley:
 * peso × (1 + reps / 30). Con 1 repetición, el 1RM es el propio peso.
 */
fun estimatedOneRepMaxGrams(set: WorkoutSet): Long =
    if (set.reps == 1) set.weightGrams
    else (set.weightGrams * (1 + set.reps / 30.0)).roundToLong()
