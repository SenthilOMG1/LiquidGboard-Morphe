package app.liquidgboard.patches.unlocks

import app.liquidgboard.patches.fingerprints.flags.LanguageDownloadRequestFingerprint
import app.liquidgboard.patches.shared.ExtensionClasses.FLAGS
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.shared.liquidGboardExtensionPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.liquidgboard.patches.shared.reportAbsent

/**
 * Dictation languages are downloaded through Play Services, which refuses a re-signed Gboard.
 * When a download cannot work, the request is dropped so the keyboard keeps running.
 */
val languageDownloadGuardPatch = bytecodePatch(
    description = "Stops dictation language downloads that cannot succeed from crashing the keyboard.",
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(liquidGboardExtensionPatch)

    execute {
        // Optional: builds without the dictation split have no queue.
        val request = LanguageDownloadRequestFingerprint.matchOrNull()
            ?: return@execute reportAbsent("Language download guard", "this Gboard build has no dictation download queue.")

        request.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $FLAGS->skipDownload(Ljava/lang/String;Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :download
                return-void
                :download
                nop
            """,
        )
    }
}
