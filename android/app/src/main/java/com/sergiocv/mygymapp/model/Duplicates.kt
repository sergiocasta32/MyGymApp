package com.sergiocv.mygymapp.model

/** Lo que hace que dos ejercicios sean "el mismo" para la lista. */
private data class DuplicateKey(
    val name: String,
    val targetMuscles: List<String>,
    val equipments: List<String>,
)

/**
 * La API tiene ejercicios repetidos: mismo nombre, músculo principal y material, pero otro id
 * (y otro GIF). Mezcla dos versiones de su base de datos. Para la lista se deja uno por grupo:
 * - el de nombre inglés con mayúsculas ("Band Seated Hip Abduction"), que es la versión nueva;
 * - si empatan, el de id menor, para que siempre salga el mismo.
 * Conserva el orden original. Los ocultos siguen en Room: si una rutina apunta a uno, se encuentra.
 */
fun List<Exercise>.withoutDuplicates(): List<Exercise> {
    // LinkedHashMap recuerda el orden en que entró cada grupo, aunque luego se cambie su ejercicio.
    val chosen = LinkedHashMap<DuplicateKey, Exercise>()
    for (exercise in this) {
        val key = DuplicateKey(normalizeForSearch(exercise.name), exercise.targetMuscles, exercise.equipments)
        val current = chosen[key]
        if (current == null || isPreferred(exercise, over = current)) chosen[key] = exercise
    }
    return chosen.values.toList()
}

private fun isPreferred(candidate: Exercise, over: Exercise): Boolean {
    val candidateIsNew = candidate.englishName.any { it.isUpperCase() }
    val currentIsNew = over.englishName.any { it.isUpperCase() }
    if (candidateIsNew != currentIsNew) return candidateIsNew
    return candidate.id < over.id
}
