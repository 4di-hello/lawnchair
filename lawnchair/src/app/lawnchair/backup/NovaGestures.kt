package app.lawnchair.backup

import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Process
import android.util.Log
import app.lawnchair.gestures.config.GestureHandlerConfig
import app.lawnchair.gestures.handlers.OpenAppTarget
import app.lawnchair.gestures.type.GestureType
import app.lawnchair.preferences2.PreferenceManager2
import com.android.launcher3.shortcuts.ShortcutKey
import com.android.launcher3.util.ComponentKey
import java.io.File
import java.net.URISyntaxException
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Fork: the gestures of a Nova backup. Nova stores a swipe up and a swipe down action per home
 * screen item (`flingUpIntent`, `flingDownIntent`) and the home screen gestures in its settings.
 * The items keep their Nova id when the layout is imported, so the item gestures are stored by
 * that id.
 */
internal object NovaGestures {

    private const val TAG = "NovaGestures"
    private const val NOVA_PACKAGE = "com.teslacoilsw.launcher"
    private const val EXTRA_NOVA_ACTION = "LAUNCHER_ACTION"

    data class ItemGesture(val itemId: Int, val type: GestureType, val config: GestureHandlerConfig)

    data class HomeGesture(val target: HomeTarget, val config: GestureHandlerConfig)

    data class Parsed(
        val items: List<ItemGesture>,
        val home: List<HomeGesture>,
        // Gestures with a Nova action that has no counterpart here (e.g. "Nova settings").
        val skipped: Int,
    ) {
        val count get() = items.size + home.size

        /** App shortcuts the gestures open, by package, to pin them like imported shortcuts. */
        val shortcuts: Map<String, Set<String>>
            get() = (items.map { it.config } + home.map { it.config })
                .mapNotNull { ((it as? GestureHandlerConfig.OpenApp)?.target as? OpenAppTarget.Shortcut) }
                .groupBy({ it.packageName }, { it.id })
                .mapValues { (_, ids) -> ids.toSet() }
    }

    /** Home screen gestures by their key in Nova's settings. */
    enum class HomeTarget(val novaKey: String) {
        SWIPE_UP("gesture_swipe_up"),
        SWIPE_DOWN("gesture_swipe_down"),
        TWO_FINGER_SWIPE_UP("gesture_two_finger_scroll_up"),
        TWO_FINGER_SWIPE_DOWN("gesture_two_finger_scroll_down"),
        DOUBLE_TAP("gesture_double_tap"),
        ;

        suspend fun set(prefs: PreferenceManager2, config: GestureHandlerConfig) = when (this) {
            SWIPE_UP -> prefs.swipeUpGestureHandler.set(config)
            SWIPE_DOWN -> prefs.swipeDownGestureHandler.set(config)
            TWO_FINGER_SWIPE_UP -> prefs.twoFingerSwipeUpGestureHandler.set(config)
            TWO_FINGER_SWIPE_DOWN -> prefs.twoFingerSwipeDownGestureHandler.set(config)
            DOUBLE_TAP -> prefs.doubleTapGestureHandler.set(config)
        }
    }

    // Nova's own launcher actions that have a counterpart here.
    private val novaActions = mapOf(
        "APP_DRAWER" to GestureHandlerConfig.OpenAppDrawer,
        "EXPAND_STATUS_BAR" to GestureHandlerConfig.OpenNotifications,
        "SHOW_RECENT_APPS" to GestureHandlerConfig.Recents,
        "TEXT_SEARCH" to GestureHandlerConfig.OpenAppSearch,
    )

    fun parse(db: SQLiteDatabase, xmlFile: File?): Parsed {
        var skipped = 0
        val items = mutableListOf<ItemGesture>()
        db.rawQuery(
            "SELECT _id, flingUpIntent, flingDownIntent FROM favorites WHERE itemType != -1 " +
                "AND (flingUpIntent IS NOT NULL OR flingDownIntent IS NOT NULL)",
            null,
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val id = cursor.getInt(0)
                listOf(1 to GestureType.SWIPE_UP, 2 to GestureType.SWIPE_DOWN).forEach { (column, type) ->
                    val raw = if (cursor.isNull(column)) return@forEach else cursor.getString(column)
                    val config = toConfig(raw)
                    if (config != null) items += ItemGesture(id, type, config) else skipped++
                }
            }
        }

        val home = mutableListOf<HomeGesture>()
        if (xmlFile?.exists() == true) {
            val strings = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xmlFile)
                .documentElement.getElementsByTagName("string")
            val values = (0 until strings.length).associate { i ->
                val node = strings.item(i)
                node.attributes.getNamedItem("name")?.nodeValue to node.textContent
            }
            HomeTarget.entries.forEach { target ->
                val raw = values[target.novaKey] ?: return@forEach
                val config = toConfig(raw)
                if (config != null) home += HomeGesture(target, config) else skipped++
            }
        }
        return Parsed(items, home, skipped)
    }

    /** Stores the gestures. */
    suspend fun apply(prefs: PreferenceManager2, parsed: Parsed) {
        parsed.items.forEach { prefs.setGestureForItem(it.itemId, it.type, it.config) }
        parsed.home.forEach { it.target.set(prefs, it.config) }
    }

    /**
     * A Nova action, stored as "Label$intent URI", as a gesture here, or null if there is no
     * counterpart.
     */
    private fun toConfig(raw: String): GestureHandlerConfig? {
        val separator = raw.indexOf('$')
        val label = if (separator >= 0) raw.substring(0, separator) else ""
        // Android versions before 14 do not know this key and would reject the whole intent.
        val uri = (if (separator >= 0) raw.substring(separator + 1) else raw)
            .replace(Regex("extendedLaunchFlags=[^;]*;"), "")
        if (uri.isBlank()) return null
        val intent = try {
            Intent.parseUri(uri, 0)
        } catch (e: URISyntaxException) {
            Log.w(TAG, "Unreadable Nova gesture: $raw", e)
            return null
        }
        intent.getStringExtra(EXTRA_NOVA_ACTION)?.let { return novaActions[it] }
        val packageName = intent.`package` ?: intent.component?.packageName ?: return null
        if (packageName == NOVA_PACKAGE) return null
        val user = Process.myUserHandle()

        val shortcutId = intent.getStringExtra(ShortcutKey.EXTRA_SHORTCUT_ID)
        if (shortcutId != null) {
            val target = OpenAppTarget.Shortcut(ShortcutKey.makeIntent(shortcutId, packageName), user, packageName, shortcutId)
            return GestureHandlerConfig.OpenApp(label, target)
        }
        val component = intent.component
        if (component != null && intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            return GestureHandlerConfig.OpenApp(label, OpenAppTarget.App(ComponentKey(component, user)))
        }
        // Any other intent, e.g. from an app's shortcut setup.
        return GestureHandlerConfig.OpenApp(label, OpenAppTarget.LegacyShortcut(intent))
    }
}
