package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.fingerprints.rambler.RamblerDetachedFingerprint
import app.liquidgboard.patches.fingerprints.rambler.RamblerVisibilityFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.GLASS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.liquidgboard.patches.shared.reportAbsent

/**
 * The Rambler voice widget's glow follows the keyboard glass. Gboard builds without the widget
 * (it ships in a feature split) are left alone.
 */
val ramblerWidgetHook = bytecodePatch(
    description = "Makes the Rambler voice widget glow with the glass.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        val notify = "invoke-static/range { p0 .. p0 }, $GLASS->ramblerWidget(Landroid/view/View;)V"

        listOf(RamblerDetachedFingerprint, RamblerVisibilityFingerprint).forEach { fingerprint ->
            val match = fingerprint.matchOrNull()
                ?: return@forEach reportAbsent("Rambler widget glow", "no Rambler voice widget in this Gboard build.")
            // Right after the super call.
            match.method.addInstructions(match.instructionMatches.first().index + 1, notify)
        }
    }
}
