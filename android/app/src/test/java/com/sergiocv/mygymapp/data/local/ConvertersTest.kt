package com.sergiocv.mygymapp.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun list_roundTrip() {
        val list = listOf("upper arms", "chest")

        assertEquals(list, converters.toList(converters.fromList(list)))
    }

    @Test
    fun emptyList_roundTrip() {
        assertEquals(emptyList<String>(), converters.toList(converters.fromList(emptyList())))
    }

    @Test
    fun textWithQuotesAndCommas_roundTrip() {
        val list = listOf("Step:1 Hold the bar, \"tight\".")

        assertEquals(list, converters.toList(converters.fromList(list)))
    }

    /** Los filtros del DAO buscan '"valor"' dentro de la columna: cada valor va entre comillas. */
    @Test
    fun fromList_quotesEachValue() {
        assertEquals("""["back","upper back"]""", converters.fromList(listOf("back", "upper back")))
    }
}
