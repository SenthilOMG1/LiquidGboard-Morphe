package app.liquidgboard.patches.fingerprints.view

import app.liquidgboard.patches.shared.GboardClasses
import app.morphe.patcher.Fingerprint

/** `InputView.dispatchTouchEvent(MotionEvent)`: every touch on the keyboard passes through it. */
internal object InputViewTouchFingerprint : Fingerprint(
    definingClass = GboardClasses.INPUT_VIEW,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)
