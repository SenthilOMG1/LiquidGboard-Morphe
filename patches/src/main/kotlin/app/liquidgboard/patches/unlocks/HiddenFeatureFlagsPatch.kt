package app.liquidgboard.patches.unlocks

import app.liquidgboard.patches.fingerprints.flags.FeatureFlagValueGetterFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.FLAGS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val OBJECT_TYPE = "Ljava/lang/Object;"
private const val STRING_TYPE = "Ljava/lang/String;"

/**
 * Gboard reads every server-side feature flag through one getter. The extension sees the flag's
 * name and Google's value and may force it: Rambler voice typing, AI Writing Tools and the other
 * hidden features, each behind its own switch in the Mods settings.
 */
val hiddenFeatureFlagsPatch = bytecodePatch(
    description = "Unlocks Rambler, AI Writing Tools and other hidden Gboard features.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        val getter = FeatureFlagValueGetterFingerprint.method
        val flagClass = FeatureFlagValueGetterFingerprint.classDef

        // The getter ends with: iget-object p0, <holder>, <Holder>-><value>:Object ... return-object p0
        val instructions = getter.implementation!!.instructions.toList()
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex < 0) throw PatchException("Feature flag getter has no return")
        val returned = (instructions[returnIndex] as OneRegisterInstruction).registerA
        if (returned != getter.p0Register) throw PatchException("Feature flag getter returns a different register")

        val readIndex = (returnIndex - 1 downTo 0).firstOrNull { i ->
            val instruction = instructions[i]
            instruction.opcode == Opcode.IGET_OBJECT &&
                (instruction as TwoRegisterInstruction).registerA == returned &&
                instruction.getReference<FieldReference>()?.let {
                    it.type == OBJECT_TYPE && it.definingClass != flagClass.type
                } == true
        } ?: throw PatchException("Feature flag value read not found")

        val read = instructions[readIndex]
        val valueField = read.getReference<FieldReference>()!!
        val holderRegister = (read as TwoRegisterInstruction).registerB

        val nameFields = flagClass.instanceFields.filter { it.type == STRING_TYPE }
        if (nameFields.size != 1) throw PatchException("Expected one String field (the flag name), found ${nameFields.size}")
        val nameField = nameFields.single()

        // Replace the read of the value with: read it, look up the flag name, let the extension decide.
        getter.removeInstruction(readIndex)
        getter.addInstructions(
            readIndex,
            """
                iget-object t0, v$holderRegister, ${valueField.definingClass}->${valueField.name}:$OBJECT_TYPE
                iget-object t1, p0, ${flagClass.type}->${nameField.name}:$STRING_TYPE
                invoke-static { t1, t0 }, $FLAGS->value(Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p0
            """,
        )
    }
}
