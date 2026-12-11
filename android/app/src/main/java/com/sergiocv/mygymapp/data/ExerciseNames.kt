package com.sergiocv.mygymapp.data

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Nombre del archivo dentro de app/src/main/assets/. */
private const val ASSET_FILE = "exercise_names_es.json"

/**
 * Tabla de traducciones: id del ejercicio → nombre en español.
 * [version] sube cada vez que se corrigen o añaden nombres, para que la app
 * recalcule los nombres que ya tiene guardados.
 */
class ExerciseNames(val version: Int, private val names: Map<String, String>) {

    val size: Int get() = names.size

    /** Nombre en español, o null si ese ejercicio todavía no está traducido. */
    fun spanishNameOf(id: String): String? = names[id]

    fun allNames(): Map<String, String> = names
}

/** Forma exacta del JSON. Solo se usa para leerlo; fuera de este archivo se usa [ExerciseNames]. */
@Serializable
private data class ExerciseNamesFile(
    val version: Int,
    val names: Map<String, String> = emptyMap(),
)

private val json = Json { ignoreUnknownKeys = true }

fun parseExerciseNames(text: String): ExerciseNames {
    val file = json.decodeFromString<ExerciseNamesFile>(text)
    return ExerciseNames(file.version, file.names)
}

/** Lee la tabla incluida en la app. Lee un archivo: llamarlo fuera del hilo principal. */
fun loadExerciseNames(context: Context): ExerciseNames =
    context.assets.open(ASSET_FILE).bufferedReader().use { parseExerciseNames(it.readText()) }
