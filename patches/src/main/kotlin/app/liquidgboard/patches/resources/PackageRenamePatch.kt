package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.liquidgboard.patches.shared.descendants
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

private const val DEFAULT_PACKAGE = "com.liquidgboard.keyboard"

/** Attributes that name the permission needed to reach a component. */
private val GUARD_ATTRIBUTES = listOf("android:permission", "android:readPermission", "android:writePermission")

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

            // Gboard's own permissions ("<package>.SOMETHING"): where they are declared and requested, and on
            // every component or provider path they guard.
            manifest.root.descendants().toList().forEach { element ->
                val attributes = if (element.tag == "permission" || element.tag == "uses-permission") {
                    listOf("android:name") + GUARD_ATTRIBUTES
                } else {
                    GUARD_ATTRIBUTES
                }
                attributes.forEach { attribute ->
                    val permission = element.attribute(attribute) ?: return@forEach
                    if (permission.startsWith("$oldPackage.")) {
                        element.setAttribute(attribute, newPackage + permission.removePrefix(oldPackage))
                    }
                }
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
