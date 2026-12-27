package gal.horario.app

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.util.Calendar

/** Todo o que usa ficheiros: importar/exportar txt, copia de seguridade, letras importadas, "Abrir con". */
class FileIo(app: MainActivity) : AppUi(app) {
    private val REQ_IMPORT = 1
    private val REQ_EXPORT = 2
    private val REQ_FONT = 3
    private val REQ_BK_EXPORT = 4
    private val REQ_BK_IMPORT = 5

    fun startImport() {
        act.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_IMPORT)
    }

    fun startExport() {
        if (items.isEmpty()) { toast(act.getString(term(R.string.nothing_to_export))); return }
        act.startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE,
                Profiles.name(act, sid).filter { ch -> ch.isLetterOrDigit() || ch == ' ' || ch == '_' || ch == '-' }.ifBlank { "horario" } + ".txt"), REQ_EXPORT)
    }

    fun startFontImport() {
        act.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_FONT)
    }

    private fun importFont(uri: android.net.Uri) {
        val f = Fonts.customFile(act)
        act.contentResolver.openInputStream(uri)!!.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
        if (Typeface.Builder(f).build() == null) { f.delete(); toast(act.getString(R.string.bad_font)); return }
        var name = ""
        act.contentResolver.query(uri, null, null, null, null)?.use { cu ->
            if (cu.moveToFirst()) {
                val ix = cu.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (ix >= 0) name = cu.getString(ix) ?: ""
            }
        }
        Settings.customFontName.set(act, name)
        toast(act.getString(R.string.font_imported)); app.customize.render()
    }

    private fun askImport(n: List<Item>) {
        if (n.isEmpty()) { toast(act.getString(term(R.string.no_valid_classes))); return }
        if (items.isEmpty()) { items = n.toMutableList(); commit(); toast(act.resources.getQuantityString(term(R.plurals.imported_classes), n.size, n.size)); go(Nav.EDITOR); return }
        AlertDialog.Builder(act, dlg)
            .setTitle(act.resources.getQuantityString(term(R.plurals.import_classes), n.size, n.size))
            .setMessage(act.getString(term(R.string.import_question)))
            .setPositiveButton(act.getString(R.string.replace)) { _, _ -> items = n.toMutableList(); commit(); go(Nav.EDITOR) }
            .setNeutralButton(act.getString(R.string.add)) { _, _ -> items = (items + n).distinct().toMutableList(); commit(); go(Nav.EDITOR) }
            .setNegativeButton(act.getString(R.string.cancel), null).show()
    }

    /** "Abrir con Horario" desde un txt: crea un horario novo (ou restaura unha copia de seguridade). */
    fun importFromView(uri: android.net.Uri) {
        try {
            val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
            if (t.contains("#@horario;")) {
                val k = Backup.importAll(act, t)
                toast(act.resources.getQuantityString(R.plurals.imported_schedules, k, k)); go(Nav.HOME); return
            }
            val n = TxtFormat.parse(t)
            if (n.isEmpty()) { toast(act.getString(term(R.string.no_valid_classes))); return }
            ask(act.resources.getQuantityString(R.plurals.import_as_new, n.size, n.size), act.getString(R.string.imported_schedule)) { name ->
                val id = Profiles.add(act, name, null)
                Profiles.setDays(act, id, (0..4).toSet() + n.map { it.day })
                Profiles.saveItems(act, id, n)
                Refresh.all(act); openSchedule(id)
            }
        } catch (e: Exception) { toast(act.getString(R.string.read_error)) }
    }

    fun onResult(req: Int, res: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (res != Activity.RESULT_OK) return
        try {
            if (req == REQ_EXPORT) {
                act.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(TxtFormat.exportText(items).toByteArray(Charsets.UTF_8)) }
                toast(act.getString(R.string.schedule_exported))
            } else if (req == REQ_IMPORT) {
                val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
                askImport(TxtFormat.parse(t.removePrefix("\uFEFF")))
            } else if (req == REQ_FONT) {
                importFont(uri)
            } else if (req == REQ_BK_EXPORT) {
                act.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Backup.exportAll(act).toByteArray(Charsets.UTF_8)) }
                toast(act.getString(R.string.backup_exported))
            } else if (req == REQ_BK_IMPORT) {
                val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
                val n = Backup.importAll(act, t)
                if (n == 0) toast(act.getString(R.string.not_backup)) else { toast(act.resources.getQuantityString(R.plurals.imported_schedules, n, n)); go(Nav.HOME) }
            }
        } catch (e: Exception) { toast(act.getString(R.string.io_error)) }
    }

    fun startBackupExport() {
        act.startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE, "horario-copia.txt"), REQ_BK_EXPORT)
    }

    fun startBackupImport() {
        act.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_BK_IMPORT)
    }
}
