package com.sergiocv.mygymapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeightTest {

    // ---------- parseKgToGrams ----------

    @Test
    fun parse_wholeKilos() {
        assertEquals(82_000L, parseKgToGrams("82"))
    }

    @Test
    fun parse_oneDecimalWithComma() {
        assertEquals(82_500L, parseKgToGrams("82,5"))
    }

    @Test
    fun parse_decimalWithDotAndSpaces() {
        assertEquals(82_500L, parseKgToGrams(" 82.5 "))
    }

    @Test
    fun parse_threeDecimals() {
        assertEquals(82_125L, parseKgToGrams("82,125"))
    }

    @Test
    fun parse_zero_isBodyweight() {
        assertEquals(0L, parseKgToGrams("0"))
    }

    @Test
    fun parse_maximumAllowed() {
        assertEquals(MAX_WEIGHT_GRAMS, parseKgToGrams("1000"))
    }

    @Test
    fun parse_aboveMaximum_isNull() {
        assertNull(parseKgToGrams("1000,001"))
    }

    @Test
    fun parse_fourDecimals_isNull() {
        assertNull(parseKgToGrams("82,1255"))
    }

    @Test
    fun parse_negative_isNull() {
        assertNull(parseKgToGrams("-5"))
    }

    @Test
    fun parse_thousandsSeparator_isNull() {
        assertNull(parseKgToGrams("1.000,5"))
    }

    @Test
    fun parse_text_isNull() {
        assertNull(parseKgToGrams("abc"))
    }

    @Test
    fun parse_empty_isNull() {
        assertNull(parseKgToGrams(""))
    }

    // ---------- formatGrams ----------

    @Test
    fun format_withDecimals() {
        assertEquals("82,5 kg", formatGrams(82_500))
    }

    @Test
    fun format_wholeKilos_hasNoDecimals() {
        assertEquals("80 kg", formatGrams(80_000))
    }

    @Test
    fun format_threeDecimals() {
        assertEquals("82,125 kg", formatGrams(82_125))
    }

    @Test
    fun format_zero() {
        assertEquals("0 kg", formatGrams(0))
    }

    // ---------- gramsToInput ----------

    @Test
    fun toInput_withDecimals() {
        assertEquals("82,5", gramsToInput(82_500))
    }

    @Test
    fun toInput_wholeKilos_hasNoDecimals() {
        assertEquals("80", gramsToInput(80_000))
    }
}
