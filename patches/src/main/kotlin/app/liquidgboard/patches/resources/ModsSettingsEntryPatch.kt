package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.liquidgboard.patches.shared.patchedPackageName
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.xml.XmlElement

private const val FALLBACK_ICON = "@android:drawable/ic_menu_preferences"

/** Every element below [this], depth first. */
private fun XmlElement.descendants(): Sequence<XmlElement> =
    children.asSequence().flatMap { sequenceOf(it) + it.descendants() }

/**
 * Puts a "Mods" row at the top of Gboard's settings (which opens our settings screen) and removes
 * the Theme row: the glass replaces Gboard's themes. Settings intents that name Gboard's package
 * follow the package rename.
 */
val modsSettingsEntryPatch = resourcePatch(
    description = "Adds the Mods entry to Gboard's settings and removes the Theme entry.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(packageRenamePatch, modsActivityManifestPatch)

    execute {
        val oldPackage = packageMetadata.packageName
        val newPackage = patchedPackageName()

        for ((path, isMain) in listOf(
            GboardResources.SETTINGS_SCREEN to true,
            GboardResources.SETTINGS_SCREEN_LEGACY to false,
        )) {
            val screen = resourceXmlOrNull(path)
            if (screen == null) {
                check(!isMain) { "Gboard's settings screen $path not found" }
                continue
            }
            screen.use { document ->
                val all = document.root.descendants().toList()

                all.filter { it.attribute("android:targetPackage") == oldPackage }
                    .forEach { it.setAttribute("android:targetPackage", newPackage) }

                val theme = all.firstOrNull { it.attribute("android:fragment")?.endsWith("ThemeListingFragment") == true }
                val icon = theme?.attribute("android:icon") ?: FALLBACK_ICON
                val alreadyThere = all.any { it.attribute("android:key") == GboardResources.MODS_ENTRY_KEY }
                // Only reuse Gboard's own row type when this screen still uses it.
                val usesHeaderRows = all.any { it.tag == GboardResources.HEADER_PREFERENCE }

                if (!alreadyThere && usesHeaderRows) {
                    document.root.insertChild(0, GboardResources.PREFERENCE_CATEGORY) {
                        appendChild(GboardResources.HEADER_PREFERENCE) {
                            setAttribute("android:icon", icon)
                            setAttribute("android:persistent", "false")
                            setAttribute("android:title", "Mods")
                            setAttribute("android:summary", "LiquidGboard: glass, haptics, Rambler and more")
                            setAttribute("android:selectable", "true")
                            setAttribute("android:key", GboardResources.MODS_ENTRY_KEY)
                            appendChild("intent") {
                                setAttribute("android:targetPackage", newPackage)
                                setAttribute("android:action", "android.intent.action.MAIN")
                                setAttribute("android:targetClass", GboardResources.MODS_ACTIVITY)
                            }
                        }
                    }
                }
                theme?.remove()
            }
        }
    }
}
