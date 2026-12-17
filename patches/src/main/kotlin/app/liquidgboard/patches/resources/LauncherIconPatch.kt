package app.liquidgboard.patches.resources

import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.GboardResources
import app.liquidgboard.patches.shared.descendants
import app.morphe.patcher.patch.resourceFile
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.resourceXmlOrNull

private const val ICON_FOLDER = "icon"

/** Adaptive icon layer -> (bundled PNG, name of the drawable it becomes in the app). */
private val ICON_LAYERS = mapOf(
    "background" to ("bg.png" to "lgb_icon_bg"),
    "foreground" to ("fg.png" to "lgb_icon_fg"),
    "monochrome" to ("mono.png" to "lgb_icon_mono"),
)

/** Gboard's launcher icon is `mipmap/ic_app`, an adaptive icon of three layers. */
private val ADAPTIVE_ICON_PATHS = listOf(
    "res/mipmap-anydpi/ic_app.xml",
    "res/mipmap-anydpi-v26/ic_app.xml",
)

/**
 * Replaces Gboard's launcher icon with the LiquidGboard glass icon (adaptive: background, foreground
 * and a monochrome layer for themed icons). The round icon is dropped: MagicOS's launcher showed a
 * declared round icon as an unmasked square, while with only the adaptive icon every launcher
 * shapes it itself.
 */
val launcherIconPatch = resourcePatch(
    name = "LiquidGboard launcher icon",
    description = "Replaces Gboard's launcher icon with the LiquidGboard icon.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    execute {
        ICON_LAYERS.values.forEach { (png, drawable) ->
            val bytes = checkNotNull(object {}.javaClass.classLoader.getResourceAsStream("$ICON_FOLDER/$png")) {
                "Icon layer $png is missing from the patches"
            }.use { it.readBytes() }
            resourceFile("res/drawable-nodpi/$drawable.png", false).writeBytes(bytes)
        }

        val adaptiveIcon = ADAPTIVE_ICON_PATHS.firstNotNullOfOrNull { resourceXmlOrNull(it) }
            ?: error("Gboard's adaptive launcher icon (mipmap/ic_app) not found")
        adaptiveIcon.use { icon ->
            icon.root.children.forEach { layer ->
                val (_, drawable) = ICON_LAYERS[layer.tag] ?: return@forEach
                layer.setAttribute("android:drawable", "@drawable/$drawable")
            }
        }

        resourceXml(GboardResources.MANIFEST).use { manifest ->
            (sequenceOf(manifest.root) + manifest.root.descendants())
                .filter { it.hasAttribute("android:roundIcon") }
                .toList()
                .forEach { it.removeAttribute("android:roundIcon") }
        }
    }
}
