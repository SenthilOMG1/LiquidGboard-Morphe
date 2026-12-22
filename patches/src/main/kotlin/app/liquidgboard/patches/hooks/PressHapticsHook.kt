package app.liquidgboard.patches.hooks

import app.liquidgboard.patches.fingerprints.press.PressEffectCustomStrengthFingerprint
import app.liquidgboard.patches.fingerprints.press.PressEffectHapticCallFingerprint
import app.liquidgboard.patches.fingerprints.press.PressEffectTapEntryFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.HAPTICS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchAllMethodIndicesForEach
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

/**
 * Routes Gboard's key press effects to the Honor haptic engine (and to a close Android
 * fallback on other phones), so typing feels like the system keyboard of MagicOS.
 */
val pressHapticsHook = bytecodePatch(
    description = "Plays Honor's own haptic effects for key presses and releases.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        // 1. Every View.performHapticFeedback(int) -> Haptics.perform(View, int).
        PressEffectHapticCallFingerprint.matchAllMethodIndicesForEach { index ->
            val call = getInstruction<FiveRegisterInstruction>(index)
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$HAPTICS->perform(Landroid/view/View;I)Z",
            )
        }

        // 2. The tap entry point tells the haptic engine which key view was pressed.
        PressEffectTapEntryFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $HAPTICS->note(Landroid/view/View;)V",
        )

        // 3. The custom-strength path: play our own effect and skip Gboard's when we handled it.
        PressEffectCustomStrengthFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $HAPTICS->vibrate(I)Z
                move-result t0
                if-eqz t0, :gboard_vibrates
                return-void
                :gboard_vibrates
                nop
            """,
        )
    }
}
