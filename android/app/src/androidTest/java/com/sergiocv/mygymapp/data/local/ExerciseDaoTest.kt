package com.sergiocv.mygymapp.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Se ejecuta en el móvil: Room necesita SQLite de Android. Base de datos en memoria, vacía en cada test. */
@RunWith(AndroidJUnit4::class)
class ExerciseDaoTest {

    private lateinit var database: CatalogDatabase
    private lateinit var dao: ExerciseDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            CatalogDatabase::class.java,
        ).build()
        dao = database.exerciseDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun exercise(
        id: String,
        bodyParts: List<String> = listOf("chest"),
        equipments: List<String> = listOf("barbell"),
    ) = ExerciseEntity(
        id = id,
        nameEn = "name $id",
        nameEs = null,
        searchText = "name $id",
        gifUrl = "https://static.exercisedb.dev/media/$id.gif",
        bodyParts = bodyParts,
        equipments = equipments,
        targetMuscles = emptyList(),
        secondaryMuscles = emptyList(),
        instructions = emptyList(),
    )

    @Test
    fun observe_byBodyPart() = runTest {
        dao.upsertAll(listOf(exercise("a", bodyParts = listOf("chest")), exercise("b", bodyParts = listOf("back"))))

        assertEquals(listOf("a"), dao.observe(bodyPart = "chest", equipment = null).first().map { it.id })
    }

    @Test
    fun observe_byEquipment() = runTest {
        dao.upsertAll(listOf(exercise("a", equipments = listOf("barbell")), exercise("b", equipments = listOf("dumbbell"))))

        assertEquals(listOf("b"), dao.observe(bodyPart = null, equipment = "dumbbell").first().map { it.id })
    }

    @Test
    fun observe_withoutFilters_returnsAll() = runTest {
        dao.upsertAll(listOf(exercise("a"), exercise("b")))

        assertEquals(setOf("a", "b"), dao.observe(null, null).first().map { it.id }.toSet())
    }

    /** "back" no debe encontrar un ejercicio que solo tiene "upper back". */
    @Test
    fun observe_matchesWholeValueOnly() = runTest {
        dao.upsertAll(listOf(exercise("a", bodyParts = listOf("upper back"))))

        assertEquals(emptyList<String>(), dao.observe(bodyPart = "back", equipment = null).first().map { it.id })
    }

    @Test
    fun upsert_sameIdTwice_keepsOne() = runTest {
        dao.upsertAll(listOf(exercise("a")))
        dao.upsertAll(listOf(exercise("a").copy(nameEs = "nuevo")))

        assertEquals(1, dao.count())
        assertEquals("nuevo", dao.observeById("a").first()?.nameEs)
    }

    @Test
    fun observeById_unknown_isNull() = runTest {
        assertNull(dao.observeById("zzz").first())
    }

    @Test
    fun savePage_savesExercisesAndState() = runTest {
        val state = SyncStateEntity(nextCursor = "b", total = 1500, complete = false, namesVersion = 1)

        dao.savePage(listOf(exercise("a"), exercise("b")), state)

        assertEquals(2, dao.count())
        assertEquals(state, dao.getSyncState())
    }

    @Test
    fun syncState_emptyDatabase_isNull() = runTest {
        assertNull(dao.getSyncState())
    }
}
