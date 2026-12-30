package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AgendaTest {
    // 20270111 é luns
    private val extra = Extra(20270111, 540, 600, "Reunión", "2")

    @Test fun sesionSoltaSoNaSuaData() {
        val item = extra.toItem()
        assertEquals(0, item.day)
        assertTrue(occursOn(item, 20270111, ALWAYS))
        assertEquals(false, occursOn(item, 20270118, ALWAYS))
        assertEquals(extra, Extra.decode(extra.encode()))
    }

    @Test fun respectaInicioEFin() {
        val weekly = Item(0, 540, 600, "A", "")
        val course = Period(20260910, 20270620)
        assertTrue(occursOn(weekly, 20270111, course))
        assertEquals(false, occursOn(weekly, 20270705, course))
    }

    @Test fun ordenaEDescartaOPasado() {
        val past = Change(20261201, 540, Change.CANCEL, "A")
        val next = Change(20270118, 540, Change.CANCEL, "A")
        val list = agenda(listOf(next, past), listOf(extra), 20270101)
        assertEquals(listOf(20270111, 20270118), list.map { it.date })
    }

    @Test fun claseMovidaSaeUnhaSoaVez() {
        val moved = extra.copy(movedDate = 20270118, movedStart = 540)
        val list = agenda(listOf(moved.cancellation()), listOf(moved), 20270101)
        assertEquals(1, list.size)
        assertEquals(moved, Extra.decode(moved.encode()))
    }

    @Test fun leSesionsSoltasAntigas() {
        assertEquals(extra, Extra.decode("20270111;540;600;Reunión;2"))
    }
}
