package com.sergiocv.mygymapp.model

import kotlinx.serialization.Serializable

// Valores de un ejercicio recién añadido al editor.
const val DEFAULT_SETS = 3
const val DEFAULT_REPS = "10"
const val DEFAULT_WEIGHT = "0"
const val DEFAULT_REST_SEC = 90

/** Una serie tal como está escrita en el editor: texto, para poder guardar "82," a medio escribir. */
@Serializable
data class SetDraft(val reps: String, val weight: String)

/** @param key identifica la tarjeta en el editor: el mismo ejercicio puede aparecer dos veces. */
@Serializable
data class ExerciseDraft(
    val key: Long,
    val exerciseId: String,
    val restSec: Int,
    val note: String,
    val sets: List<SetDraft>,
)

/**
 * La rutina mientras se edita. Es @Serializable para guardarla en SavedStateHandle y que
 * sobreviva a que Android cierre la app. Solo se convierte en [Routine] al guardar ([check]).
 *
 * @param routineId null si es una rutina nueva.
 * @param nextKey siguiente key libre para una tarjeta nueva.
 */
@Serializable
data class RoutineDraft(
    val routineId: String? = null,
    val name: String = "",
    val exercises: List<ExerciseDraft> = emptyList(),
    val nextKey: Long = 0,
) {
    companion object {
        /** Borrador para editar una rutina ya guardada. */
        fun from(routine: Routine): RoutineDraft = RoutineDraft(
            routineId = routine.id,
            name = routine.name,
            exercises = routine.exercises.mapIndexed { index, exercise ->
                ExerciseDraft(
                    key = index.toLong(),
                    exerciseId = exercise.exerciseId,
                    restSec = exercise.restSec,
                    note = exercise.note,
                    sets = exercise.sets.map { SetDraft(it.reps.toString(), gramsToInput(it.weightGrams)) },
                )
            },
            nextKey = routine.exercises.size.toLong(),
        )
    }
}

// ---------- Operaciones: cada una devuelve un borrador nuevo (el original no cambia) ----------

fun RoutineDraft.withName(name: String): RoutineDraft = copy(name = name)

/** Añade los ejercicios al final, con los valores por defecto. */
fun RoutineDraft.addExercises(ids: List<String>): RoutineDraft {
    var key = nextKey
    val added = ids.map { id ->
        ExerciseDraft(
            key = key++,
            exerciseId = id,
            restSec = DEFAULT_REST_SEC,
            note = "",
            sets = List(DEFAULT_SETS) { SetDraft(DEFAULT_REPS, DEFAULT_WEIGHT) },
        )
    }
    return copy(exercises = exercises + added, nextKey = key)
}

fun RoutineDraft.removeExercise(key: Long): RoutineDraft = copy(exercises = exercises.filterNot { it.key == key })

fun RoutineDraft.moveUp(key: Long): RoutineDraft = move(key, offset = -1)

fun RoutineDraft.moveDown(key: Long): RoutineDraft = move(key, offset = 1)

/** Copia la última serie (lo normal es repetir peso y repeticiones). Como mucho [EXERCISE_SETS_MAX]. */
fun RoutineDraft.addSet(key: Long): RoutineDraft = updateExercise(key) { exercise ->
    if (exercise.sets.size >= EXERCISE_SETS_MAX) {
        exercise
    } else {
        exercise.copy(sets = exercise.sets + (exercise.sets.lastOrNull() ?: SetDraft(DEFAULT_REPS, DEFAULT_WEIGHT)))
    }
}

/** Quita una serie, salvo que sea la única. */
fun RoutineDraft.removeSet(key: Long, setIndex: Int): RoutineDraft = updateExercise(key) { exercise ->
    if (exercise.sets.size <= 1 || setIndex !in exercise.sets.indices) {
        exercise
    } else {
        exercise.copy(sets = exercise.sets.filterIndexed { index, _ -> index != setIndex })
    }
}

fun RoutineDraft.withReps(key: Long, setIndex: Int, text: String): RoutineDraft =
    updateSet(key, setIndex) { it.copy(reps = text) }

fun RoutineDraft.withWeight(key: Long, setIndex: Int, text: String): RoutineDraft =
    updateSet(key, setIndex) { it.copy(weight = text) }

fun RoutineDraft.withRest(key: Long, restSec: Int): RoutineDraft = updateExercise(key) { it.copy(restSec = restSec) }

fun RoutineDraft.withNote(key: Long, note: String): RoutineDraft = updateExercise(key) { it.copy(note = note) }

private fun RoutineDraft.updateExercise(key: Long, transform: (ExerciseDraft) -> ExerciseDraft): RoutineDraft =
    copy(exercises = exercises.map { if (it.key == key) transform(it) else it })

private fun RoutineDraft.updateSet(key: Long, setIndex: Int, transform: (SetDraft) -> SetDraft): RoutineDraft =
    updateExercise(key) { exercise ->
        exercise.copy(sets = exercise.sets.mapIndexed { index, set -> if (index == setIndex) transform(set) else set })
    }

/** Intercambia el ejercicio [key] con el de al lado; en los extremos no hace nada. */
private fun RoutineDraft.move(key: Long, offset: Int): RoutineDraft {
    val from = exercises.indexOfFirst { it.key == key }
    val to = from + offset
    if (from < 0 || to !in exercises.indices) return this
    val reordered = exercises.toMutableList().apply { this[from] = this[to].also { this[to] = this[from] } }
    return copy(exercises = reordered)
}

// ---------- Validación ----------

enum class SetField { REPS, WEIGHT }

/** Un campo concreto del editor: serie [setIndex] del ejercicio [exerciseKey]. */
data class FieldRef(val exerciseKey: Long, val setIndex: Int, val field: SetField)

data class DraftErrors(
    val nameMissing: Boolean,
    val noExercises: Boolean,
    val invalidFields: Set<FieldRef>,
)

sealed interface DraftCheck {
    data class Valid(val routine: Routine) : DraftCheck
    data class Invalid(val errors: DraftErrors) : DraftCheck
}

/**
 * Convierte el borrador en una [Routine] lista para guardar, o dice qué falla.
 * Peso vacío = 0 (peso corporal). Nombre y notas, sin espacios en los extremos.
 */
fun RoutineDraft.check(): DraftCheck {
    val invalidFields = mutableSetOf<FieldRef>()
    val routineExercises = exercises.map { exercise ->
        RoutineExercise(
            exerciseId = exercise.exerciseId,
            restSec = exercise.restSec,
            note = exercise.note.trim(),
            sets = exercise.sets.mapIndexed { index, set ->
                val reps = set.reps.trim().toIntOrNull()?.takeIf { it in 1..REPS_MAX }
                val weight = if (set.weight.isBlank()) 0L else parseKgToGrams(set.weight)
                if (reps == null) invalidFields += FieldRef(exercise.key, index, SetField.REPS)
                if (weight == null) invalidFields += FieldRef(exercise.key, index, SetField.WEIGHT)
                RoutineSet(reps = reps ?: 0, weightGrams = weight ?: 0)
            },
        )
    }
    val trimmedName = name.trim()
    val errors = DraftErrors(
        nameMissing = trimmedName.isEmpty(),
        noExercises = exercises.isEmpty(),
        invalidFields = invalidFields,
    )
    if (errors.nameMissing || errors.noExercises || invalidFields.isNotEmpty()) return DraftCheck.Invalid(errors)
    return DraftCheck.Valid(Routine(id = routineId.orEmpty(), name = trimmedName, exercises = routineExercises))
}

/** El mensaje más importante primero: sin nombre, sin ejercicios, campos mal escritos. */
fun errorMessageOf(errors: DraftErrors): String = when {
    errors.nameMissing -> "Ponle un nombre a la rutina"
    errors.noExercises -> "Añade al menos un ejercicio"
    else -> "Revisa los campos marcados"
}

/**
 * ¿Mismo contenido? Para saber si hay cambios sin guardar. No mira las keys: quitar y
 * volver a añadir el mismo ejercicio deja la rutina igual.
 */
fun RoutineDraft.sameContentAs(other: RoutineDraft): Boolean =
    name == other.name && exercises.map { it.withoutKey() } == other.exercises.map { it.withoutKey() }

private fun ExerciseDraft.withoutKey(): ExerciseDraft = copy(key = 0)
