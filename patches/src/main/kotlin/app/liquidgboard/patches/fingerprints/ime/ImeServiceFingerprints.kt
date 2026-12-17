package app.liquidgboard.patches.fingerprints.ime

import app.liquidgboard.patches.shared.GboardClasses
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.classDefByOrNull
import com.android.tools.smali.dexlib2.iface.ClassDef

/** True when the class is, at any depth, a subclass of Android's `InputMethodService`. */
private fun ClassDef.isInputMethodService(): Boolean {
    var type: String? = superclass
    while (type != null) {
        if (type == GboardClasses.INPUT_METHOD_SERVICE) return true
        type = classDefByOrNull(type)?.superclass
    }
    return false
}

/**
 * Gboard's keyboard service: the InputMethodService subclass that handles selection updates.
 * Its name is obfuscated; `onUpdateSelection` with six ints is not.
 */
internal object ImeUpdateSelectionFingerprint : Fingerprint(
    name = "onUpdateSelection",
    returnType = "V",
    parameters = List(6) { "I" },
    custom = { _, classDef -> classDef.isInputMethodService() },
)

/** `onCreate()` of the keyboard service, where we force the night theme before Gboard reads it. */
internal object ImeCreateFingerprint : Fingerprint(
    classFingerprint = ImeUpdateSelectionFingerprint,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

/** `onConfigurationChanged(Configuration)` of the keyboard service. */
internal object ImeConfigurationChangedFingerprint : Fingerprint(
    classFingerprint = ImeUpdateSelectionFingerprint,
    name = "onConfigurationChanged",
    returnType = "V",
    parameters = listOf("Landroid/content/res/Configuration;"),
)
