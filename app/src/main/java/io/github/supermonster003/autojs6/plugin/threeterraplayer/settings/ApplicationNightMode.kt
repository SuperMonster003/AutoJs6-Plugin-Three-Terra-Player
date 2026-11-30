package io.github.supermonster003.autojs6.plugin.threeterraplayer.settings

import android.app.UiModeManager
import android.content.Context
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceClient
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceResult
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6HostAvailability

/**
 * The night mode handed to the system on API 31+: the system keeps it per package and draws the
 * starting window of the next cold start with it, so the splash screen looks like the screens
 * instead of the system.
 */
internal object ApplicationNightModePolicy {
    /**
     * A [UiModeManager] `MODE_NIGHT_*` value, or null to keep the recorded one: following AutoJs6
     * whose settings are not known for now ([hostRead]: read at least once by this process) must not
     * reset the recorded mode to the system's. AutoJs6 following the system is recorded as
     * automatic: a recorded yes or no hides the system's from the next process.
     */
    fun mode(preference: AppNightMode, host: AutoJs6AppearanceResult, hostRead: Boolean): Int? {
        val absent = host.availability == AutoJs6HostAvailability.NOT_INSTALLED ||
            host.availability == AutoJs6HostAvailability.DISABLED
        if (preference == AppNightMode.AUTOJS6 && host.snapshot == null && !(hostRead && absent)) return null
        return when (AppAppearanceController.resolveNightMode(preference, host.snapshot)) {
            AppCompatDelegate.MODE_NIGHT_YES -> UiModeManager.MODE_NIGHT_YES
            AppCompatDelegate.MODE_NIGHT_NO -> UiModeManager.MODE_NIGHT_NO
            else -> UiModeManager.MODE_NIGHT_AUTO
        }
    }
}

internal object ApplicationNightModeSync {
    @Volatile
    private var applied: Int? = null

    /** The mode last handed to the system by this process; null before the first one. */
    internal val appliedForTest: Int?
        get() = applied

    /**
     * Records the night mode of the screens with the system, once per process and on every change.
     * An unchanged mode is not sent again; a changed one makes the system relaunch the screens like
     * any other night mode change.
     */
    fun sync(context: Context, preference: AppNightMode, host: AutoJs6AppearanceResult) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val mode = ApplicationNightModePolicy.mode(preference, host, AutoJs6AppearanceClient.hasSnapshot) ?: return
        if (mode == applied) return
        val manager = context.getSystemService(UiModeManager::class.java) ?: return
        runCatching { manager.setApplicationNightMode(mode) }
        applied = mode
    }
}
