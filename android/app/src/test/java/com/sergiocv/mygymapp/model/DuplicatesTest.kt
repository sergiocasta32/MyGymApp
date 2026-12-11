package com.sergiocv.mygymapp.model

import org.junit.Assert.assertEquals
import org.junit.Test

/** La API tiene ejercicios repetidos (mismo nombre, músculo y material, otro id): la lista enseña uno. */
class DuplicatesTest {

    private fun exercise(
        id: String,
        name: String,
        englishName: String = name.lowercase(),
        target: String = "latissimus dorsi",
        equipment: String = "bodyweight",
    ) = Exercise(
        id = id,
        name = name,
        englishName = englishName,
        gifUrl = "",
        bodyParts = listOf("back"),
        equipments = listOf(equipment),
        targetMuscles = listOf(target),
        secondaryMuscles = emptyList(),
        instructions = emptyList(),
    )

    @Test
    fun sameNameMuscleAndEquipment_keepsOne() {
        val list = listOf(exercise("b", "Jalón"), exercise("a", "Jalón"))

        assertEquals(1, list.withoutDuplicates().size)
    }

    @Test
    fun prefersTheVersionWithCapitalizedEnglishName() {
        // Las entradas con nombre "Title Case" son las más recientes de la API.
        val list = listOf(
            exercise("a", "Abducción de cadera", englishName = "band seated hip abduction"),
            exercise("z", "Abducción de cadera", englishName = "Band Seated Hip Abduction"),
        )

        assertEquals("z", list.withoutDuplicates().single().id)
    }

    @Test
    fun otherwise_keepsTheSmallestId() {
        val list = listOf(exercise("k6t", "Jalón"), exercise("0I5", "Jalón"))

        assertEquals("0I5", list.withoutDuplicates().single().id)
    }

    @Test
    fun sameNameButDifferentMuscle_keepsBoth() {
        val list = listOf(exercise("a", "Estiramiento", target = "hamstrings"), exercise("b", "Estiramiento", target = "calves"))

        assertEquals(2, list.withoutDuplicates().size)
    }

    @Test
    fun keepsTheOriginalOrder() {
        val list = listOf(exercise("1", "Abdominales"), exercise("2", "Jalón"), exercise("3", "Abdominales"), exercise("4", "Remo"))

        assertEquals(listOf("1", "2", "4"), list.withoutDuplicates().map { it.id })
    }
}
