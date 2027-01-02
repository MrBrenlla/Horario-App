package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineTest {
    private val items = listOf(Item(0, 540, 590, "A", ""), Item(0, 600, 650, "B", ""), Item(2, 540, 590, "C", ""))

    @Test fun seguinteHoxe() {
        val r = Timeline.nextItem(items, 0, 560, (0..4).toList())!!
        assertEquals("B", r.first.name); assertEquals(0, r.second)
    }

    @Test fun seguinteOutroDia() {
        val r = Timeline.nextItem(items, 0, 700, (0..4).toList())!!
        assertEquals("C", r.first.name); assertEquals(2, r.second)
    }

    @Test fun daLaVoltaASemanaSeguinte() {
        val r = Timeline.nextItem(items, 2, 700, (0..4).toList())!!
        assertEquals("A", r.first.name); assertEquals(5, r.second)
    }

    @Test fun ignoraDiasOcultos() {
        assertTrue(Timeline.nextItem(listOf(Item(5, 540, 590, "S", "")), 0, 0, (0..4).toList()) == null)
        assertEquals("S", Timeline.nextItem(listOf(Item(5, 540, 590, "S", "")), 0, 0, (0..6).toList())!!.first.name)
    }

    @Test fun semClasesDevolveNulo() { assertTrue(Timeline.nextItem(emptyList(), 0, 0, (0..4).toList()) == null) }

    @Test fun saltaFestivos() {
        val r = Timeline.nextItem(items, 0, 0, (0..4).toList(), { k, i -> if (k == 0) null else i })!!
        assertEquals("C", r.first.name); assertEquals(2, r.second)
    }

    @Test fun claseEnCurso() {
        assertEquals("A", Timeline.current(items, 0, 560, (0..4).toList())!!.name)
        assertTrue(Timeline.current(items, 0, 560, (0..4).toList(), { _, _ -> null }) == null)
        assertTrue(Timeline.current(items, 0, 595, (0..4).toList()) == null)
    }

    @Test fun ocoEntreClases() {
        val g = Timeline.gap(Timeline.on(items, 0, 0), 595)!!
        assertEquals(590, g.first); assertEquals("B", g.second.name)
    }

    @Test fun nomeaTodasAsCoincidentes() {
        val day = listOf(Item(0, 540, 590, "A", ""), Item(0, 540, 590, "B", ""))
        assertEquals("A / B", Timeline.names(day, day[0]))
        assertEquals("A / B", Timeline.names(day, day[0], 560))
    }
}
