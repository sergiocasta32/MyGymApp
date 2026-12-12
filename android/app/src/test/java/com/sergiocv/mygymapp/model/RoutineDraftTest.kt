package com.sergiocv.mygymapp.model

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoutineDraftTest {

    private val empty = RoutineDraft()

    /** Borrador con nombre y los ejercicios [ids] recién añadidos (keys 0, 1, 2…). */
    private fun draft(vararg ids: String, name: String = "Pierna") =
        empty.withName(name).addExercises(ids.toList())

    private fun RoutineDraft.exercise(key: Long) = exercises.single { it.key == key }

    private fun RoutineDraft.valid(): Routine = (check() as DraftCheck.Valid).routine

    private fun RoutineDraft.errors(): DraftErrors = (check() as DraftCheck.Invalid).errors

    // ---------- añadir ejercicios ----------

    @Test
    fun addExercises_usesDefaults() {
        val d = draft("a", "b")

        assertEquals(listOf("a", "b"), d.exercises.map { it.exerciseId })
        assertEquals(listOf(0L, 1L), d.exercises.map { it.key })
        assertEquals(2L, d.nextKey)
        d.exercises.forEach {
            assertEquals(DEFAULT_REST_SEC, it.restSec)
            assertEquals("", it.note)
            assertEquals(List(DEFAULT_SETS) { SetDraft(DEFAULT_REPS, DEFAULT_WEIGHT) }, it.sets)
        }
    }

    @Test
    fun sameExerciseTwice_isTwoCards() {
        val d = draft("a", "a")

        assertEquals(2, d.exercises.size)
        assertEquals(setOf(0L, 1L), d.exercises.map { it.key }.toSet())
    }

    @Test
    fun keysKeepGrowing_afterRemoving() {
        val d = draft("a", "b").removeExercise(1).addExercises(listOf("c"))

        assertEquals(listOf(0L, 2L), d.exercises.map { it.key })
    }

    // ---------- series ----------

    @Test
    fun addSet_copiesLastSet() {
        val d = draft("a").withReps(0, 2, "12").withWeight(0, 2, "60").addSet(0)

        assertEquals(4, d.exercise(0).sets.size)
        assertEquals(SetDraft("12", "60"), d.exercise(0).sets.last())
    }

    @Test
    fun addSet_stopsAtMaximum() {
        var d = draft("a")
        repeat(EXERCISE_SETS_MAX + 5) { d = d.addSet(0) }

        assertEquals(EXERCISE_SETS_MAX, d.exercise(0).sets.size)
    }

    @Test
    fun removeSet_removesTheGivenOne() {
        val d = draft("a").withReps(0, 1, "8").removeSet(0, 0)

        assertEquals(listOf("8", "10"), d.exercise(0).sets.map { it.reps })
    }

    @Test
    fun removeSet_keepsTheLastOne() {
        val d = draft("a").removeSet(0, 0).removeSet(0, 0).removeSet(0, 0)

        assertEquals(1, d.exercise(0).sets.size)
    }

    @Test
    fun weightText_isKeptAsTyped() {
        assertEquals("82,", draft("a").withWeight(0, 0, "82,").exercise(0).sets[0].weight)
    }

    // ---------- orden y quitar ----------

    @Test
    fun moveDown_swapsWithNext() {
        assertEquals(listOf("b", "a", "c"), draft("a", "b", "c").moveDown(0).exercises.map { it.exerciseId })
    }

    @Test
    fun moveUp_swapsWithPrevious() {
        assertEquals(listOf("a", "c", "b"), draft("a", "b", "c").moveUp(2).exercises.map { it.exerciseId })
    }

    @Test
    fun moveAtTheEdges_doesNothing() {
        val d = draft("a", "b")

        assertEquals(d, d.moveUp(0))
        assertEquals(d, d.moveDown(1))
    }

    @Test
    fun removeExercise_byKey() {
        assertEquals(listOf("a", "c"), draft("a", "b", "c").removeExercise(1).exercises.map { it.exerciseId })
    }

    @Test
    fun restAndNote() {
        val e = draft("a").withRest(0, 120).withNote(0, "Espalda recta").exercise(0)

        assertEquals(120, e.restSec)
        assertEquals("Espalda recta", e.note)
    }

    // ---------- check ----------

    @Test
    fun check_validBuildsRoutine() {
        val routine = draft("a", name = "  Pierna A  ")
            .withWeight(0, 0, "82,5")
            .withNote(0, "  agarre cerrado ")
            .valid()

        assertEquals("Pierna A", routine.name)
        assertEquals("agarre cerrado", routine.exercises[0].note)
        assertEquals(RoutineSet(10, 82_500), routine.exercises[0].sets[0])
        assertEquals(RoutineSet(10, 0), routine.exercises[0].sets[1])
        assertEquals(DEFAULT_REST_SEC, routine.exercises[0].restSec)
    }

    @Test
    fun check_emptyWeight_isZero() {
        assertEquals(0L, draft("a").withWeight(0, 0, "").valid().exercises[0].sets[0].weightGrams)
    }

    @Test
    fun check_invalidReps_markTheField() {
        listOf("0", "", "abc", "1000").forEach { reps ->
            val errors = draft("a").withReps(0, 1, reps).errors()

            assertEquals("reps '$reps'", setOf(FieldRef(0, 1, SetField.REPS)), errors.invalidFields)
        }
    }

    @Test
    fun check_invalidWeight_marksTheField() {
        val errors = draft("a").withWeight(0, 2, "1.000,5").errors()

        assertEquals(setOf(FieldRef(0, 2, SetField.WEIGHT)), errors.invalidFields)
    }

    @Test
    fun check_blankName() {
        assertTrue(draft("a", name = "  ").errors().nameMissing)
    }

    @Test
    fun check_noExercises() {
        assertTrue(empty.withName("Pierna").errors().noExercises)
    }

    @Test
    fun errorMessage_priority() {
        val all = DraftErrors(nameMissing = true, noExercises = true, invalidFields = setOf(FieldRef(0, 0, SetField.REPS)))

        assertEquals("Ponle un nombre a la rutina", errorMessageOf(all))
        assertEquals("Añade al menos un ejercicio", errorMessageOf(all.copy(nameMissing = false)))
        assertEquals("Revisa los campos marcados", errorMessageOf(all.copy(nameMissing = false, noExercises = false)))
    }

    // ---------- desde una rutina guardada ----------

    @Test
    fun fromRoutine_roundTrip() {
        val routine = Routine(
            id = "r1",
            name = "Empuje",
            exercises = listOf(
                RoutineExercise("bench", restSec = 120, note = "Pausa abajo", sets = listOf(RoutineSet(8, 82_500), RoutineSet(6, 90_000))),
                RoutineExercise("dips", restSec = 90, note = "", sets = listOf(RoutineSet(12, 0))),
            ),
            updatedAtMs = 123L,
        )

        val draft = RoutineDraft.from(routine)

        assertEquals("r1", draft.routineId)
        assertEquals(SetDraft("8", "82,5"), draft.exercises[0].sets[0])
        assertEquals(routine.copy(updatedAtMs = null), draft.valid())
    }

    // ---------- cambios sin guardar ----------

    @Test
    fun sameContent_ignoresKeys() {
        val a = draft("x", "y")
        val b = empty.addExercises(listOf("z")).removeExercise(0).withName("Pierna").addExercises(listOf("x", "y"))

        assertTrue(a.sameContentAs(b))
    }

    @Test
    fun differentReps_isNotSameContent() {
        val a = draft("x")

        assertFalse(a.sameContentAs(a.withReps(0, 0, "11")))
    }

    // ---------- sobrevivir a la muerte del proceso ----------

    @Test
    fun survivesJsonRoundTrip() {
        val d = draft("a", "b").withWeight(1, 0, "82,").withNote(0, "nota")

        assertEquals(d, Json.decodeFromString<RoutineDraft>(Json.encodeToString(d)))
    }
}
