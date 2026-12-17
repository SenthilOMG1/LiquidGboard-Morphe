package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

private const val DEFAULT_PACKAGE = "com.liquidgboard.keyboard"

/**
 * Installs the patched keyboard under its own package name, next to the user's Gboard (which keeps
 * its settings and learned words). The package, the permissions the app declares and the content
 * provider authorities all follow, because two apps cannot share those.
 */
val packageRenamePatch = resourcePatch(
    name = "Install beside Gboard",
    description = "Installs LiquidGboard next to Gboard instead of replacing it.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    val newPackageOption = stringOption(
        key = "packageName",
        default = DEFAULT_PACKAGE,
        title = "Package name",
        description = "Package name of the patched keyboard. Keep the default to install it next to Gboard.",
        required = true,
    ) { it!!.matches(Regex("^[a-zA-Z][a-zA-Z0-9_]*(\\.[a-zA-Z][a-zA-Z0-9_]*)+$")) }

    execute {
        val oldPackage = packageMetadata.packageName
        val newPackage = newPackageOption.value!!

        resourceXml(GboardResources.MANIFEST).use { manifest ->
            manifest.root.setAttribute("package", newPackage)

            // Permissions the app declares ("<package>.SOMETHING"), and every use of them.
            manifest.elements("permission").forEach { permission ->
                val name = permission.attribute("android:name").orEmpty()
                if (!name.startsWith("$oldPackage.")) return@forEach
                val renamed = name.replaceFirst(oldPackage, newPackage)
                permission.setAttribute("android:name", renamed)
                manifest.elements("uses-permission")
                    .firstOrNull { it.attribute("android:name") == name }
                    ?.setAttribute("android:name", renamed)
            }

            // Content provider authorities must be unique on the device.
            manifest.elements("provider").forEach { provider ->
                val authorities = provider.attribute("android:authorities").orEmpty()
                if (oldPackage in authorities) {
                    provider.setAttribute("android:authorities", authorities.replace(oldPackage, newPackage))
                }
            }
        }
    }
}
