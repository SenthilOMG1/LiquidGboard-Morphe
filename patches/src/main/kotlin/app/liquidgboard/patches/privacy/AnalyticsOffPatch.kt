package app.liquidgboard.patches.privacy

import app.liquidgboard.patches.fingerprints.analytics.CLEARCUT_SERVICE_ACTION
import app.liquidgboard.patches.fingerprints.analytics.ClearcutServiceActionFingerprint
import app.liquidgboard.patches.shared.GboardCompatibility
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val DEAD_SERVICE_ACTION = "com.liquidgboard.analytics.disabled"

/**
 * Points Gboard's Clearcut client at a service action nothing answers, so it fails to connect
 * (the normal "Play Services unavailable" path) and usage events are dropped inside the keyboard.
 * Search, voice, AI tools and flag sync use other channels and keep working.
 */
val analyticsOffPatch = bytecodePatch(
    name = "Disable Gboard analytics",
    description = "Stops Gboard from sending usage analytics to Google Play Services.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    execute {
        val match = ClearcutServiceActionFingerprint.matchOrNull()
            // Asked for and not possible: stop, never build a keyboard that quietly lacks the protection.
            ?: throw PatchException(
                "Google analytics can't be blocked in this Gboard version. Turn off \"Disable Gboard analytics\" to patch without it.",
            )
        val index = match.instructionMatches.first().index
        val register = match.method.getInstruction<OneRegisterInstruction>(index).registerA

        check(CLEARCUT_SERVICE_ACTION.isNotEmpty())
        match.method.replaceInstruction(index, "const-string v$register, \"$DEAD_SERVICE_ACTION\"")
    }
}
