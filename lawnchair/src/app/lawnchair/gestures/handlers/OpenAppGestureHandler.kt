package app.lawnchair.gestures.handlers

import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.os.UserHandle
import android.util.Log
import android.widget.Toast
import androidx.core.content.getSystemService
import app.lawnchair.LawnchairLauncher
import app.lawnchair.util.ComponentKeySerializer
import app.lawnchair.util.IntentSerializer
import app.lawnchair.util.UserHandlerSerializer
import com.android.launcher3.R
import com.android.launcher3.util.ComponentKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

class OpenAppGestureHandler(
    context: Context,
    private val target: OpenAppTarget,
) : GestureHandler(context) {

    override suspend fun onTrigger(launcher: LawnchairLauncher) {
        when (target) {
            is OpenAppTarget.App -> {
                val key = target.key
                launcher.getSystemService<LauncherApps>()?.startMainActivity(
                    key.componentName,
                    key.user,
                    null,
                    null,
                )
            }

            is OpenAppTarget.Shortcut -> {
                // LC fork: start the chosen app shortcut (e.g. a specific chat). Only the
                // default launcher may do this, which Lawnchair is while a gesture fires.
                try {
                    launcher.getSystemService<LauncherApps>()?.startShortcut(
                        target.packageName,
                        target.id,
                        null,
                        null,
                        target.user,
                    )
                } catch (e: Exception) {
                    Log.w("OpenAppGestureHandler", "Could not start shortcut ${target.id}", e)
                    Toast.makeText(launcher, R.string.gesture_shortcut_unavailable, Toast.LENGTH_SHORT).show()
                }
            }

            is OpenAppTarget.LegacyShortcut -> {
                // Fork: a shortcut created by an app's shortcut setup (e.g. a Tasker task),
                // which is a plain intent to start.
                try {
                    val intent = safeShortcutIntent(launcher, target.intent)
                    if (intent == null) {
                        Toast.makeText(launcher, R.string.gesture_shortcut_unavailable, Toast.LENGTH_SHORT).show()
                        return
                    }
                    launcher.startActivity(intent)
                } catch (e: Exception) {
                    Log.w("OpenAppGestureHandler", "Could not start shortcut ${target.intent}", e)
                    Toast.makeText(launcher, R.string.gesture_shortcut_unavailable, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

/**
 * Fork: the stored intent of a legacy shortcut as it is started: a plain activity start, and
 * the launcher's own activities only where other apps may start them too. Returns null when
 * the intent is not started.
 */
internal fun safeShortcutIntent(context: Context, stored: Intent): Intent? {
    val intent = Intent(stored).apply {
        selector = null
        clipData = null
        removeFlags(
            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION or
                Intent.FLAG_GRANT_PREFIX_URI_PERMISSION,
        )
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val activity = intent.resolveActivityInfo(context.packageManager, 0) ?: return null
    // The launcher's own activities only when other apps may start them too.
    if (activity.packageName == context.packageName && !activity.exported) return null
    return intent
}

@Serializable
sealed class OpenAppTarget {
    @Serializable
    @SerialName("app")
    data class App(
        @Serializable(ComponentKeySerializer::class) val key: ComponentKey,
    ) : OpenAppTarget()

    @Serializable
    @SerialName("shortcut")
    data class Shortcut(
        @Serializable(IntentSerializer::class) val intent: Intent,
        @Serializable(UserHandlerSerializer::class) val user: UserHandle,
        val packageName: String,
        val id: String,
    ) : OpenAppTarget()

    /** Fork: an intent from an app's shortcut setup (ACTION_CREATE_SHORTCUT), e.g. a Tasker task. */
    @Serializable
    @SerialName("legacyShortcut")
    data class LegacyShortcut(
        @Serializable(IntentSerializer::class) val intent: Intent,
    ) : OpenAppTarget()
}
