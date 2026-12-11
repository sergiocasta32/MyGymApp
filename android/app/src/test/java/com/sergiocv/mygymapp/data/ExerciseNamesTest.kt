package com.sergiocv.mygymapp.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseNamesTest {

    @Test
    fun parse_readsVersionAndNames() {
        val names = parseExerciseNames(
            """{"version":3,"names":{"EIeI8Vf":"Press de banca con barra"}}""",
        )

        assertEquals(3, names.version)
        assertEquals("Press de banca con barra", names.spanishNameOf("EIeI8Vf"))
        assertEquals(1, names.size)
    }

    @Test
    fun unknownId_hasNoSpanishName() {
        val names = parseExerciseNames("""{"version":1,"names":{}}""")

        assertNull(names.spanishNameOf("zzz"))
    }

    @Test
    fun parse_ignoresUnknownFields() {
        val names = parseExerciseNames("""{"version":1,"names":{},"comment":"x"}""")

        assertEquals(1, names.version)
    }

    /** El archivo real que va dentro de la app. Los tests se ejecutan desde la carpeta app/. */
    @Test
    fun realAsset_isValid() {
        val names = parseExerciseNames(File("src/main/assets/exercise_names_es.json").readText())

        assertTrue("version >= 1", names.version >= 1)
        names.allNames().forEach { (id, name) ->
            assertTrue("nombre vacío o con espacios en $id: '$name'", name.isNotBlank() && name == name.trim())
        }
    }
}
