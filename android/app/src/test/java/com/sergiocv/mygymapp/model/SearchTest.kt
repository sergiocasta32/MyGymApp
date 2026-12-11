package com.sergiocv.mygymapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchTest {

    private val benchPress = searchTextOf("Press de banca con barra", "barbell bench press")

    // ---------- normalizeForSearch ----------

    @Test
    fun normalize_removesAccentsCaseAndExtraSpaces() {
        assertEquals("jalon al pecho", normalizeForSearch("  Jalón   al PECHO "))
    }

    @Test
    fun normalize_removesAllSpanishAccents() {
        assertEquals("extension de cuadriceps", normalizeForSearch("Extensión de cuádriceps"))
    }

    @Test
    fun normalize_enye_becomesN() {
        assertEquals("munecas", normalizeForSearch("Muñecas"))
    }

    // ---------- matchesQuery ----------

    @Test
    fun match_spanishWordsInAnyOrder() {
        assertTrue(matchesQuery(benchPress, "banca press"))
    }

    @Test
    fun match_ignoresCaseAndExtraSpaces() {
        assertTrue(matchesQuery(benchPress, "  PRESS   Banca "))
    }

    @Test
    fun match_englishName() {
        assertTrue(matchesQuery(benchPress, "bench"))
    }

    @Test
    fun match_withoutTypingAccents() {
        assertTrue(matchesQuery(searchTextOf("Jalón al pecho", "cable pulldown"), "jalon"))
    }

    @Test
    fun match_withAccentsWhenNameHasNone() {
        assertTrue(matchesQuery(searchTextOf("Remo con barra", "barbell row"), "rémo"))
    }

    @Test
    fun noMatch_whenOneWordIsMissing() {
        assertFalse(matchesQuery(benchPress, "banca mancuerna"))
    }

    @Test
    fun match_emptyQuery_matchesEverything() {
        assertTrue(matchesQuery(benchPress, ""))
        assertTrue(matchesQuery(benchPress, "   "))
    }

    @Test
    fun match_withoutSpanishName_usesEnglish() {
        assertTrue(matchesQuery(searchTextOf(null, "lever pulldown"), "pulldown"))
    }
}
