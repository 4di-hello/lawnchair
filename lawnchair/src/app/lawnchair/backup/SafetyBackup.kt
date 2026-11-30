package app.lawnchair.backup

import android.content.Context
import android.net.Uri
import android.util.Log
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fork: saves the current layout and settings before a backup or a Nova backup replaces them, so
 * the restore can be undone under Backup and restore. The files live in the app's own files
 * folder, which a restore leaves alone (it replaces the databases and preferences only), and only
 * the newest [KEEP] are kept.
 */
object SafetyBackup {

    /** What was about to replace the saved state; part of the file name. */
    enum class Reason(val tag: String) {
        RESTORE("restore"),
        NOVA_IMPORT("nova"),
    }

    class Entry(val file: File, val time: Long, val reason: Reason) {
        val uri: Uri get() = Uri.fromFile(file)
    }

    private const val TAG = "SafetyBackup"
    private const val DIR = "safety_backups"
    private const val PARTIAL_SUFFIX = ".partial"
    private const val KEEP = 3
    private val NAME = Regex("""(\d+)_([a-z]+)\.lawnchairbackup""")

    /**
     * Saves the current state. With [withWallpaper] the wallpaper is included as well if it can be
     * read; the layout and settings are saved either way. A saved state that is about to be
     * restored is passed as [keep], so making room for the new one does not delete it. Throws if
     * nothing could be saved.
     */
    suspend fun create(context: Context, reason: Reason, withWallpaper: Boolean, keep: Uri? = null) {
        val appContext = context.applicationContext
        val preview = AutoBackup.capturePreviewOrBlank(appContext)
        withContext(Dispatchers.IO) {
            val dir = dir(appContext).apply { mkdirs() }
            val file = File(dir, "${System.currentTimeMillis()}_${reason.tag}.lawnchairbackup")
            // Written under another name first, so a half-written backup never shows up in the list.
            val partial = File(dir, file.name + PARTIAL_SUFFIX)
            try {
                val layout = LawnchairBackup.INCLUDE_LAYOUT_AND_SETTINGS
                try {
                    val contents = if (withWallpaper) layout or LawnchairBackup.INCLUDE_WALLPAPER else layout
                    LawnchairBackup.create(appContext, contents, preview, Uri.fromFile(partial))
                } catch (e: Exception) {
                    if (!withWallpaper || e is CancellationException) throw e
                    Log.w(TAG, "Could not include the wallpaper", e)
                    LawnchairBackup.create(appContext, layout, preview, Uri.fromFile(partial))
                }
                check(partial.renameTo(file)) { "Could not save $file" }
            } finally {
                partial.delete()
            }
            prune(dir, keep)
        }
    }

    /** The saved states, newest first. */
    fun list(context: Context): List<Entry> = entries(dir(context.applicationContext))

    private fun entries(dir: File): List<Entry> = dir.listFiles().orEmpty()
        .mapNotNull { file ->
            val match = NAME.matchEntire(file.name) ?: return@mapNotNull null
            val time = match.groupValues[1].toLongOrNull() ?: return@mapNotNull null
            val reason = Reason.entries.firstOrNull { it.tag == match.groupValues[2] } ?: return@mapNotNull null
            Entry(file, time, reason)
        }
        .sortedByDescending { it.time }

    private fun prune(dir: File, keep: Uri?) {
        // Leftovers of saves that were interrupted, e.g. because the launcher was killed.
        dir.listFiles { file -> file.name.endsWith(PARTIAL_SUFFIX) }?.forEach { it.delete() }
        val keepPath = keep?.takeIf { it.scheme == "file" }?.path
        entries(dir).drop(KEEP).filter { it.file.path != keepPath }.forEach { entry ->
            if (!entry.file.delete()) Log.w(TAG, "Could not delete ${entry.file}")
        }
    }

    private fun dir(context: Context) = File(context.filesDir, DIR)
}
