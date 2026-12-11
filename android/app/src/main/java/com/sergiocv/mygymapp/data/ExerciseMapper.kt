package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.local.ExerciseEntity
import com.sergiocv.mygymapp.data.remote.ExerciseDto
import com.sergiocv.mygymapp.model.Exercise
import com.sergiocv.mygymapp.model.searchTextOf

// Conversiones entre las tres formas de un ejercicio:
// ExerciseDto (API) → ExerciseEntity (Room) → Exercise (pantalla).

/** De la API a Room: añade el nombre en español (si lo hay) y el texto de búsqueda. */
fun ExerciseDto.toEntity(names: ExerciseNames): ExerciseEntity =
    ExerciseEntity(
        id = exerciseId,
        nameEn = name,
        nameEs = null,
        searchText = "",
        gifUrl = gifUrl,
        bodyParts = bodyParts,
        equipments = equipments,
        targetMuscles = targetMuscles,
        secondaryMuscles = secondaryMuscles,
        instructions = instructions,
    ).withNames(names)

/** Recalcula el nombre en español y el texto de búsqueda con una tabla de traducciones (nueva o no). */
fun ExerciseEntity.withNames(names: ExerciseNames): ExerciseEntity {
    val spanish = names.spanishNameOf(id)
    return copy(nameEs = spanish, searchText = searchTextOf(spanish, nameEn))
}

/** De Room a la pantalla: el nombre visible es el español si existe; si no, el inglés. */
fun ExerciseEntity.toExercise(): Exercise =
    Exercise(
        id = id,
        name = nameEs ?: nameEn,
        englishName = nameEn,
        gifUrl = gifUrl,
        bodyParts = bodyParts,
        equipments = equipments,
        targetMuscles = targetMuscles,
        secondaryMuscles = secondaryMuscles,
        instructions = instructions,
    )
