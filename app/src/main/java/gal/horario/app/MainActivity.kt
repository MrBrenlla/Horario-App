package gal.horario.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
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
    lateinit var classEditor: ClassEditor
    lateinit var files: FileIo
    lateinit var guide: TourGuide
    private val screens: List<Screen> get() = listOf(home, editor, options, settings, customize)

    companion object { var reopen = -1 }

    fun go(s: Int) {
        current = s
        screens.forEachIndexed { i, sc -> sc.view.visibility = if (i == s) View.VISIBLE else View.GONE }
        screens[s].render()
        guide.onScreen(s, screens[s].view)
    }

    override fun onBackPressed() {
        if (guide.active) return // a guía non se pode saltar
        when (current) {
            Nav.OPTIONS -> go(Nav.EDITOR)
            Nav.CUSTOMIZE -> go(Nav.SETTINGS)
            Nav.EDITOR, Nav.SETTINGS -> go(Nav.HOME)
            else -> super.onBackPressed()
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
        customize = CustomizeScreen(this); classEditor = ClassEditor(this); files = FileIo(this); guide = TourGuide(this)
        val frame = FrameLayout(this)
        screens.forEach { frame.addView(it.view, FrameLayout.LayoutParams(-1, -1)) }
        setContentView(frame)
        if (reopen >= 0) { val r = reopen; reopen = -1; go(r) } else go(Nav.HOME)
        val openingFile = intent?.action == Intent.ACTION_VIEW
        handleIntent(intent)
        if (!openingFile) Onboarding(this).showIfFirstRun()
    }

    override fun onResume() {
        super.onResume()
        if (current == Nav.HOME || current == Nav.SETTINGS) go(current)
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
