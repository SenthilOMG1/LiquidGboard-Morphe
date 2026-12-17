package app.liquidgboard.patches.fingerprints.press

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val PRESS_EFFECT_LOGGER =
    "com/google/android/libraries/inputmethod/keypresseffect/module/PressEffectPlayerImpl"

/**
 * Gboard's key press effect player. Its class name is obfuscated and changes every build, but the
 * logger name it sets in its static initialiser does not.
 */
internal object PressEffectPlayerClassFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string(PRESS_EFFECT_LOGGER)),
)

/** Every `View.performHapticFeedback(int)` call the press effect player makes. */
internal object PressEffectHapticCallFingerprint : Fingerprint(
    classFingerprint = PressEffectPlayerClassFingerprint,
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/View;",
            name = "performHapticFeedback",
            parameters = listOf("I"),
            returnType = "Z",
        )
    ),
)

/** The `(View, int)` entry point that plays the basic tap effect. */
internal object PressEffectTapEntryFingerprint : Fingerprint(
    classFingerprint = PressEffectPlayerClassFingerprint,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "I"),
    filters = listOf(string("PressEffectPlayerImpl.performBasicTapEffect")),
)

/** The `(int)` method that builds a `VibrationEffect` for a custom strength. */
internal object PressEffectCustomStrengthFingerprint : Fingerprint(
    classFingerprint = PressEffectPlayerClassFingerprint,
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        // Gboard reaches VibrationEffect through compiler-made API wrappers, so match the return type.
        methodCall(returnType = "Landroid/os/VibrationEffect;"),
    ),
)
