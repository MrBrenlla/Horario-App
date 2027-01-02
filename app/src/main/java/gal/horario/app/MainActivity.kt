package gal.horario.app

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import android.view.View
import android.widget.FrameLayout

/**
 * Controlador: estado compartido (horario aberto, sesións, día), navegación entre pantallas e dispatch de intents.
 * A interface está na carpeta ui (as pantallas *Screen.kt); os diálogos en ClassEditor e ColorPicker; os ficheiros en FileIo.
 */
class MainActivity : Activity() {
    var sid = ""                       // horario aberto no editor
    var items: MutableList<Item> = mutableListOf()
    var day = 0
    private var current = Nav.HOME
    private val days: List<Int> get() = Profiles.days(this, sid)

    lateinit var home: HomeScreen
    lateinit var editor: EditorScreen
    lateinit var options: OptionsScreen
    lateinit var settings: SettingsScreen
    lateinit var customize: CustomizeScreen
    lateinit var exams: ExamsScreen
    lateinit var classEditor: ClassEditor
    lateinit var files: FileIo
    lateinit var guide: TourGuide
    private val screens: List<Screen> get() = listOf(home, editor, options, settings, customize, exams)

    private companion object {
        const val STATE_SCREEN = "screen"
        const val STATE_SID = "sid"
        const val STATE_DAY = "day"
    }

    fun go(s: Int) {
        current = s
        screens.forEachIndexed { i, sc -> sc.view.visibility = if (i == s) View.VISIBLE else View.GONE }
        screens[s].render()
        guide.onScreen(s, screens[s].view)
        syncBack()
    }

    /** Pantalla á que leva «atrás»; null se toca saír da app. */
    private fun backTarget(): Int? = when (current) {
        Nav.OPTIONS -> Nav.EDITOR
        Nav.CUSTOMIZE -> Nav.SETTINGS
        Nav.EDITOR, Nav.SETTINGS, Nav.EXAMS -> Nav.HOME
        else -> null
    }

    private fun handleBack() {
        if (guide.active) return // a guía non se pode saltar
        backTarget()?.let { go(it) } ?: finish()
    }

    /** Ata Android 12. */
    @Deprecated("Android 13 usa OnBackInvokedCallback")
    override fun onBackPressed() = handleBack()

    private var backCallback: Any? = null

    /** Desde Android 13: só interceptamos «atrás» cando hai a onde volver, para non perder a animación do sistema. */
    private fun syncBack() {
        if (Build.VERSION.SDK_INT < 33) return
        val needed = guide.active || backTarget() != null
        val registered = backCallback as OnBackInvokedCallback?
        if (needed && registered == null) {
            val callback = OnBackInvokedCallback { handleBack() }
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, callback)
            backCallback = callback
        } else if (!needed && registered != null) {
            onBackInvokedDispatcher.unregisterOnBackInvokedCallback(registered)
            backCallback = null
        }
    }

    override fun onCreate(s: Bundle?) {
        val night = Settings.isNight(this)
        setTheme(if (night) android.R.style.Theme_DeviceDefault_NoActionBar else android.R.style.Theme_DeviceDefault_Light_NoActionBar)
        super.onCreate(s)
        Fonts.init(this)
        Palette.init(this)
        if (!Palette.night) window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        window.statusBarColor = Palette.BG
        window.navigationBarColor = Palette.BG
        Icon.sync(this)

        home = HomeScreen(this); editor = EditorScreen(this); options = OptionsScreen(this); settings = SettingsScreen(this)
        customize = CustomizeScreen(this); exams = ExamsScreen(this); classEditor = ClassEditor(this); files = FileIo(this); guide = TourGuide(this)
        val frame = FrameLayout(this)
        screens.forEach { frame.addView(it.view, FrameLayout.LayoutParams(-1, -1)) }
        setContentView(frame)
        restore(s)
        val openingFile = intent?.action == Intent.ACTION_VIEW
        // ao recrearse (xiro, tema) o intent xa se atendeu: non volver importar nin cambiar de horario
        if (s == null) handleIntent(intent)
        if (!openingFile) Onboarding(this).showIfFirstRun()
    }

    /** Ao xirar non se recrea a actividade, para non pechar os diálogos; só se redebuxa o que depende do tamaño. */
    override fun onConfigurationChanged(config: Configuration) {
        super.onConfigurationChanged(config)
        if (current == Nav.CUSTOMIZE || guide.active) go(current)
    }

    override fun onSaveInstanceState(out: Bundle) {
        super.onSaveInstanceState(out)
        out.putInt(STATE_SCREEN, current)
        out.putString(STATE_SID, sid)
        out.putInt(STATE_DAY, day)
    }

    /** Volve á pantalla na que se estaba antes de recrear a actividade. */
    private fun restore(state: Bundle?) {
        val screen = state?.getInt(STATE_SCREEN, Nav.HOME) ?: Nav.HOME
        val id = state?.getString(STATE_SID).orEmpty()
        val exists = Profiles.all(this).any { it.first == id }
        if (exists) {
            sid = id
            items = Profiles.items(this, id).toMutableList()
            day = state?.getInt(STATE_DAY) ?: 0
        }
        // o editor e as opcións precisan un horario aberto
        go(if (!exists && (screen == Nav.EDITOR || screen == Nav.OPTIONS)) Nav.HOME else screen)
    }

    override fun onResume() {
        super.onResume()
        if (current == Nav.HOME || current == Nav.SETTINGS || current == Nav.EXAMS) go(current)
    }

    override fun onRequestPermissionsResult(req: Int, perms: Array<out String>, results: IntArray) {
        super.onRequestPermissionsResult(req, perms, results)
        Refresh.all(this); go(current)
    }

    override fun onNewIntent(i: Intent) { super.onNewIntent(i); setIntent(i); handleIntent(i) }

    /** Tocar un widget abre directamente o horario que ese widget mostra. */
    private fun handleIntent(i: Intent?) {
        if (i == null) return
        if (i.action == Intent.ACTION_VIEW && i.data != null) { val u = i.data!!; i.action = null; files.importFromView(u); return }
        val want = i.getStringExtra("sid") ?: return
        i.removeExtra("sid")
        if (Profiles.all(this).any { it.first == want }) openSchedule(want)
    }

    fun openSchedule(id: String) {
        sid = id
        items = Profiles.items(this, id).toMutableList()
        val dow = Moment.now().dow
        day = if (dow in days) dow else days.first()
        go(Nav.EDITOR)
    }

    /** Garda `items` no horario aberto, actualiza os widgets e redebuxa o editor. */
    fun commit() {
        // se se engaden clases nun día que non se amosaba, actívase
        val added = items.map { it.day }.toSet() - Profiles.items(this, sid).map { it.day }.toSet()
        if (added.isNotEmpty()) Profiles.setDays(this, sid, (days + added).toSet())
        Profiles.saveItems(this, sid, items); Refresh.all(this); editor.render()
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        files.onResult(req, res, data)
    }
}
