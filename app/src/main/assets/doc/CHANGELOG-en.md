******

### Release History

******

# v1.7.4

###### 2026/12/04

* `Fix` When the plugin appearance differs from the system (for example a light system with the plugin following a dark AutoJs6), a cold start first showed the system's night mode and language and then jumped to the plugin's. The plugin now remembers the last AutoJs6 language, night mode and theme color, so the first screen of a cold start already uses them; on Android 12 and later it also tells the system its appearance, so from the second start after installation the splash screen uses it right away too (on Android 11 and earlier the splash screen still follows the system)
* `Fix` In light mode, the player's top-right overflow menu showed white text on a light surface, which made the Settings entry unreadable
* `Improvement` The player's top-right overflow menu now uses the same neutral gray surfaces as the player and stands apart from the toolbar in dark mode

# v1.7.3

###### 2026/11/19

* `Improvement` The release history page expands and collapses by version: a collapsed version shows its date and the number of entries per category, an expanded one names each category once; all versions can be expanded or collapsed at once, the newest one opens expanded and the subtitle shows the plugin name
* `Improvement` Rewrote the instructions shown in Plugin center in four parts: getting started, main features, requirements and FAQ
* `Dependency` Added Jetpack Compose BOM 2026.09.00 (release history page)
* `Dependency` Upgraded shared build plugins version 1.9.0 -> 1.9.7

# v1.7.2

###### 2026/11/07

* `Fix` In multiple selections in the AutoJs6 file manager, the option "Play selected audio" of this plugin no longer appears in English in other interface languages

# v1.7.1

###### 2026/11/07

* `Improvement` When the AutoJs6 file manager offers options of the same name for a multiple selection, the options of this plugin are marked "3-Terra Player", named as in the Plugin Center (requires AutoJs6 6.8.1 or later)

# v1.7.0

###### 2026/11/04

* `Feature` Launcher icon choices in Settings: adaptive light, adaptive dark, adaptive automatic (default), or transparent background. Automatic colors and transparent rendering depend on the launcher; it may cache icons or add a background. Some home-screen shortcuts may need to be added again after a change
* `Feature` Unified language, night mode, theme color and launcher icon settings, with explicit confirmation, 16 color presets and HEX/RGB preview. App appearance follows AutoJs6 by default and falls back safely when the host is unavailable
* `Fix` In the Arabic interface, 3-Terra Player no longer appears reversed as Terra Player-3
* `Fix` AutoJs6 could not wake the plugin because the activation entry was resolved against the old application package name
* `Improvement` Neutral surfaces and readable themed Material 3 controls and dialogs, consistent spacing, outline icons and dividers. Automatic launcher icons are the new default; upgrades preserve explicit choices and normalize duplicate entries
* `Improvement` Consistent visual sizing for launcher and Plugin Center icons, with transparent backgrounds and neutral black, white or grayscale artwork
* `Improvement` Plugin Center icons use the sizes, positions, light and dark artwork, and circular backgrounds adjusted in Icon Studio, retaining reproducible sources and parameters
* `Improvement` Android App info icons share Icon Studio artwork and light/dark backgrounds while preserving transparent Plugin Center artwork and existing launcher choices
* `Improvement` Consistent punctuation in the interface text of every language, including Arabic commas and semicolons

# v1.6.2

###### 2026/09/29

* `Fix` SDK XML v4 parsing warnings with AGP 9.1 and APK native alignment checks incorrectly triggered by JVM unit-test assembly tasks, using shared build plugins 1.8.3
* `Improvement` Raise targetSdk to 37 (Android 17) after compileSdk; the plugin's behavior does not depend on the new target
* `Improvement` Unify Three series launcher icons with light artwork on a stable dark background, while plugin-center and in-app icons remain transparent and follow the application theme; prevent nested launcher backgrounds on some devices

# v1.6.1

###### 2026/09/15

* `Improvement` Raise compileSdk to 37 (Android 17); targetSdk stays at 36 until the behavior that depends on the target is verified

# v1.6.0

###### 2026/09/13

* `Feature` Local playlists: M3U/M3U8, PLS, XSPF, WPL, ASX/WAX/WVX, MPCPL, DPL preserve order, titles and repeated entries. Host playback reads the same folder; standalone playback asks for the playlist folder to resolve relative paths. One list at a time, up to 128 items. Network URLs, HLS and nested playlists are not supported
* `Fix` Language and night-mode dialog choices now use Material Body1 at 16sp instead of the oversized platform list text
* `Fix` Keep the plugin version date in English regardless of the build machine locale
* `Improvement` Consistent localized resources, explicit plugin activation and validated release preparation

# v1.5.0

###### 2026/09/12

* `Feature` Album artwork now generates a readable live color palette for the player gradient, toolbar, controls, and queue; screens draw edge to edge around status bars, cutouts, and gesture areas
* `Feature` Playback settings now include a saved default speed, 5 / 10 / 15 / 30-second rewind and fast-forward increments, and selectable queue-finished behavior: stop, return to the beginning and pause, or replay
* `Feature` Added compact play / pause and artwork transitions plus system-respecting haptic feedback for key playback actions; disabling system animations switches every state directly
* `Fix` Language and night-mode dialog choices now use Material Body1 at 16sp instead of the oversized platform list text
* `Improvement` Artwork decoding and 64x64 color sampling run off the main thread; arbitrary cover colors retain the existing 4.5:1 text and 3:1 outline contrast gates
* `Improvement` Completed the playback visualization feasibility study and an RMS bucket prototype: platform Visualizer remains excluded because it requires recording permission, while a permission-free Media3 PCM tap is documented for future benchmark work
* `Improvement` Standardize the README layout and Gradle platform version management
* `Improvement` Refine the plugin description and normalize punctuation in multilingual resources
* `Improvement` Rename the external viewing entry to External Viewer for consistent viewer semantics
* `Improvement` Open the built-in release history page from the release history button in the update dialog
* `Improvement` Build verification rejects accidental native dependencies and produces a JSON report

# v1.4.1

###### 2026/08/31

* `Feature` The standalone app now restores the last queue, current track, stopped position, repeat mode, shuffle state, and speed when reopened from the launcher; restored sessions stay paused, and only system-picker queues with durable read access are saved
* `Fix` Fixed the player's top-right overflow menu showing white text on a white surface under some themes, which made the Settings entry unreadable
* `Improvement` The AutoJs6 source in theme color settings is now consistently labeled `Follow AutoJs6`; the color picker shows the host color's HEX value directly
* `Improvement` Completed a basic manual review of all ten README, CHANGELOG, and plugin instruction translations, and moved project and in-app update links to the official 3-Terra Player repository

# v1.4.0

###### 2026/08/29

* `Feature` Overhauled system media notification: dedicated previous / next / shuffle toggle / exit buttons with the app's own monochrome icon, and the shuffle state stays in sync with the player
* `Fix` Fixed the plugin possibly being auto-marked as faulty and disabled in the AutoJs6 plugin center: plugin info and the file manager action now use separate service endpoints
* `Fix` Clearing the play queue no longer leaves stale info behind: the screen enters an explicit empty state, and the playback, seek, speed, timer, and A-B controls are disabled together
* `Fix` Fixed the play button shadow being clipped by the bottom area; radio buttons, checkboxes, progress bars, and buttons in the settings and update dialogs now follow the theme color
* `Improvement` The app and plugin are officially renamed 3-Terra Player: the application ID stays the same, so it upgrades in place and existing settings are untouched
* `Improvement` The player's top-right menu is trimmed to a single Settings entry, removing the palette button that duplicated the settings page

# v1.3.0

###### 2026/08/29

* `Feature` Added a standalone app mode: pick up to 128 audio files from the start page and play them in a row, no AutoJs6 required
* `Feature` Added a settings page: language, night mode, theme color, resume playback, update checks, release history, and app info in one place; language and appearance follow AutoJs6 by default and fall back to built-in defaults when the host is unavailable
* `Feature` Added manual and once-daily automatic update checks, with per-version ignore support and a built-in localized release history
* `Fix` Fixed the theme color always reporting the host color as unavailable when following AutoJs6
* `Fix` Every entry the host recognizes as audio in the file manager (now including WMA) can invoke this plugin directly
* `Improvement` Resume playback remembers only the most recently opened file: opening another file or finishing playback clears the old record automatically
* `Improvement` The player screen keeps a fixed three-line info area and fills in sample rate and bit rate, so the layout no longer jumps while switching tracks or loading tags
* `Improvement` The A-B loop is now a three-tap cycle of set point A, set point B, and clear; spacing and icon alignment of the bottom controls are polished as well

# v1.2.2

###### 2026/08/27

* `Fix` Fixed every audio file reporting an invalid audio request after upgrading the plugin in place: the entry now accepts legacy read-only requests cached by a running host
* `Fix` Fixed supported extensions such as `ogg` and `opus` being rejected on devices with broken MIME tables: an extension allowlist now provides stable canonical audio types
* `Improvement` Rejected requests now log a privacy-safe reason code (no file names, paths, or URIs), making feedback and diagnosis easier

# v1.2.1

###### 2026/08/27

* `Feature` Opening one track from the file manager now discovers the other audio files in the same folder and plays them in natural filename order: up to 128 tracks, starting from the selected one
* `Fix` Fixed legitimate playback requests being rejected on Android 7.0 because of a window flag the system attaches automatically
* `Fix` Fixed a possible crash when auto-advancing to a sibling track
* `Improvement` Same-folder discovery is strictly read-only and bounded: no subfolder recursion, no guessed file locations, no storage permission, and videos sharing an audio file's name never enter the queue
* `Improvement` The same-folder read session is owned by the background playback service and closes automatically when the queue is replaced, playback completes, or the service is destroyed
* `Dependency` Upgraded the built-in file manager action API to the backward-compatible v12; the minimum host version stays build 5276

# v1.2.0

###### 2026/08/27

* `Feature` Added multi-select playback: tick up to 128 audio files in the file manager and queue them with one tap, in exactly the selected order
* `Feature` Added previous / next controls, a queue panel with jump and remove, and sequential / shuffle / repeat-one modes
* `Feature` Added a sleep timer: 15 / 30 / 60 minute presets or a custom duration, with stop-after-current-track and a 5-second final fade-out
* `Feature` Added an A-B loop for repeating a chosen passage
* `Improvement` System media controls gained previous, next, and 10-second rewind / fast-forward commands, with notification metadata updating as the queue advances
* `Improvement` File manager request validation extends to ordered multi-select targets while keeping grants minimal and read-only
* `Dependency` Upgraded the file manager action API from v2 to v4; the minimum host version rises to build 5276
* `Dependency` Added AndroidX RecyclerView 1.4.0

# v1.1.0

###### 2026/08/27

* `Feature` Brand-new player screen: album art, title / artist / album tags, technical info, and a draggable progress bar
* `Feature` Added 10-second rewind and fast-forward, a repeat-one toggle, and 0.5x to 2x playback speed
* `Feature` Embedded tags and album art are read automatically and synced to the system media notification
* `Feature` Added resume playback: reopening the same file continues from the last position, cleared automatically once playback completes
* `Improvement` After playback ends or decoding fails, the track can be restarted right from the player without returning to the file manager
* `Improvement` Playback errors include the exact error code, making issues easier to report
* `Dependency` Added AndroidX ConstraintLayout 2.2.1
* `Dependency` Removed the unused AndroidX Media3 UI dependency

# v1.0.1

###### 2026/08/08

* `Fix` Fixed an empty service binding appearing while enabling the plugin in the plugin center
* `Improvement` The plugin name, description, and instructions read more naturally

# v1.0.0

###### 2026/08/02

* `Feature` First stable release: a Play audio action for the AutoJs6 file manager covering 18 common audio extensions, one tap to play
* `Feature` Solid playback built on Media3 ExoPlayer and MediaSessionService: background playback, audio focus handling, auto-pause on output device disconnect, and system media controls
* `Feature` Accepts read-only audio open requests from other apps; on decoder errors the file can be handed to another compatible app while avoiding self-loops
* `Feature` A strict security baseline: no storage or Internet permission, accepting and forwarding only minimal read-only grants
* `Feature` Plugin info, instructions, README, and changelog available in 10 languages
* `Dependency` Added AndroidX Media3 ExoPlayer, Session, and UI 1.10.1
