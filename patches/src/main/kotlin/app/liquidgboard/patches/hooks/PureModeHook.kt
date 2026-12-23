package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.fingerprints.prefs.BooleanSettingReaderFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.PURE_PREFS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.liquidgboard.patches.shared.reportSkipped
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * Pure mode: while it is on, Gboard reads its number row, hint and extra-key settings as off. Its
 * saved settings are never written, so they count again as soon as Pure mode is switched off.
 */
val pureModeHook = bytecodePatch(
    description = "Lets Pure mode hide the number row, key hints and extra keys.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        val reader = BooleanSettingReaderFingerprint.matchOrNull()
            ?: return@execute reportSkipped("Pure mode", "Pure mode keeps the number row, hints and extra keys.")
        reader.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $PURE_PREFS->off(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :gboard_value
                const/4 v0, 0x0
                return v0
                :gboard_value
                nop
            """,
        )
    }
}
