package app.liquidgboard.patches.unlocks

import app.liquidgboard.patches.fingerprints.signature.SignatureCheckFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.FLAGS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch

/**
 * Gboard refuses to run its Google-only features when it is not signed by Google. Only the
 * patched keyboard itself (and Gboard's own package) is trusted: every other package still
 * goes through Gboard's real check.
 */
val signatureTrustPatch = bytecodePatch(
    description = "Lets the patched Gboard pass its own signature check.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        SignatureCheckFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p0 .. p1 }, $FLAGS->trusted(Landroid/content/Context;Ljava/lang/String;)Z
                move-result t0
                if-eqz t0, :real_check
                const/4 t0, 0x1
                return t0
                :real_check
                nop
            """,
        )
    }
}
