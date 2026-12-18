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
        if (items.isEmpty()) { toast("Aínda non hai clases para exportar"); return }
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
        if (Typeface.Builder(f).build() == null) { f.delete(); toast("Ese ficheiro non é unha tipografía válida"); return }
        var name = ""
        act.contentResolver.query(uri, null, null, null, null)?.use { cu ->
            if (cu.moveToFirst()) {
                val ix = cu.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                if (ix >= 0) name = cu.getString(ix) ?: ""
            }
        }
        Settings.customFontName.set(act, name)
        toast("Letra importada: xa a podes elixir"); app.customize.render()
    }

    private fun askImport(n: List<Item>) {
        if (n.isEmpty()) { toast("Non atopei clases válidas no ficheiro"); return }
        if (items.isEmpty()) { items = n.toMutableList(); commit(); toast("Importadas ${n.size} clases"); go(Nav.EDITOR); return }
        AlertDialog.Builder(act, dlg)
            .setTitle("Importar ${n.size} clases")
            .setMessage("Este horario xa ten clases. Que queres facer?")
            .setPositiveButton("Substituír") { _, _ -> items = n.toMutableList(); commit(); go(Nav.EDITOR) }
            .setNeutralButton("Engadir") { _, _ -> items = (items + n).distinct().toMutableList(); commit(); go(Nav.EDITOR) }
            .setNegativeButton("Cancelar", null).show()
    }

    /** "Abrir con Horario" desde un txt: crea un horario novo (ou restaura unha copia de seguridade). */
    fun importFromView(uri: android.net.Uri) {
        try {
            val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
            if (t.contains("#@horario;")) {
                val k = Backup.importAll(act, t)
                toast("Importados $k horarios"); go(Nav.HOME); return
            }
            val n = TxtFormat.parse(t)
            if (n.isEmpty()) { toast("Non atopei clases válidas no ficheiro"); return }
            ask("Importar ${n.size} sesións como novo horario", "Horario importado") { name ->
                val id = Profiles.add(act, name, null)
                if (n.any { it.day > 4 }) Profiles.setDays(act, id, 7)
                Profiles.saveItems(act, id, n)
                Refresh.all(act); openSchedule(id)
            }
        } catch (e: Exception) { toast("Non se puido ler o ficheiro") }
    }

    fun onResult(req: Int, res: Int, data: Intent?) {
        val uri = data?.data ?: return
        if (res != Activity.RESULT_OK) return
        try {
            if (req == REQ_EXPORT) {
                act.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(TxtFormat.exportText(items).toByteArray(Charsets.UTF_8)) }
                toast("Horario exportado")
            } else if (req == REQ_IMPORT) {
                val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }
                askImport(TxtFormat.parse(t.removePrefix("\uFEFF")))
            } else if (req == REQ_FONT) {
                importFont(uri)
            } else if (req == REQ_BK_EXPORT) {
                act.contentResolver.openOutputStream(uri, "wt")!!.use { it.write(Backup.exportAll(act).toByteArray(Charsets.UTF_8)) }
                toast("Copia exportada")
            } else if (req == REQ_BK_IMPORT) {
                val t = act.contentResolver.openInputStream(uri)!!.bufferedReader(Charsets.UTF_8).use { it.readText() }.removePrefix("\uFEFF")
                val n = Backup.importAll(act, t)
                if (n == 0) toast("Non parece unha copia de Horario") else { toast("Importados $n horarios"); go(Nav.HOME) }
            }
        } catch (e: Exception) { toast("Non se puido ler ou gardar o ficheiro") }
    }

    fun startBackupExport() {
        act.startActivityForResult(Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/plain").putExtra(Intent.EXTRA_TITLE, "horario-copia.txt"), REQ_BK_EXPORT)
    }

    fun startBackupImport() {
        act.startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), REQ_BK_IMPORT)
    }
}
