package app.liquidgboard.patches.shared

/** Gboard resource files and manifest names the resource patches change. */
object GboardResources {
    const val MANIFEST = "AndroidManifest.xml"
    const val SETTINGS_SCREEN = "res/xml/settings.xml"
    const val SETTINGS_SCREEN_LEGACY = "res/xml/settings_legacy.xml"

    /** The row type Gboard's settings screen uses for its section entries. */
    const val HEADER_PREFERENCE = "com.google.android.libraries.inputmethod.settings.widget.HeaderPreference"
    const val PREFERENCE_CATEGORY = "androidx.preference.PreferenceCategory"

    /** The settings screen of the extension, opened from the "Mods" row. */
    const val MODS_ACTIVITY = "com.liquidglass.kb.SettingsActivity"
    const val MODS_ENTRY_KEY = "liquid_glass_entry"
    const val APP_LABEL = "LiquidGboard"
}
