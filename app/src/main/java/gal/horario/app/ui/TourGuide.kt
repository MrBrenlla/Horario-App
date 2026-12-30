package gal.horario.app

import android.graphics.Rect
import android.graphics.RectF
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

/**
 * Amosa a guía de cada pantalla a primeira vez que se abre. Non se pode saltar; só se marca como vista
 * ao rematala, así que se a app se pecha a medias volve saír.
 */
class TourGuide(app: MainActivity) : AppUi(app) {
    private var overlay: CoachOverlay? = null
    private var screen = -1
    private var index = 0
    val active get() = overlay != null

    private fun seen() = Settings.seenTours.get(act).split(",").toSet()

    /** Chámase cada vez que se debuxa unha pantalla. */
    fun onScreen(s: Int, root: View) {
        close()
        if (s != screen) index = 0
        screen = s
        if (!Settings.onboarded.get(act) || s.toString() in seen() || Tours.of(s).isEmpty()) return
        val layer = CoachOverlay(act, RED)
        overlay = layer
        act.findViewById<ViewGroup>(android.R.id.content).addView(layer)
        // agardar a que a pantalla estea colocada
        layer.post { step(root) }
    }

    /** Volve amosar todas as guías. */
    fun restart() {
        Settings.seenTours.reset(act)
        go(Nav.HOME)
    }

    private fun close() {
        overlay?.let { (it.parent as? ViewGroup)?.removeView(it) }
        overlay = null
    }

    private fun finish() {
        Settings.seenTours.set(act, (seen() + screen.toString()).joinToString(","))
        index = 0
        close()
    }

    private fun step(root: View) {
        val layer = overlay ?: return
        // os pasos sen control á vista (p. ex. un horario baleiro) sáltanse
        val known = seen()
        val steps = Tours.of(screen).filter {
            it.teaches?.toString() !in known && root.findViewWithTag<View>(it.tag)?.isShown == true
        }
        if (index >= steps.size) { if (steps.isEmpty()) close() else finish(); return }
        val s = steps[index]
        val target = root.findViewWithTag<View>(s.tag)
        target.requestRectangleOnScreen(Rect(0, 0, target.width, target.height), true)
        layer.post {
            val at = IntArray(2); val base = IntArray(2)
            target.getLocationInWindow(at); layer.getLocationInWindow(base)
            val pad = dp(4).toFloat()
            val x = (at[0] - base[0]).toFloat(); val y = (at[1] - base[1]).toFloat()
            val area = RectF(x - pad, y - pad, x + target.width + pad, y + target.height + pad)
            layer.focus(area, if (!s.tap) null else ({ next(root); target.performClick() }))
            layer.removeAllViews()
            val side = if (area.centerY() > layer.height / 2) Gravity.TOP else Gravity.BOTTOM
            val params = FrameLayout.LayoutParams(-1, -2, side).apply { setMargins(dp(16), dp(16), dp(16), dp(16)) }
            layer.addView(bubble(s, index, steps.size) { next(root) }, params)
        }
    }

    private fun next(root: View) {
        index++
        step(root)
    }

    private fun bubble(s: Step, at: Int, total: Int, onNext: () -> Unit): View {
        val words = Terms.of(act, sid.ifEmpty { Settings.mainId(act) })
        val box = LinearLayout(act).apply {
            orientation = LinearLayout.VERTICAL; background = round(CARD, 24); setPadding(dp(20), dp(16), dp(20), dp(16))
        }
        box.addView(note(act.getString(R.string.help_step, at + 1, total)))
        box.addView(sectionHead(act.getString(words.id(s.title))).apply { textSize = 20f }, lp(-1, -2, t = 2, b = 6))
        box.addView(TextView(act).apply { text = act.getString(words.id(s.body)); textSize = 15f; setTextColor(INK) })
        if (s.tap) box.addView(note(act.getString(R.string.tour_tap)).apply { setTextColor(RED) }, lp(-1, -2, t = 10))
        else box.addView(bigButton(act.getString(if (at == total - 1) R.string.tour_done else R.string.next), onNext), lp(-1, -2, t = 12))
        applyFont(box)
        return box
    }
}
