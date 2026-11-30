package io.github.supermonster003.autojs6.plugin.threeterraplayer.theme

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.core.content.edit
import androidx.core.net.toUri
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as HostContract

internal enum class ThemeSourceMode {
    AUTOJS6,
    PRESET,
    CUSTOM,
}

internal data class ThemeSourcePreference(
    val mode: ThemeSourceMode = ThemeSourceMode.AUTOJS6,
    val presetKey: String? = null,
    val customColor: Int = AudioThemePaletteGenerator.AUTOJS6_FALLBACK_SOURCE,
)

internal data class ThemePreset(
    val key: String,
    val color: Int,
)

/** Material Design 500 colors used by the classic Material Dialog color selector. */
internal object ThemePresetCatalog {
    val colors: List<ThemePreset> = listOf(
        ThemePreset("red", 0xFFF44336.toInt()),
        ThemePreset("pink", 0xFFE91E63.toInt()),
        ThemePreset("purple", 0xFF9C27B0.toInt()),
        ThemePreset("deep_purple", 0xFF673AB7.toInt()),
        ThemePreset("indigo", 0xFF3F51B5.toInt()),
        ThemePreset("blue", 0xFF2196F3.toInt()),
        ThemePreset("light_blue", 0xFF03A9F4.toInt()),
        ThemePreset("cyan", 0xFF00BCD4.toInt()),
        ThemePreset("teal", 0xFF009688.toInt()),
        ThemePreset("green", 0xFF4CAF50.toInt()),
        ThemePreset("light_green", 0xFF8BC34A.toInt()),
        ThemePreset("lime", 0xFFCDDC39.toInt()),
        ThemePreset("yellow", 0xFFFFEB3B.toInt()),
        ThemePreset("amber", 0xFFFFC107.toInt()),
        ThemePreset("orange", 0xFFFF9800.toInt()),
        ThemePreset("deep_orange", 0xFFFF5722.toInt()),
        ThemePreset("brown", 0xFF795548.toInt()),
        ThemePreset("gray", 0xFF9E9E9E.toInt()),
        ThemePreset("blue_gray", 0xFF607D8B.toInt()),
    )

    fun find(key: String?): ThemePreset? = colors.firstOrNull { it.key == key }
}

internal object ThemeSourcePolicy {
    fun normalize(preference: ThemeSourcePreference): ThemeSourcePreference = when (preference.mode) {
        ThemeSourceMode.AUTOJS6 -> ThemeSourcePreference(
            customColor = AudioThemePaletteGenerator.opaque(preference.customColor),
        )
        ThemeSourceMode.PRESET -> ThemePresetCatalog.find(preference.presetKey)?.let { preset ->
            ThemeSourcePreference(
                mode = ThemeSourceMode.PRESET,
                presetKey = preset.key,
                customColor = AudioThemePaletteGenerator.opaque(preference.customColor),
            )
        } ?: ThemeSourcePreference(
            customColor = AudioThemePaletteGenerator.opaque(preference.customColor),
        )
        ThemeSourceMode.CUSTOM -> ThemeSourcePreference(
            mode = ThemeSourceMode.CUSTOM,
            customColor = AudioThemePaletteGenerator.opaque(preference.customColor),
        )
    }

    fun resolveColor(preference: ThemeSourcePreference, hostColor: Int?): Int {
        val normalized = normalize(preference)
        return when (normalized.mode) {
            ThemeSourceMode.AUTOJS6 -> hostColor
                ?.let(AudioThemePaletteGenerator::opaque)
                ?: AudioThemePaletteGenerator.AUTOJS6_FALLBACK_SOURCE
            ThemeSourceMode.PRESET -> ThemePresetCatalog.find(normalized.presetKey)?.color
                ?: AudioThemePaletteGenerator.AUTOJS6_FALLBACK_SOURCE
            ThemeSourceMode.CUSTOM -> normalized.customColor
        }
    }
}

internal class ThemePreferenceStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        PREFERENCES_NAME,
        Context.MODE_PRIVATE,
    )

    fun load(): ThemeSourcePreference = ThemeSourcePolicy.normalize(
        ThemeSourcePreference(
            mode = preferences.getString(KEY_MODE, null)
                ?.let { value -> runCatching { ThemeSourceMode.valueOf(value) }.getOrNull() }
                ?: ThemeSourceMode.AUTOJS6,
            presetKey = preferences.getString(KEY_PRESET, null),
            customColor = preferences.getInt(
                KEY_CUSTOM_COLOR,
                AudioThemePaletteGenerator.AUTOJS6_FALLBACK_SOURCE,
            ),
        ),
    )

    fun save(preference: ThemeSourcePreference): Boolean {
        val normalized = ThemeSourcePolicy.normalize(preference)
        if (normalized == load()) return false
        preferences.edit {
            putString(KEY_MODE, normalized.mode.name)
            putString(KEY_PRESET, normalized.presetKey)
            putInt(KEY_CUSTOM_COLOR, normalized.customColor)
            putLong(KEY_REVISION, revision() + 1L)
        }
        return true
    }

    fun revision(): Long = preferences.getLong(KEY_REVISION, 0L)

    private companion object {
        const val PREFERENCES_NAME = "audio_player_theme"
        const val KEY_MODE = "source_mode"
        const val KEY_PRESET = "preset_key"
        const val KEY_CUSTOM_COLOR = "custom_color"
        const val KEY_REVISION = "revision"
    }
}

internal enum class AutoJs6HostAvailability {
    AVAILABLE,
    NOT_INSTALLED,
    DISABLED,
    CONTRACT_UNAVAILABLE,
}

internal data class AutoJs6AppearanceSnapshot(
    val hostVersionCode: Long,
    val hostVersionName: String,
    val themeColorPrimary: Int,
    val themeColorPrimaryDark: Int,
    val themeColorAccent: Int,
    val darkModePolicy: String,
    val darkModeActive: Boolean,
    val languageTag: String,
    val resolvedLanguageTag: String,
)

internal data class AutoJs6AppearanceResult(
    val availability: AutoJs6HostAvailability,
    val snapshot: AutoJs6AppearanceSnapshot? = null,
) {
    init {
        require((availability == AutoJs6HostAvailability.AVAILABLE) == (snapshot != null))
    }

    val available: Boolean
        get() = snapshot != null
}

/**
 * The last host snapshot stored for the next process: a cache, not a user choice, so neither a
 * settings export nor a backup lists it. Pure JVM apart from the preferences.
 */
internal object AutoJs6AppearanceCopy {
    const val FILE = "host-appearance"
    private const val KEY_VERSION_CODE = "versionCode"
    private const val KEY_VERSION_NAME = "versionName"
    private const val KEY_PRIMARY = "primary"
    private const val KEY_PRIMARY_DARK = "primaryDark"
    private const val KEY_ACCENT = "accent"
    private const val KEY_DARK_MODE_POLICY = "darkModePolicy"
    private const val KEY_DARK = "dark"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_RESOLVED_LANGUAGE = "resolvedLanguage"

    /** The preference entries of [snapshot]: Long, Int, Boolean or String values. */
    fun entries(snapshot: AutoJs6AppearanceSnapshot): Map<String, Any> = linkedMapOf(
        KEY_VERSION_CODE to snapshot.hostVersionCode,
        KEY_VERSION_NAME to snapshot.hostVersionName,
        KEY_PRIMARY to snapshot.themeColorPrimary,
        KEY_PRIMARY_DARK to snapshot.themeColorPrimaryDark,
        KEY_ACCENT to snapshot.themeColorAccent,
        KEY_DARK_MODE_POLICY to snapshot.darkModePolicy,
        KEY_DARK to snapshot.darkModeActive,
        KEY_LANGUAGE to snapshot.languageTag,
        KEY_RESOLVED_LANGUAGE to snapshot.resolvedLanguageTag,
    )

    /** The stored copy, or null when a part is missing or malformed. */
    fun fromStored(values: Map<String, *>): AutoJs6AppearanceSnapshot? {
        return AutoJs6AppearanceSnapshot(
            hostVersionCode = values[KEY_VERSION_CODE] as? Long ?: return null,
            hostVersionName = values[KEY_VERSION_NAME] as? String ?: return null,
            themeColorPrimary = values[KEY_PRIMARY] as? Int ?: return null,
            themeColorPrimaryDark = values[KEY_PRIMARY_DARK] as? Int ?: return null,
            themeColorAccent = values[KEY_ACCENT] as? Int ?: return null,
            darkModePolicy = values[KEY_DARK_MODE_POLICY] as? String ?: return null,
            darkModeActive = values[KEY_DARK] as? Boolean ?: return null,
            languageTag = values[KEY_LANGUAGE] as? String ?: return null,
            resolvedLanguageTag = values[KEY_RESOLVED_LANGUAGE] as? String ?: return null,
        )
    }

    fun load(context: Context): AutoJs6AppearanceSnapshot? =
        runCatching { fromStored(preferences(context).all) }.getOrNull()

    /** Stores [snapshot]; null clears the copy, so a missing host falls back to the system. */
    fun store(context: Context, snapshot: AutoJs6AppearanceSnapshot?) {
        val editor = preferences(context).edit().clear()
        snapshot?.let(::entries)?.forEach { (key, value) ->
            when (value) {
                is Long -> editor.putLong(key, value)
                is Int -> editor.putInt(key, value)
                is Boolean -> editor.putBoolean(key, value)
                else -> editor.putString(key, value.toString())
            }
        }
        editor.apply()
    }

    private fun preferences(context: Context) =
        (context.applicationContext ?: context).getSharedPreferences(FILE, Context.MODE_PRIVATE)
}

/** Strict client for AutoJs6's read-only, signature-protected official-plugin settings provider. */
internal object AutoJs6AppearanceClient {
    private val settingsUri = HostContract.CONTENT_URI.toUri()

    @Volatile private var cached: AutoJs6AppearanceResult? = null

    /** Replaced by instrumentation only. */
    @Volatile internal var reader: (Context) -> AutoJs6AppearanceResult = ::queryBlocking
    @Volatile private var loaded = false
    internal val hasSnapshot: Boolean get() = loaded
    private val refreshing = java.util.concurrent.atomic.AtomicBoolean(false)
    private val listeners = java.util.concurrent.CopyOnWriteArraySet<() -> Unit>()
    private val worker by lazy { java.util.concurrent.Executors.newSingleThreadExecutor { Thread(it, "host-appearance") } }
    private val main by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }

    /** UI callers read a snapshot; all provider/package IO runs on the application worker. */
    fun query(context: Context): AutoJs6AppearanceResult {
        if (!loaded) refresh(context)
        return current(context)
    }

    /**
     * Before the first read of a process this is the copy the previous process stored, so a cold
     * start draws its first frame in the last AutoJs6 language, night mode and theme and the read
     * only recreates the screen when AutoJs6 changed meanwhile.
     */
    private fun current(context: Context): AutoJs6AppearanceResult = cached ?: synchronized(this) {
        cached ?: AutoJs6AppearanceCopy.load(context).let { copy ->
            if (copy == null) AutoJs6AppearanceResult(AutoJs6HostAvailability.NOT_INSTALLED)
            else AutoJs6AppearanceResult(AutoJs6HostAvailability.AVAILABLE, copy)
        }.also { cached = it }
    }

    fun addListener(listener: () -> Unit) { listeners += listener }
    fun removeListener(listener: () -> Unit) { listeners -= listener }

    fun refresh(context: Context) {
        if (!refreshing.compareAndSet(false, true)) return
        val app = context.applicationContext
        worker.execute {
            val latest = runCatching { reader(app) }.getOrElse {
                AutoJs6AppearanceResult(AutoJs6HostAvailability.CONTRACT_UNAVAILABLE)
            }
            val changed = latest != current(app)
            cached = latest
            loaded = true
            if (changed) AutoJs6AppearanceCopy.store(app, latest.snapshot)
            refreshing.set(false)
            if (changed) main.post { listeners.forEach { it() } }
        }
    }

    private fun queryBlocking(context: Context): AutoJs6AppearanceResult {
        val hostAvailability = inspectHostPackage(context)
        if (hostAvailability != AutoJs6HostAvailability.AVAILABLE) {
            return AutoJs6AppearanceResult(hostAvailability)
        }
        val response = runCatching {
            context.contentResolver.acquireUnstableContentProviderClient(settingsUri)?.use { client ->
                client.call(HostContract.METHOD_GET_SETTINGS, null, null)
            }
        }.getOrNull() ?: return AutoJs6AppearanceResult(
            AutoJs6HostAvailability.CONTRACT_UNAVAILABLE,
        )
        val snapshot = runCatching {
            require(
                response.getInt(HostContract.KEY_PROTOCOL_VERSION, 0) ==
                    HostContract.PROTOCOL_VERSION,
            )
            require(response.getString(HostContract.KEY_HOST_PACKAGE_NAME) == HostContract.HOST_PACKAGE_NAME)
            require(response.containsKey(HostContract.KEY_THEME_COLOR_PRIMARY))
            require(response.containsKey(HostContract.KEY_THEME_COLOR_PRIMARY_DARK))
            require(response.containsKey(HostContract.KEY_THEME_COLOR_ACCENT))
            require(response.containsKey(HostContract.KEY_DARK_MODE_POLICY))
            require(response.containsKey(HostContract.KEY_DARK_MODE_ACTIVE))
            require(response.containsKey(HostContract.KEY_LANGUAGE_TAG))
            require(response.containsKey(HostContract.KEY_RESOLVED_LANGUAGE_TAG))
            AutoJs6AppearanceSnapshot(
                hostVersionCode = response.getLong(HostContract.KEY_HOST_VERSION_CODE, 0L),
                hostVersionName = response.getString(HostContract.KEY_HOST_VERSION_NAME).orEmpty(),
                themeColorPrimary = AudioThemePaletteGenerator.opaque(
                    response.getInt(HostContract.KEY_THEME_COLOR_PRIMARY),
                ),
                themeColorPrimaryDark = AudioThemePaletteGenerator.opaque(
                    response.getInt(HostContract.KEY_THEME_COLOR_PRIMARY_DARK),
                ),
                themeColorAccent = AudioThemePaletteGenerator.opaque(
                    response.getInt(HostContract.KEY_THEME_COLOR_ACCENT),
                ),
                darkModePolicy = requireNotNull(
                    response.getString(HostContract.KEY_DARK_MODE_POLICY),
                ),
                darkModeActive = response.getBoolean(HostContract.KEY_DARK_MODE_ACTIVE),
                languageTag = requireNotNull(response.getString(HostContract.KEY_LANGUAGE_TAG)),
                resolvedLanguageTag = requireNotNull(
                    response.getString(HostContract.KEY_RESOLVED_LANGUAGE_TAG),
                ),
            )
        }.getOrNull() ?: return AutoJs6AppearanceResult(
            AutoJs6HostAvailability.CONTRACT_UNAVAILABLE,
        )
        return AutoJs6AppearanceResult(AutoJs6HostAvailability.AVAILABLE, snapshot)
    }

    private fun inspectHostPackage(context: Context): AutoJs6HostAvailability {
        val packageManager = context.packageManager
        val applicationInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                packageManager.getApplicationInfo(
                    HostContract.HOST_PACKAGE_NAME,
                    PackageManager.ApplicationInfoFlags.of(
                        PackageManager.MATCH_DISABLED_COMPONENTS.toLong(),
                    ),
                )
            } else {
                @Suppress("DEPRECATION")
                packageManager.getApplicationInfo(
                    HostContract.HOST_PACKAGE_NAME,
                    PackageManager.MATCH_DISABLED_COMPONENTS,
                )
            }
        }.getOrNull() ?: return AutoJs6HostAvailability.NOT_INSTALLED
        val enabledSetting = runCatching {
            packageManager.getApplicationEnabledSetting(HostContract.HOST_PACKAGE_NAME)
        }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        val enabled = when (enabledSetting) {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_UNTIL_USED,
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER,
            -> false
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
            else -> applicationInfo.enabled
        }
        return if (enabled) AutoJs6HostAvailability.AVAILABLE else AutoJs6HostAvailability.DISABLED
    }
}

internal data class ResolvedAudioTheme(
    val preference: ThemeSourcePreference,
    val hostResult: AutoJs6AppearanceResult?,
    val palette: AudioThemePalette,
)

internal object AudioThemeResolver {
    fun resolve(context: Context, suppliedHostResult: AutoJs6AppearanceResult? = null): ResolvedAudioTheme {
        val preference = ThemePreferenceStore(context).load()
        val hostResult = if (preference.mode == ThemeSourceMode.AUTOJS6) {
            suppliedHostResult ?: AutoJs6AppearanceClient.query(context)
        } else {
            null
        }
        val sourceColor = ThemeSourcePolicy.resolveColor(
            preference,
            hostResult?.snapshot?.themeColorPrimary,
        )
        val dark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
            Configuration.UI_MODE_NIGHT_YES
        return ResolvedAudioTheme(
            preference = preference,
            hostResult = hostResult,
            palette = AudioThemePaletteGenerator.generate(sourceColor, dark, hostResult?.snapshot?.themeColorAccent ?: sourceColor),
        )
    }
}
