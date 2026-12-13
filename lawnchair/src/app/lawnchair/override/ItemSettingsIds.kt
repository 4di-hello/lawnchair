package app.lawnchair.override

import android.content.ContentValues
import android.content.Context
import android.util.Log
import app.lawnchair.folder.FolderIconOverride
import app.lawnchair.preferences2.PreferenceManager2
import com.android.launcher3.LauncherSettings.Favorites
import com.android.launcher3.model.DbEntry
import com.android.launcher3.model.ModelDbController
import com.android.launcher3.util.IntArray
import kotlinx.coroutines.runBlocking

/**
 * Fork: keeps the settings stored per home screen item (gestures, own name and icon) with their
 * item. They are keyed by the item's database id, which changes in two cases:
 *
 * - A grid change (rows, columns, dock icons) moves the layout into the database of that grid,
 *   and the items placed there get new ids. The migration reports old and new ids here, and
 *   [finishMigration] moves the settings along.
 * - A removed item's id can be given to a new item later. [removeSettingsOfMissingItems] drops
 *   the settings of ids that are no longer in the database, before a new item can take them.
 *
 * The grid migration runs on the model thread, one at a time.
 */
object ItemSettingsIds {

    private const val TAG = "ItemSettingsIds"

    private var newIds: MutableMap<Int, Int>? = null
    private var oldIds: MutableSet<Int>? = null

    /** Starts collecting the id changes of a grid migration. */
    @JvmStatic
    fun beginMigration() {
        newIds = mutableMapOf()
        oldIds = mutableSetOf()
    }

    /** An item of the old layout was copied into the new layout as [newId]. */
    @JvmStatic
    fun onItemCopied(oldId: Int, newId: Int) {
        if (oldId >= 0 && newId >= 0) newIds?.put(oldId, newId)
    }

    /**
     * Records the old layout's items ([src]) and pairs those the new grid's database already
     * holds (neither [added] nor in [removedIds]) with their counterpart there, the same way
     * the migration matched them. Items in their folders are paired by app.
     */
    @JvmStatic
    fun onItemsCompared(src: List<DbEntry>, dest: List<DbEntry>, added: Collection<DbEntry>, removedIds: IntArray) {
        val ids = newIds ?: return
        val known = oldIds ?: return
        src.forEach { entry ->
            known.add(entry.id)
            entry.mFolderItems.values.forEach { known.addAll(it) }
        }
        val addedIds = added.mapTo(HashSet()) { it.id }
        val remaining = dest.filterTo(ArrayList()) { !removedIds.contains(it.id) }
        src.filter { it.id !in addedIds }.forEach { entry ->
            val index = remaining.indexOfFirst { it == entry }
            if (index < 0) return@forEach
            val match = remaining.removeAt(index)
            ids[entry.id] = match.id
            entry.mFolderItems.forEach { (intent, itemIds) ->
                val matchIds = match.mFolderItems[intent] ?: return@forEach
                itemIds.sorted().zip(matchIds.sorted()).forEach { (old, new) -> ids[old] = new }
            }
        }
    }

    /** Ends the migration; after a successful one the settings move to the new ids. */
    @JvmStatic
    fun finishMigration(context: Context, success: Boolean) {
        val ids = newIds
        val known = oldIds
        newIds = null
        oldIds = null
        if (!success || ids == null || known.isNullOrEmpty()) return
        known.addAll(ids.keys)
        try {
            runBlocking { PreferenceManager2.getInstance(context).remapItemSettings(ids, known) }
        } catch (e: Exception) {
            Log.w(TAG, "Could not move the item settings to the new ids", e)
        }
    }

    /**
     * Moves own names and icons of pinned shortcuts and folders from the preferences into the
     * item's database row (FolderInfo.customIcon, WorkspaceItemInfo.customization), where they
     * are kept now. Runs before the workspace is loaded; does nothing once they are moved.
     */
    @JvmStatic
    fun moveCustomizationsToRows(context: Context, dbController: ModelDbController) {
        try {
            val prefs = PreferenceManager2.getInstance(context)
            val legacy = runBlocking { prefs.legacyItemCustomizations() }
            if (legacy.isEmpty()) return
            val itemTypes = HashMap<Int, Int>()
            dbController.query(arrayOf(Favorites._ID, Favorites.ITEM_TYPE), null, null, null).use { cursor ->
                while (cursor.moveToNext()) itemTypes[cursor.getInt(0)] = cursor.getInt(1)
            }
            // An empty database is more likely a failed load; try again next time.
            if (itemTypes.isEmpty()) return
            legacy.forEach { (id, customization) ->
                val (title, iconJson) = customization
                val value = when (itemTypes[id]) {
                    Favorites.ITEM_TYPE_FOLDER -> iconJson?.takeIf { FolderIconOverride.decode(it) != null }

                    Favorites.ITEM_TYPE_SHORTCUT, Favorites.ITEM_TYPE_DEEP_SHORTCUT -> ShortcutCustomization(
                        title = title?.takeIf(String::isNotEmpty),
                        icon = iconJson?.let(FolderIconOverride::decode),
                    ).encode()

                    else -> null
                } ?: return@forEach
                val values = ContentValues().apply { put(Favorites.APPWIDGET_PROVIDER, value) }
                dbController.update(values, "${Favorites._ID} = $id AND ${Favorites.APPWIDGET_PROVIDER} IS NULL", null)
            }
            runBlocking { prefs.removeLegacyItemCustomizations() }
        } catch (e: Exception) {
            Log.w(TAG, "Could not move item names and icons into their rows", e)
        }
    }

    /** Drops the settings of items that are no longer in the launcher database. */
    @JvmStatic
    fun removeSettingsOfMissingItems(context: Context, dbController: ModelDbController) {
        try {
            val existing = HashSet<Int>()
            dbController.query(arrayOf(Favorites._ID), null, null, null).use { cursor ->
                while (cursor.moveToNext()) existing.add(cursor.getInt(0))
            }
            // An empty database is more likely a failed load than a layout without any item.
            if (existing.isEmpty()) return
            runBlocking { PreferenceManager2.getInstance(context).removeItemSettingsExcept(existing) }
        } catch (e: Exception) {
            Log.w(TAG, "Could not clean up the item settings", e)
        }
    }
}
