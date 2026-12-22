package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.fingerprints.view.InputViewTouchFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.HAPTICS
import app.liquidgboard.patches.shared.GboardClasses
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.addGlassAttachHook
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.PatchException

/**
 * The keyboard view: glass is built when it attaches to its window, and every touch first goes to
 * the haptics/shortcuts code, which may take a gesture (editing shortcuts) away from Gboard.
 */
val inputViewHook = bytecodePatch(
    description = "Adds glass and touch handling to the keyboard view.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        InputViewTouchFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $HAPTICS->touchConsume(Landroid/view/View;Landroid/view/MotionEvent;)Z
                move-result t0
                if-eqz t0, :gboard_handles_touch
                const/4 t0, 0x1
                return t0
                :gboard_handles_touch
                nop
            """,
        )

        val inputView = mutableClassDefBy(GboardClasses.INPUT_VIEW)
        if (!inputView.addGlassAttachHook("attach")) {
            throw PatchException("InputView already declares onAttachedToWindow")
        }
    }
}
