package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.fingerprints.ime.ImeConfigurationChangedFingerprint
import app.liquidgboard.patches.fingerprints.ime.ImeCreateFingerprint
import app.liquidgboard.patches.fingerprints.ime.ImeUpdateSelectionFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.DARK_MODE
import app.liquidgboard.patches.shared.ExtensionClasses.HAPTICS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * The keyboard service: caret movement drives the held-delete haptic ticks, and the keyboard is
 * always in night mode so Gboard's dark theme sits under the glass.
 */
val imeServiceHook = bytecodePatch(
    description = "Hooks the keyboard service for held-delete haptics and the dark theme.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        ImeUpdateSelectionFingerprint.method.addInstructions(
            0,
            "invoke-static { p1, p3 }, $HAPTICS->selection(II)V",
        )

        // Night mode must be set before Gboard reads the configuration to pick its theme.
        ImeCreateFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            "invoke-static { p0 }, $DARK_MODE->force(Landroid/content/Context;)V",
        )
        ImeConfigurationChangedFingerprint.matchOrNull()?.method?.addInstructions(
            0,
            "invoke-static { p0, p1 }, $DARK_MODE->force(Landroid/content/Context;Landroid/content/res/Configuration;)V",
        )
    }
}
