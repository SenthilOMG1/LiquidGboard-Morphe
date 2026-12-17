package app.liquidgboard.patches.shared

import java.util.logging.Logger

private val log = Logger.getLogger("LiquidGboard")

/**
 * Reports a patch step that found nothing to change on this Gboard build and was skipped. Optional
 * steps skip instead of failing the whole patch run, so the skip must be visible in the Morphe log.
 */
internal fun reportSkipped(step: String, consequence: String) {
    log.warning("Skipped \"$step\": no matching code in this Gboard build. $consequence")
}

/** Same, for a step that is expected to be missing on some builds (not a sign of a problem). */
internal fun reportAbsent(step: String, reason: String) {
    log.info("Skipped \"$step\": $reason")
}
