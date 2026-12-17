package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml

private val REMOVED_PERMISSIONS = listOf(
    "android.permission.INJECT_KEY_EVENTS",
    "android.permission.GET_PACKAGE_SIZE",
)

/** Registers the Mods settings screen, renames the app and trims what Gboard asks of Android. */
val modsActivityManifestPatch = resourcePatch(
    description = "Adds the Mods settings screen and the LiquidGboard app name.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(packageRenamePatch)

    execute {
        resourceXml(GboardResources.MANIFEST).use { manifest ->
            val application = manifest.elements("application").single()

            // Exported: Gboard's own settings screen opens it with an intent.
            application.appendChild("activity") {
                setAttribute("android:name", GboardResources.MODS_ACTIVITY)
                setAttribute("android:exported", "true")
                setAttribute("android:label", GboardResources.APP_LABEL)
                setAttribute("android:theme", "@android:style/Theme.DeviceDefault.DayNight")
                setAttribute("android:taskAffinity", "")
            }

            application.setAttribute("android:allowBackup", "false")
            application.setAttribute("android:label", GboardResources.APP_LABEL)

            manifest.elements("uses-permission")
                .filter { permission ->
                    val name = permission.attribute("android:name").orEmpty()
                    name in REMOVED_PERMISSIONS || "READ_DEVICE_ORIGIN_FIRST_PARTY" in name
                }
                .toList()
                .forEach { it.remove() }

            // A fresh version code makes Gboard rebuild its cached keyboard layouts, which the
            // patched settings and key skins need. Minutes since 1970 keep it rising.
            manifest.root.setAttribute(
                "android:versionCode",
                (176027078L + System.currentTimeMillis() / 60000L).toString(),
            )
        }
    }
}
