package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangeTest {
    private val item = Item(0, 540, 590, "A", "", "1")

    @Test fun cancelaSoNesaData() {
        val c = listOf(Change(20270111, 540, Change.CANCEL, "A"))
        assertTrue(applyChanges(item, 20270111, c) == null)
        assertEquals(item, applyChanges(item, 20270118, c))
    }

    @Test fun cambiaAulaEGardaERecupera() {
        val c = Change(20270111, 540, Change.ROOM, "A", "Lab")
        assertEquals("Lab", applyChanges(item, 20270111, listOf(c))!!.room)
        assertEquals(c, Change.decode(c.encode()))
    }

    @Test fun engadeATarefaDaMateria() {
        assertEquals("• Ler", addTask(item, listOf(Task("B", "x"), Task("A", "Ler"))).note)
    }
}
