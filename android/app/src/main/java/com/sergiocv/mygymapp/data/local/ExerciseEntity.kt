package com.sergiocv.mygymapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Un ejercicio del catálogo tal como se guarda en Room (una fila de la tabla "exercises").
 * Las listas se guardan como texto JSON gracias a [Converters].
 *
 * @param nameEs nombre en español, o null si no hay traducción.
 * @param searchText nombres en español e inglés ya normalizados, para buscar sin recalcular.
 */
@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameEs: String?,
    val searchText: String,
    val gifUrl: String,
    val bodyParts: List<String>,
    val equipments: List<String>,
    val targetMuscles: List<String>,
    val secondaryMuscles: List<String>,
    val instructions: List<String>,
)
