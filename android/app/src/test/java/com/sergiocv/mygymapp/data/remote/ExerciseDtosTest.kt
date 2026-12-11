package com.sergiocv.mygymapp.data.remote

import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class ExerciseDtosTest {

    /** Respuesta real de GET /exercises?limit=1 (11/12/2026), con instrucciones recortadas. */
    private val realResponse = """
        {"success":true,"meta":{"total":1500,"hasNextPage":true,"hasPreviousPage":false,"nextCursor":"01qpYSe"},
         "data":[{"exerciseId":"01qpYSe","name":"upward facing dog",
                  "gifUrl":"https://static.exercisedb.dev/media/01qpYSe.gif",
                  "bodyParts":["back"],"equipments":["bodyweight"],"targetMuscles":["erector spinae"],
                  "secondaryMuscles":["deltoids","pectorals"],
                  "instructions":["Step:1 Position yourself face down on the floor."]}]}
    """.trimIndent()

    @Test
    fun decodesRealResponse() {
        val page = exerciseDbJson.decodeFromString<ExercisePageDto>(realResponse)

        assertEquals(1500, page.meta.total)
        assertEquals(true, page.meta.hasNextPage)
        assertEquals("01qpYSe", page.meta.nextCursor)
        assertEquals("upward facing dog", page.data[0].name)
        assertEquals(listOf("back"), page.data[0].bodyParts)
        assertEquals(listOf("deltoids", "pectorals"), page.data[0].secondaryMuscles)
    }

    /**
     * Una respuesta sin "meta" (p. ej. {"success":false,"error":"…"} en un mantenimiento) debe
     * fallar al decodificar: si no, parecería "no hay más páginas" y el catálogo quedaría a medias.
     */
    @Test(expected = SerializationException::class)
    fun responseWithoutMeta_isAnError() {
        exerciseDbJson.decodeFromString<ExercisePageDto>("""{"success":false,"error":"maintenance"}""")
    }

    @Test
    fun decodesExerciseWithMissingFields() {
        val page = exerciseDbJson.decodeFromString<ExercisePageDto>(
            """{"meta":{},"data":[{"exerciseId":"a","name":"x"}]}""",
        )

        val exercise = page.data[0]
        assertEquals("", exercise.gifUrl)
        assertEquals(emptyList<String>(), exercise.bodyParts)
        assertEquals(emptyList<String>(), exercise.instructions)
        assertNull(page.meta.total)
        assertFalse(page.meta.hasNextPage)
        assertNull(page.meta.nextCursor)
    }
}
