package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineTest {
    private val items = listOf(Item(0, 540, 590, "A", ""), Item(0, 600, 650, "B", ""), Item(2, 540, 590, "C", ""))

    @Test fun seguinteHoxe() {
        val r = Timeline.nextItem(items, 0, 560, 5)!!
        assertEquals("B", r.first.name); assertEquals(0, r.second)
    }

    @Test fun seguinteOutroDia() {
        val r = Timeline.nextItem(items, 0, 700, 5)!!
        assertEquals("C", r.first.name); assertEquals(2, r.second)
    }

    @Test fun daLaVoltaASemanaSeguinte() {
        val r = Timeline.nextItem(items, 2, 700, 5)!!
        assertEquals("A", r.first.name); assertEquals(5, r.second)
    }

    @Test fun ignoraDiasOcultos() {
        assertTrue(Timeline.nextItem(listOf(Item(5, 540, 590, "S", "")), 0, 0, 5) == null)
        assertEquals("S", Timeline.nextItem(listOf(Item(5, 540, 590, "S", "")), 0, 0, 7)!!.first.name)
    }

    @Test fun semClasesDevolveNulo() { assertTrue(Timeline.nextItem(emptyList(), 0, 0, 5) == null) }
}
