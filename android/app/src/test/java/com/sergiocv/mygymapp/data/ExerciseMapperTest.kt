package com.sergiocv.mygymapp.data

import com.sergiocv.mygymapp.data.remote.ExerciseDto
import com.sergiocv.mygymapp.model.searchTextOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseMapperTest {

    private val names = ExerciseNames(version = 1, names = mapOf("EIeI8Vf" to "Press de banca libre"))

    private fun dto(id: String, name: String) = ExerciseDto(
        exerciseId = id,
        name = name,
        gifUrl = "https://static.exercisedb.dev/media/$id.gif",
        bodyParts = listOf("chest"),
        equipments = listOf("barbell"),
        targetMuscles = listOf("pectorals"),
        secondaryMuscles = listOf("triceps"),
        instructions = listOf("Step:1 Lie on the bench."),
    )

    @Test
    fun toEntity_addsSpanishNameAndSearchText() {
        val entity = dto("EIeI8Vf", "barbell bench press").toEntity(names)

        assertEquals("Press de banca libre", entity.nameEs)
        assertEquals("barbell bench press", entity.nameEn)
        assertEquals(searchTextOf("Press de banca libre", "barbell bench press"), entity.searchText)
        assertEquals(listOf("chest"), entity.bodyParts)
        assertEquals(listOf("triceps"), entity.secondaryMuscles)
    }

    @Test
    fun toEntity_withoutTranslation_hasNoSpanishName() {
        val entity = dto("zzz", "lever pulldown").toEntity(names)

        assertNull(entity.nameEs)
        assertEquals(searchTextOf(null, "lever pulldown"), entity.searchText)
    }

    @Test
    fun toExercise_usesSpanishName() {
        val exercise = dto("EIeI8Vf", "barbell bench press").toEntity(names).toExercise()

        assertEquals("Press de banca libre", exercise.name)
        assertEquals("barbell bench press", exercise.englishName)
        assertEquals("https://static.exercisedb.dev/media/EIeI8Vf.gif", exercise.gifUrl)
    }

    @Test
    fun toExercise_withoutTranslation_usesEnglishName() {
        assertEquals("lever pulldown", dto("zzz", "lever pulldown").toEntity(names).toExercise().name)
    }

    @Test
    fun withNames_recalculatesSpanishNameAndSearchText() {
        val old = dto("EIeI8Vf", "barbell bench press").toEntity(names).copy(nameEs = "viejo", searchText = "viejo")

        val updated = old.withNames(names)

        assertEquals("Press de banca libre", updated.nameEs)
        assertEquals(searchTextOf("Press de banca libre", "barbell bench press"), updated.searchText)
    }
}
