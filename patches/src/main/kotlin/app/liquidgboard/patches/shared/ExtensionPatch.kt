package app.liquidgboard.patches.shared

import app.morphe.patcher.patch.bytecodePatch

/**
 * Merges the LiquidGboard keyboard code (the extension) into Gboard. Every patch that calls into
 * the extension depends on this one, so it is merged exactly once.
 */
val liquidGboardExtensionPatch = bytecodePatch(
    description = "Adds the LiquidGboard keyboard code to Gboard.",
) {
    extendWith("extensions/extension.mpe")
}
