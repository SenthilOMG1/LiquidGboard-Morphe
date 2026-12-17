package app.liquidgboard.patches.fingerprints.rambler

import app.liquidgboard.patches.shared.GboardClasses
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

/** `onDetachedFromWindow()` of the Rambler voice widget; its super call is where we hook in. */
internal object RamblerDetachedFingerprint : Fingerprint(
    definingClass = GboardClasses.RAMBLER_WIDGET,
    name = "onDetachedFromWindow",
    filters = listOf(methodCall(opcode = Opcode.INVOKE_SUPER, name = "onDetachedFromWindow")),
)

/** `onVisibilityChanged(View, int)` of the Rambler voice widget. */
internal object RamblerVisibilityFingerprint : Fingerprint(
    definingClass = GboardClasses.RAMBLER_WIDGET,
    name = "onVisibilityChanged",
    filters = listOf(methodCall(opcode = Opcode.INVOKE_SUPER, name = "onVisibilityChanged")),
)
