package app.liquidgboard.patches

import app.liquidgboard.patches.hooks.imeServiceHook
import app.liquidgboard.patches.hooks.inputViewHook
import app.liquidgboard.patches.hooks.popupViewHook
import app.liquidgboard.patches.hooks.pressHapticsHook
import app.liquidgboard.patches.hooks.pureModeHook
import app.liquidgboard.patches.hooks.ramblerWidgetHook
import app.liquidgboard.patches.hooks.softKeyViewHook
import app.liquidgboard.patches.shared.GboardCompatibility
import app.liquidgboard.patches.resources.modsActivityManifestPatch
import app.liquidgboard.patches.resources.modsSettingsEntryPatch
import app.liquidgboard.patches.resources.packageRenamePatch
import app.liquidgboard.patches.unlocks.hiddenFeatureFlagsPatch
import app.liquidgboard.patches.unlocks.languageDownloadGuardPatch
import app.liquidgboard.patches.unlocks.signatureTrustPatch
import app.morphe.patcher.patch.bytecodePatch

/**
 * The LiquidGboard keyboard: liquid glass keys, Honor haptics, hidden Gboard features.
 * Switch the optional extras (analytics off, multilingual limit) on or off separately.
 */
val liquidGboardPatch = bytecodePatch(
    name = "LiquidGboard",
    description = "Liquid glass keyboard with Honor haptics and unlocked Gboard features.",
    default = true,
) {
    compatibleWith(GboardCompatibility.GBOARD)

    dependsOn(
        pressHapticsHook,
        inputViewHook,
        softKeyViewHook,
        popupViewHook,
        imeServiceHook,
        ramblerWidgetHook,
        pureModeHook,
        signatureTrustPatch,
        hiddenFeatureFlagsPatch,
        languageDownloadGuardPatch,
        packageRenamePatch,
        modsActivityManifestPatch,
        modsSettingsEntryPatch,
    )
}
