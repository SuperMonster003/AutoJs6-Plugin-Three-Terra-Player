package io.github.supermonster003.autojs6.plugin.threeterraplayer.settings

import android.app.UiModeManager
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceResult
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6AppearanceSnapshot
import io.github.supermonster003.autojs6.plugin.threeterraplayer.theme.AutoJs6HostAvailability
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as HostContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ApplicationNightModePolicyTest {
    private val policies = listOf(HostContract.DARK_MODE_FOLLOW_SYSTEM, HostContract.DARK_MODE_LIGHT, HostContract.DARK_MODE_DARK)
    private val unreadable = AutoJs6HostAvailability.entries.filter { it != AutoJs6HostAvailability.AVAILABLE }

    @Test
    fun aFixedChoiceAndFollowingTheSystemDoNotDependOnAutoJs6() {
        (policies.map(::host) + unreadable.map { AutoJs6AppearanceResult(it) }).forEach { host ->
            listOf(true, false).forEach { read ->
                assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModePolicy.mode(AppNightMode.DARK, host, read))
                assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModePolicy.mode(AppNightMode.LIGHT, host, read))
                assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModePolicy.mode(AppNightMode.SYSTEM, host, read))
            }
        }
    }

    @Test
    fun followingAutoJs6RecordsItsPolicyFromTheCopyAndFromARead() {
        listOf(true, false).forEach { read ->
            assertEquals(UiModeManager.MODE_NIGHT_YES, follow(host(HostContract.DARK_MODE_DARK), read))
            assertEquals(UiModeManager.MODE_NIGHT_NO, follow(host(HostContract.DARK_MODE_LIGHT), read))
            assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(host(HostContract.DARK_MODE_FOLLOW_SYSTEM), read))
        }
    }

    @Test
    fun anAutoJs6ThatIsNotReadYetOrNotReadableForNowKeepsTheRecordedMode() {
        unreadable.forEach { assertNull(follow(AutoJs6AppearanceResult(it), read = false)) }
        assertNull(follow(AutoJs6AppearanceResult(AutoJs6HostAvailability.CONTRACT_UNAVAILABLE), read = true))
    }

    @Test
    fun aMissingOrDisabledAutoJs6IsAutomatic() {
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(AutoJs6AppearanceResult(AutoJs6HostAvailability.NOT_INSTALLED), read = true))
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(AutoJs6AppearanceResult(AutoJs6HostAvailability.DISABLED), read = true))
    }

    private fun follow(host: AutoJs6AppearanceResult, read: Boolean) = ApplicationNightModePolicy.mode(AppNightMode.AUTOJS6, host, read)

    /** The active night mode is the opposite of the policy: only the policy may decide. */
    private fun host(policy: String) = AutoJs6AppearanceResult(
        AutoJs6HostAvailability.AVAILABLE,
        AutoJs6AppearanceSnapshot(1L, "1", -1, -1, -1, policy, policy != HostContract.DARK_MODE_DARK, "en", "en"),
    )
}
