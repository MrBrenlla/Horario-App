package gal.horario.app

import android.view.View
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Probas da interface na JVM: arrancan a actividade real e tocan as súas vistas. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NavigationTest {
    private val context get() = RuntimeEnvironment.getApplication()

    @Before fun xaConfigurada() {
        Settings.onboarded.set(context, true)
        Settings.seenTours.set(context, "0,1,2,3")
    }

    private fun start() = Robolectric.buildActivity(MainActivity::class.java).setup()
    private fun MainActivity.tagged(tag: String) = window.decorView.findViewWithTag<View>(tag)

    @Test fun abreUnHorarioEVolve() {
        val app = start().get()
        app.tagged("schedule").performClick()
        assertTrue(app.tagged("add").isShown)
        app.onBackPressed()
        assertTrue(app.tagged("new").isShown)
    }

    @Test fun abreOsExames() {
        val app = start().get()
        app.tagged("exams").performClick()
        assertFalse(app.tagged("new").isShown)
    }

    @Test fun conservaAPantallaAoRecrearse() {
        val controller = start()
        controller.get().tagged("schedule").performClick()
        controller.recreate()
        assertTrue(controller.get().tagged("add").isShown)
    }

    @Test fun aGuiaSaeAPrimeiraVez() {
        Settings.seenTours.set(context, "")
        assertTrue(start().get().guide.active)
    }
}
