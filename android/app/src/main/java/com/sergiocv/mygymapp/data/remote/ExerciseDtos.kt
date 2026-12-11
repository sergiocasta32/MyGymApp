package com.sergiocv.mygymapp.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Configuración JSON para la API: ignora los campos que no usamos ("success",
 * "hasPreviousPage"…) en vez de fallar. La comparten Retrofit y los tests.
 */
val exerciseDbJson = Json { ignoreUnknownKeys = true }

/**
 * Un ejercicio tal como lo manda la API (DTO = Data Transfer Object: solo transporta datos).
 * Los valores por defecto evitan que un ejercicio incompleto tumbe la descarga entera.
 */
@Serializable
data class ExerciseDto(
    val exerciseId: String,
    val name: String,
    val gifUrl: String = "",
    val bodyParts: List<String> = emptyList(),
    val equipments: List<String> = emptyList(),
    val targetMuscles: List<String> = emptyList(),
    val secondaryMuscles: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
)

/** Datos de la paginación. [nextCursor] es el id que hay que pasar en "after" para seguir. */
@Serializable
data class PageMetaDto(
    val total: Int? = null,
    val hasNextPage: Boolean = false,
    val nextCursor: String? = null,
)

/**
 * Respuesta de GET /exercises: una tanda de ejercicios y su paginación.
 * [meta] es obligatorio a propósito: una respuesta sin él (un error o un mantenimiento) debe
 * fallar al decodificar, no parecer "no hay más páginas".
 */
@Serializable
data class ExercisePageDto(
    val meta: PageMetaDto,
    val data: List<ExerciseDto> = emptyList(),
)
