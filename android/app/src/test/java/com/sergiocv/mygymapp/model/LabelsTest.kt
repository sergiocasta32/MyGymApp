package com.sergiocv.mygymapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LabelsTest {

    @Test
    fun closedLists_haveAllApiValues() {
        assertEquals(10, BodyPart.entries.size)
        assertEquals(30, Equipment.entries.size)
        assertEquals(38, Muscle.entries.size)
    }

    @Test
    fun fromApi_ignoresCase() {
        assertEquals(BodyPart.CHEST, BodyPart.fromApi("Chest"))
        assertEquals(Equipment.EZ_BAR, Equipment.fromApi("ez BAR"))
    }

    @Test
    fun fromApi_unknown_isNull() {
        assertNull(BodyPart.fromApi("tail"))
    }

    @Test
    fun labelOf_translatesToSpanish() {
        assertEquals("Barra Z", Equipment.labelOf("EZ bar"))
        assertEquals("Piernas", BodyPart.labelOf("upper legs"))
        assertEquals("Dorsal ancho", Muscle.labelOf("latissimus dorsi"))
    }

    @Test
    fun labelOf_unknownValue_keepsApiName() {
        assertEquals("unknown muscle", Muscle.labelOf("unknown muscle"))
    }
}
