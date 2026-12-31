package gal.horario.app

import android.os.Build
import android.view.View
import android.view.WindowInsets

/**
 * Desde Android 15 a app debuxa baixo as barras do sistema: engade o seu alto (e o do teclado)
 * ao recheo que xa teña a vista.
 */
fun View.padForSystemBars() {
    val left = paddingLeft; val top = paddingTop; val right = paddingRight; val bottom = paddingBottom
    setOnApplyWindowInsetsListener { v, insets ->
        if (Build.VERSION.SDK_INT >= 30) {
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.ime())
            v.setPadding(left + bars.left, top + bars.top, right + bars.right, bottom + bars.bottom)
        } else {
            @Suppress("DEPRECATION")
            v.setPadding(left + insets.systemWindowInsetLeft, top + insets.systemWindowInsetTop,
                right + insets.systemWindowInsetRight, bottom + insets.systemWindowInsetBottom)
        }
        insets
    }
}
