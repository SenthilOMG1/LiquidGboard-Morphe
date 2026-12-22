package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.shared.ExtensionClasses.GLASS
import app.liquidgboard.patches.shared.GboardClasses
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.addGlassAttachHook
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.addMethod
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Every key: glass is built when it attaches, and its background is gated so Gboard's own
 * re-skinning (theme changes) cannot paint over the glass.
 */
val softKeyViewHook = bytecodePatch(
    description = "Adds glass to every key and keeps Gboard from painting over it.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        val key = mutableClassDefBy(GboardClasses.SOFT_KEY_VIEW)

        if (!key.addGlassAttachHook("key")) {
            throw PatchException("SoftKeyView already declares onAttachedToWindow")
        }
        if (key.methods.any { it.name == "setBackgroundDrawable" }) {
            throw PatchException("SoftKeyView already overrides setBackgroundDrawable")
        }

        key.addMethod(
            name = "setBackgroundDrawable",
            accessFlags = listOf(AccessFlags.PUBLIC),
            returnType = "V",
            parameters = listOf("Landroid/graphics/drawable/Drawable;"),
            smali = """
                invoke-static/range { p0 .. p1 }, $GLASS->keyBackground(Landroid/view/View;Landroid/graphics/drawable/Drawable;)Z
                move-result t0
                if-eqz t0, :set_background
                return-void
                :set_background
                invoke-super { p0, p1 }, ${key.superclass}->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V
                return-void
            """,
        )
    }
}
