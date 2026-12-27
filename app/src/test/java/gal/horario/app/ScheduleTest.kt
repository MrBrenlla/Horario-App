package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleTest {
    private val items = listOf(Item(0, 540, 590, "A", ""), Item(0, 600, 650, "B", ""))
    private val days = listOf(0, 1, 2, 3, 4)
    private val all: Rule = { _, i -> i }

    @Test fun avisoNonSeRepite() {
        assertEquals("B", nextNotice(items, 0, 535, days, all) { k, s -> k == 0 && s == 540 }!!.first.name)
        assertEquals("A", nextNotice(items, 0, 535, days, all) { _, _ -> false }!!.first.name)
    }

    @Test fun silencio() {
        assertEquals(QuietState(true, 590 to 0), quietState(items, 0, 560, days, all))
        assertEquals(QuietState(false, 600 to 0), quietState(items, 0, 595, days, all))
    }

    @Test fun esperaDeRedebuxo() {
        assertEquals(30, redrawWait(items, 400))
        assertEquals(5, redrawWait(items, 560))
        assertEquals(2, redrawWait(items, 588))
    }
}
