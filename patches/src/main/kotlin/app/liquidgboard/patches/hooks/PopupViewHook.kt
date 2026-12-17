package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.shared.GboardClasses
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.addGlassAttachHook
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefByOrNull
import com.android.tools.smali.dexlib2.iface.ClassDef

private val POPUP_SUPERCLASSES = setOf("Landroid/widget/LinearLayout;", "Landroid/widget/FrameLayout;")

/**
 * Gboard's popup views (long-press accents, key previews, the emoji picker pop-ups) are View
 * subclasses with one shared constructor-like method whose parameters are
 * `(SoftKeyboardView, View, x, y, ActionDef, ...)`. Names are obfuscated, the shape is not.
 */
private fun ClassDef.isPopupView(): Boolean =
    superclass in POPUP_SUPERCLASSES && methods.any { method ->
        val params = method.parameterTypes
        params.size >= 5 &&
            params[0] == GboardClasses.SOFT_KEYBOARD_VIEW &&
            params[4] == GboardClasses.ACTION_DEF
    }

/** Glass on every popup view, and on the draggable access-point popup. */
val popupViewHook = bytecodePatch(
    description = "Adds glass to the key popups.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        val popupTypes = mutableListOf<String>()
        classDefForEach { if (it.isPopupView()) popupTypes += it.type }
        popupTypes += GboardClasses.ACCESS_POINT_DRAG_POPUP

        var hooked = 0
        popupTypes.distinct().forEach { type ->
            // The drag popup is optional; popups that already declare the method are left alone.
            val popup = mutableClassDefByOrNull(type) ?: return@forEach
            if (popup.addGlassAttachHook("popup")) hooked++
        }
        if (hooked == 0) throw PatchException("No popup views found: Gboard's popup shape changed")
    }
}
