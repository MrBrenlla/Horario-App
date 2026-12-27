package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RemapTest {
    // 20270111 é luns
    private val before = Item(0, 540, 590, "A", "")
    private val change = Change(20270111, 540, Change.CANCEL, "A")

    @Test fun segueOCambioDeHoraENome() {
        val r = remapChanges(listOf(change), listOf(before to before.copy(start = 600, name = "B")))
        assertEquals(listOf(change.copy(start = 600, name = "B")), r)
    }

    @Test fun descartaSeCambiaDeDia() {
        assertTrue(remapChanges(listOf(change), listOf(before to before.copy(day = 1))).isEmpty())
    }

    @Test fun renomeaTarefas() {
        val t = listOf(Task("A", "x"))
        assertEquals("B", renameTasks(t, "A", "B", false)[0].subject)
        assertEquals("A", renameTasks(t, "A", "B", true)[0].subject)
    }
}
