package io.github.supermonster003.autojs6.plugin.threeterraplayer.settings

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceClient
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceCopy
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceResult
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceSnapshot
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6HostAvailability
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as HostContract
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The night mode recorded with the system on API 31+ and the host copy of the next process. AutoJs6
 * is replaced at the reader of the client; the appearance and the copy are put back afterwards.
 * The cases that end in following the system matter in a process that started under a recorded
 * mode: run `-e held DARK|LIGHT -e class ...#hold` before each of them, in its own process.
 */
@RunWith(AndroidJUnit4::class)
class ApplicationNightModeDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private val store = AppPreferenceStore(context)
    private lateinit var before: AppNightMode
    private lateinit var reader: (Context) -> AutoJs6AppearanceResult
    private lateinit var initial: AutoJs6AppearanceResult

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        before = store.nightMode()
        reader = AutoJs6AppearanceClient.reader
        val copy = AutoJs6AppearanceCopy.load(context)
        initial = if (copy == null) AutoJs6AppearanceResult(AutoJs6HostAvailability.CONTRACT_UNAVAILABLE) else AutoJs6AppearanceResult(AutoJs6HostAvailability.AVAILABLE, copy)
        AutoJs6AppearanceClient.reader = { initial }
    }

    @After
    fun restore() {
        if (!::before.isInitialized || held != null) return
        AutoJs6AppearanceClient.reader = { initial }
        choose(before)
        refreshHost()
        openSettings()
        AutoJs6AppearanceClient.reader = reader
    }

    @Test
    fun theChosenModeAndFollowingTheSystemAreRecorded() {
        assumeTrue(held == null)
        choose(AppNightMode.DARK)
        assertTrue(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        choose(AppNightMode.LIGHT)
        assertFalse(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        choose(AppNightMode.SYSTEM)
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun followingAutoJs6RecordsItsPolicyAndKeepsItWhileItIsNotReadable() {
        assumeTrue(held == null)
        choose(AppNightMode.AUTOJS6)
        host(HostContract.DARK_MODE_DARK)
        assertTrue(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        assertEquals(HostContract.DARK_MODE_DARK, AutoJs6AppearanceCopy.load(context)?.darkModePolicy)

        AutoJs6AppearanceClient.reader = { AutoJs6AppearanceResult(AutoJs6HostAvailability.CONTRACT_UNAVAILABLE) }
        refreshHost()
        assertNull(AutoJs6AppearanceCopy.load(context))
        openSettings()
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        host(HostContract.DARK_MODE_LIGHT)
        assertFalse(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        host(HostContract.DARK_MODE_FOLLOW_SYSTEM)
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        choose(AppNightMode.AUTOJS6)
        host(HostContract.DARK_MODE_DARK)
        assertFalse(
            openSettings {
                AutoJs6AppearanceClient.reader = { result(HostContract.DARK_MODE_LIGHT) }
                AutoJs6AppearanceClient.refresh(context)
            },
        )
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
        assertEquals(HostContract.DARK_MODE_LIGHT, AutoJs6AppearanceCopy.load(context)?.darkModePolicy)
    }

    @Test
    fun choosingToFollowTheSystemInTheSettingsDrawsTheSystem() {
        assumeTrue(held == null)
        // Starts as the process was left by hold(): drawn in the recorded mode.
        val dark = openSettings {
            store.saveNightMode(AppNightMode.SYSTEM)
            AppAppearanceController.apply(it)
        }
        assertSystem(dark)
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatBeginsToFollowTheSystemDrawsTheSystem() {
        assumeTrue(held == null)
        AutoJs6AppearanceClient.reader = { result(HostContract.DARK_MODE_FOLLOW_SYSTEM) }
        choose(AppNightMode.AUTOJS6)
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    /** Records [held] as the policy of AutoJs6 for the next process (device scripts only). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        val policy = if (held == "DARK") HostContract.DARK_MODE_DARK else HostContract.DARK_MODE_LIGHT
        choose(AppNightMode.AUTOJS6)
        host(policy)
        assertEquals(held == "DARK", openSettings())
    }

    private fun choose(mode: AppNightMode) {
        store.saveNightMode(mode)
        instrumentation.runOnMainSync { AppAppearanceController.apply(context) }
    }

    private fun host(policy: String) {
        AutoJs6AppearanceClient.reader = { result(policy) }
        refreshHost()
    }

    private fun result(policy: String) = AutoJs6AppearanceResult(
        AutoJs6HostAvailability.AVAILABLE,
        AutoJs6AppearanceSnapshot(
            6641L, "6.8.0", -8_531, -8_531, -8_531, policy, policy == HostContract.DARK_MODE_DARK, "en", "en",
        ),
    )

    /** The initial read of the process may still be running: refresh() skips while one is in flight. */
    private fun refreshHost() {
        repeat(2) {
            AutoJs6AppearanceClient.refresh(context)
            SystemClock.sleep(SETTLE_MILLIS / 2)
        }
    }

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertTrue("system dark", dark)
            UiModeManager.MODE_NIGHT_NO -> assertFalse("system light", dark)
            else -> Unit
        }
    }

    /** Opens the settings, lets the host refresh settle, runs [change]; whether the screen is drawn dark. */
    private fun openSettings(change: ((SettingsActivity) -> Unit)? = null): Boolean {
        var dark = false
        ActivityScenario.launch<SettingsActivity>(Intent(context, SettingsActivity::class.java)).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            if (change != null) {
                scenario.onActivity(change)
                SystemClock.sleep(2 * SETTLE_MILLIS)
            }
            scenario.onActivity { activity ->
                dark = activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
                assertEquals("the palette follows the configuration", dark, activity.drawnDark())
            }
        }
        return dark
    }

    private fun SettingsActivity.drawnDark(): Boolean =
        androidx.core.graphics.ColorUtils.calculateLuminance(audioPalette.background or -0x1000000) < 0.5

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}
