package app.liquidgboard.patches.shared

import app.morphe.patcher.patch.resourceXml

/** The package name the patched keyboard installs under (set by the package rename patch). */
internal fun patchedPackageName(): String =
    resourceXml(GboardResources.MANIFEST).use { it.root.attribute("package") }
        ?: error("Manifest has no package name")
