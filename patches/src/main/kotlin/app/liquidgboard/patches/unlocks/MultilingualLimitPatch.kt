package app.liquidgboard.patches.unlocks

import app.liquidgboard.patches.fingerprints.language.ExtraLanguageLimitFingerprint
import app.liquidgboard.patches.shared.GboardCompatibility
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.liquidgboard.patches.shared.reportSkipped
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction

/** Gboard allows three languages at once; when a language supports multilingual typing at all, allow 99. */
val multilingualLimitPatch = bytecodePatch(
    name = "Unlimited multilingual typing",
    description = "Removes the three-language limit of Gboard's multilingual typing.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    execute {
        val match = ExtraLanguageLimitFingerprint.matchOrNull()
            ?: return@execute reportSkipped("Unlimited multilingual typing", "Gboard keeps its three-language limit.")
        val resultIndex = match.instructionMatches.last().index
        val register = match.method.getInstruction<OneRegisterInstruction>(resultIndex).registerA

        match.method.addInstructions(
            resultIndex + 1,
            """
                if-lez v$register, :keep_limit
                const/16 v$register, 0x63
                :keep_limit
                nop
            """,
        )
    }
}
