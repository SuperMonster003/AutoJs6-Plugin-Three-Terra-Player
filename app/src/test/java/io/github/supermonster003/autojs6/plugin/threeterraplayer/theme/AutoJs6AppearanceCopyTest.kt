package io.github.supermonster003.autojs6.plugin.threeterraplayer.theme

import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as HostContract
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AutoJs6AppearanceCopyTest {
    private val snapshot = AutoJs6AppearanceSnapshot(
        6641L, "6.8.0", -8_531, -16_777_216, -14_575_885, HostContract.DARK_MODE_DARK, true, "auto", "zh-Hans",
    )

    @Test
    fun aCompleteCopySurvivesTheRoundTrip() {
        listOf(HostContract.DARK_MODE_FOLLOW_SYSTEM, HostContract.DARK_MODE_LIGHT, HostContract.DARK_MODE_DARK).forEach { policy ->
            val stored = snapshot.copy(darkModePolicy = policy)
            assertEquals(stored, AutoJs6AppearanceCopy.fromStored(AutoJs6AppearanceCopy.entries(stored)))
        }
    }

    @Test
    fun aMissingPartIsNoCopy() {
        val entries = AutoJs6AppearanceCopy.entries(snapshot)
        assertEquals(9, entries.size)
        entries.keys.forEach { key -> assertNull(key, AutoJs6AppearanceCopy.fromStored(entries - key)) }
        assertNull(AutoJs6AppearanceCopy.fromStored(emptyMap<String, Any>()))
    }

    @Test
    fun aPartOfAnotherTypeIsNoCopy() {
        val entries = AutoJs6AppearanceCopy.entries(snapshot)
        entries.keys.forEach { key ->
            assertNull(key, AutoJs6AppearanceCopy.fromStored(entries + (key to setOf("other"))))
        }
    }
}
