package app.liquidgboard.patches.shared

/** Smali type descriptors of the extension classes that patched Gboard code calls into. */
object ExtensionClasses {
    const val HAPTICS = "Lcom/liquidglass/kb/Haptics;"
    const val GLASS = "Lcom/liquidglass/kb/Glass;"
    const val FLAGS = "Lcom/liquidglass/kb/Flags;"
    const val PURE_PREFS = "Lcom/liquidglass/kb/PurePrefs;"
    const val DARK_MODE = "Lcom/liquidglass/kb/DarkMode;"
}
