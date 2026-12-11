package com.sergiocv.mygymapp.model

/**
 * Un ejercicio del catálogo, listo para la pantalla.
 * Las listas guardan los valores de la API en inglés; se traducen al mostrarlos
 * con [BodyPart.labelOf], [Equipment.labelOf] y [Muscle.labelOf].
 *
 * @param name nombre en español si hay traducción; si no, el inglés.
 * @param englishName nombre original de la API.
 * @param instructions pasos en inglés (no se traducen en la fase 1).
 */
data class Exercise(
    val id: String,
    val name: String,
    val englishName: String,
    val gifUrl: String,
    val bodyParts: List<String>,
    val equipments: List<String>,
    val targetMuscles: List<String>,
    val secondaryMuscles: List<String>,
    val instructions: List<String>,
)
