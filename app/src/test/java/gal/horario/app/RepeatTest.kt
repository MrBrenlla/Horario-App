package gal.horario.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatTest {
    // 20270104 é luns
    private val item = Item(0, 540, 600, "A", "", every = 2, anchor = 20270104)

    @Test fun unhaSemanaSiEOutraNon() {
        assertTrue(occursOn(item, 20270104, ALWAYS))
        assertFalse(occursOn(item, 20270111, ALWAYS))
        assertTrue(occursOn(item, 20270118, ALWAYS))
        assertTrue(occursOn(item, 20261221, ALWAYS))
    }

    @Test fun lunsDaSemanaCambiandoDeAno() {
        assertEquals(20261228, mondayOf(20270103))
    }

    @Test fun gardaseNoTxt() {
        assertEquals(listOf(item), TxtFormat.parse(TxtFormat.serialize(listOf(item))))
    }
}
