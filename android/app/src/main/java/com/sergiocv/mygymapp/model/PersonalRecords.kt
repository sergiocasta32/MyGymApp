package com.sergiocv.mygymapp.model

import java.time.LocalDate

/** Un récord: cuánto (en gramos) y el día que se consiguió. */
data class RecordValue(val grams: Long, val date: LocalDate)

/** Récords de un ejercicio. null = todavía no hay ninguna serie hecha de ese ejercicio. */
data class PersonalRecords(
    val maxWeight: RecordValue?,
    val bestOneRepMax: RecordValue?,
    val maxVolume: RecordValue?,
)

/**
 * Récords de [exerciseId] a partir de [workouts], contando solo las series hechas.
 * Los entrenos se recorren del más antiguo al más nuevo y un récord solo cambia si se
 * supera estrictamente: en un empate se queda la primera vez que se consiguió.
 */
fun personalRecords(exerciseId: String, workouts: List<Workout>): PersonalRecords {
    var maxWeight: RecordValue? = null
    var bestOneRepMax: RecordValue? = null
    var maxVolume: RecordValue? = null

    for (workout in workouts.sortedBy { it.date }) {
        // Si el ejercicio aparece varias veces en el entreno, sus series se juntan.
        val doneSets = workout.exercises
            .filter { it.exerciseId == exerciseId }
            .flatMap { it.sets }
            .filter { it.done }
        if (doneSets.isEmpty()) continue

        val date = workout.date
        maxWeight = best(maxWeight, RecordValue(doneSets.maxOf { it.weightGrams }, date))
        bestOneRepMax = best(bestOneRepMax, RecordValue(doneSets.maxOf(::estimatedOneRepMaxGrams), date))
        maxVolume = best(maxVolume, RecordValue(volumeGrams(doneSets), date))
    }
    return PersonalRecords(maxWeight, bestOneRepMax, maxVolume)
}

/** El récord nuevo sustituye al actual solo si lo supera; en un empate gana el actual (más antiguo). */
private fun best(current: RecordValue?, candidate: RecordValue): RecordValue =
    if (current == null || candidate.grams > current.grams) candidate else current
